package com.gwahakbot.app.ask

import android.content.Context
import com.gwahakbot.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

// 질문하기 서버 호출. 앱의 다른 인터넷 기능(AppUpdater)처럼 HttpURLConnection 만 쓴다(추가 라이브러리 없음).
// 주소와 키는 빌드할 때 D:/Data/Bot/Gwahak2/keys/ask.properties 에서 읽어 BuildConfig 에 넣는다.
// 그 파일이 없으면 isConfigured 가 false 가 되고, 화면에 '궁금해요' 버튼이 나오지 않는다.
object AskClient {

    val isConfigured: Boolean
        get() = BuildConfig.ASK_URL.startsWith("https://") && BuildConfig.ASK_KEY.isNotBlank()

    private fun base() = BuildConfig.ASK_URL.trimEnd('/')

    private fun open(path: String, context: Context): HttpURLConnection =
        (URL(base() + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 10_000
            // 서버는 앞에 기다리는 질문이 있으면 최대 60초 줄을 세우고, 첫 글자까지 최대 60초를 기다린다.
            readTimeout = 150_000
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/x-ndjson")
            setRequestProperty("X-LabBean-Key", BuildConfig.ASK_KEY)
            setRequestProperty("X-LabBean-Install", AskInstallId.get(context))
        }

    /**
     * 질문을 보내고 서버가 보내는 사건을 차례로 내보낸다.
     * 화면이 닫히거나 '그만'을 눌러 수집을 멈추면 연결을 끊고, 서버도 답 만들기를 멈춘다.
     */
    fun ask(context: Context, question: String, grade: String?, mascot: String, lang: String): Flow<AskEvent> = flow {
        if (!isConfigured) {
            emit(AskEvent.Failed("not_configured"))
            return@flow
        }
        val body = buildJsonObject {
            put("question", question)
            put("grade", grade ?: "E34")
            put("mascot", mascot)
            put("lang", lang)
        }.toString()

        val conn = open("/v1/ask", context)
        // 수집이 취소되면(화면 닫힘) 읽기를 기다리던 연결을 바로 끊는다.
        val handle = currentCoroutineContext().job.invokeOnCompletion { conn.disconnect() }
        try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val status = conn.responseCode
            if (status != 200) {
                val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                emit(AskProtocol.parseErrorBody(status, err))
                return@flow
            }
            var ended = false
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                while (true) {
                    val line = reader.readLine() ?: break
                    val ev = AskProtocol.parseLine(line) ?: continue
                    emit(ev)
                    if (ev is AskEvent.Done || ev is AskEvent.Failed) {
                        ended = true
                        break
                    }
                }
            }
            if (!ended) emit(AskEvent.Failed("network"))
        } catch (e: IOException) {
            emit(AskEvent.Failed(if (e is java.net.SocketTimeoutException) "timeout" else "network"))
        } finally {
            handle.dispose()
            conn.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    /** 답 신고. 성공하면 true. */
    suspend fun report(context: Context, answerId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured || answerId.isBlank()) return@withContext false
        try {
            val conn = open("/v1/report", context).apply { readTimeout = 15_000 }
            try {
                val body = buildJsonObject {
                    put("answerId", answerId)
                    put("reason", reason)
                }.toString()
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                conn.responseCode == 200
            } finally {
                conn.disconnect()
            }
        } catch (e: IOException) {
            false
        }
    }
}

/**
 * 설치마다 한 번 만드는 무작위 번호. 하루 질문 수를 세는 데만 쓴다.
 * 이름·기기 정보와 연결되지 않고, 앱을 지우면 사라진다.
 */
object AskInstallId {
    private const val PREFS = "labbean_ask"
    private const val KEY = "install_id"

    fun get(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY, null)?.let { return it }
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY, id).apply()
        return id
    }
}
