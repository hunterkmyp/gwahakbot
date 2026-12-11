package com.gwahakbot.app.ask

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// 질문하기(궁금해요) 서버와 주고받는 약속. 안드로이드 기능을 쓰지 않아 단위 시험으로 확인한다.
// 서버(labbean-ai/server/src/server.mjs)가 한 줄에 하나씩 보내는 JSON 을 읽는다.

/** 서버가 보내는 한 줄(사건). */
sealed interface AskEvent {
    data class Meta(val answerId: String, val mascot: String) : AskEvent
    data class Queued(val position: Int) : AskEvent
    data class Delta(val text: String) : AskEvent
    data class Replace(val text: String) : AskEvent
    data class Done(val reason: String, val remaining: Int?) : AskEvent
    data class Failed(val code: String, val retryAfterSec: Int? = null) : AskEvent
}

/** 화면에 보여 줄 답 상태. */
data class AnswerState(
    val question: String,
    val answerId: String? = null,
    val mascot: String? = null,
    val text: String = "",
    val queuedPosition: Int? = null,
    val finished: Boolean = false,
    val doneReason: String? = null,
    val errorCode: String? = null,
    val remaining: Int? = null,
) {
    val waiting: Boolean get() = !finished && text.isEmpty()
    /** 위험한 질문에 미리 정한 답을 준 경우(신고 버튼은 그대로 둔다). */
    val isFixedReply: Boolean get() = doneReason == "safety"
}

object AskProtocol {

    /** 마스코트 id(characters.json 순서). */
    val MASCOTS = listOf("photy", "elec", "celly", "vault", "boyle", "luna", "clou", "pi", "force", "echo")

    private val json = Json { ignoreUnknownKeys = true }

    /** 학년별 질문 글자 수 상한(서버 prompt.mjs 의 maxChars 와 같다). */
    fun maxChars(grade: String?): Int = when (grade) {
        "K" -> 80
        "P12" -> 100
        "E34", null -> 120
        "E56" -> 150
        "M13" -> 200
        "H1" -> 250
        else -> 300 // H23, AD
    }

    /** 줄바꿈·겹친 빈칸을 한 칸으로 줄인다. */
    fun cleanQuestion(raw: String): String = raw.replace(Regex("\\s+"), " ").trim()

    /** 서버의 한 줄을 사건으로 바꾼다. 모르는 줄은 null(무시). */
    fun parseLine(line: String): AskEvent? {
        val obj = try {
            json.parseToJsonElement(line.trim()).jsonObject
        } catch (e: Exception) {
            return null
        }
        return fromObject(obj)
    }

    /** 200 이 아닌 응답의 본문(JSON 하나)을 오류 사건으로 바꾼다. */
    fun parseErrorBody(status: Int, body: String?): AskEvent.Failed {
        val parsed = body?.let { parseLine(it) }
        if (parsed is AskEvent.Failed) return parsed
        return AskEvent.Failed(
            when (status) {
                401 -> "unauthorized"
                429 -> "rate_limited"
                503 -> "busy"
                else -> "model_error"
            }
        )
    }

    private fun fromObject(o: JsonObject): AskEvent? {
        fun str(k: String) = o[k]?.jsonPrimitive?.content
        fun int(k: String) = o[k]?.jsonPrimitive?.intOrNull
        return when (str("type")) {
            "meta" -> AskEvent.Meta(str("answerId") ?: "", str("mascot") ?: "photy")
            "queued" -> AskEvent.Queued(int("position") ?: 1)
            "delta" -> str("text")?.let { AskEvent.Delta(it) }
            "replace" -> str("text")?.let { AskEvent.Replace(it) }
            "done" -> AskEvent.Done(str("reason") ?: "stop", int("remaining"))
            "error" -> AskEvent.Failed(str("code") ?: "model_error", int("retryAfterSec"))
            else -> null
        }
    }

    /** 사건 하나를 반영한 새 상태. */
    fun reduce(s: AnswerState, e: AskEvent): AnswerState = when (e) {
        is AskEvent.Meta -> s.copy(answerId = e.answerId, mascot = e.mascot)
        is AskEvent.Queued -> s.copy(queuedPosition = e.position)
        is AskEvent.Delta -> s.copy(text = s.text + e.text, queuedPosition = null)
        is AskEvent.Replace -> s.copy(text = e.text, queuedPosition = null)
        is AskEvent.Done -> s.copy(finished = true, doneReason = e.reason, remaining = e.remaining, queuedPosition = null)
        is AskEvent.Failed -> s.copy(finished = true, errorCode = e.code, queuedPosition = null)
    }

    /** 오류 코드를 아이에게 보여 줄 말로 바꾼다. */
    fun friendly(code: String?): String = when (code) {
        null -> ""
        "network" -> "인터넷에 연결되어 있는지 확인해 줄래요?"
        "unauthorized" -> "앱을 최신 버전으로 바꾸면 다시 물어볼 수 있어요."
        "disabled" -> "지금은 질문하기가 잠시 쉬고 있어요. 나중에 다시 물어봐 줄래요?"
        "rate_limited" -> "조금만 쉬었다가 다시 물어봐 줄래요?"
        "day_limit" -> "오늘 질문은 여기까지예요. 내일 또 물어봐 줄래요?"
        "busy" -> "지금 질문하는 친구가 많아요. 잠시 뒤에 다시 물어봐 줄래요?"
        "timeout" -> "생각하는 데 너무 오래 걸렸어요. 다시 물어봐 줄래요?"
        "not_configured" -> "질문하기가 아직 준비되지 않았어요."
        else -> "지금은 답을 만들 수 없어요. 잠시 뒤에 다시 해 볼래요?"
    }

    /** 질문 칸이 비었을 때 보여 줄 예시 질문. */
    fun examples(grade: String?): List<String> = when (grade) {
        "K", "P12" -> listOf("무지개는 왜 생겨요?", "달은 왜 모양이 바뀌어요?", "개미는 어떻게 길을 찾아요?")
        "E34", "E56", null -> listOf("자석은 왜 쇠를 끌어당겨요?", "번개는 왜 쳐요?", "식물은 어떻게 물을 마셔요?")
        else -> listOf("달리던 버스가 멈추면 왜 몸이 앞으로 쏠려요?", "바닷물은 왜 짜요?", "별은 왜 반짝여 보여요?")
    }
}
