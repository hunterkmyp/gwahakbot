package com.gwahakbot.app.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// 앱 안에서 새 버전을 확인하고 내려받는다. (플레이스토어 대신 깃허브 Releases로 배포하기 때문)
// 인터넷은 여기에서만 쓴다. 인터넷이 없거나 실패하면 조용히 넘어가서 오프라인 플레이에 영향을 주지 않는다.
// 보내는 정보는 없다. 깃허브의 공개 주소에서 "최신 버전 번호"와 APK 파일만 받아 온다.
object AppUpdater {
    private const val LATEST = "https://api.github.com/repos/hunterkmyp/gwahakbot/releases/latest"
    // 내려받기는 이 저장소의 Releases 주소만 허용한다.
    private const val DOWNLOAD_PREFIX = "https://github.com/hunterkmyp/gwahakbot/releases/download/"

    class Release(val version: String, val apkUrl: String)

    fun currentVersion(context: Context): String =
        try { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0" } catch (e: Exception) { "0" }

    /** "v0.1.10" 과 "0.1.9" 처럼 숫자 묶음으로 비교한다. remote가 더 높을 때만 true. */
    fun isNewer(remote: String, local: String): Boolean {
        fun parts(v: String) = Regex("\\d+").findAll(v).map { it.value.toIntOrNull() ?: 0 }.toList()
        val r = parts(remote); val l = parts(local)
        if (r.isEmpty()) return false
        for (i in 0 until maxOf(r.size, l.size)) {
            val a = r.getOrElse(i) { 0 }; val b = l.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    /** 새 버전이 있으면 알려 준다. 없거나 확인하지 못하면 null. */
    suspend fun check(context: Context): Release? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(LATEST).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000; readTimeout = 5000
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val root = Json.parseToJsonElement(conn.inputStream.bufferedReader().use { it.readText() }).jsonObject
                val tag = root["tag_name"]?.jsonPrimitive?.content ?: return@withContext null
                val apk = root["assets"]?.jsonArray?.map { it.jsonObject }
                    ?.mapNotNull { it["browser_download_url"]?.jsonPrimitive?.content }
                    ?.firstOrNull { it.startsWith(DOWNLOAD_PREFIX) && it.endsWith(".apk") }
                    ?: return@withContext null
                if (isNewer(tag, currentVersion(context))) Release(tag.trimStart('v', 'V'), apk) else null
            } finally { conn.disconnect() }
        } catch (e: Exception) { null }
    }

    /** APK를 앱 임시 폴더로 내려받는다. 진행률은 0~1. 실패하면 null. */
    suspend fun download(context: Context, release: Release, onProgress: (Float) -> Unit): File? = withContext(Dispatchers.IO) {
        if (!release.apkUrl.startsWith(DOWNLOAD_PREFIX)) return@withContext null
        val dir = File(context.cacheDir, "update").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val out = File(dir, "labbean-update.apk")
        try {
            val conn = (URL(release.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000; readTimeout = 20000; instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val total = conn.contentLengthLong
                conn.inputStream.use { input ->
                    out.outputStream().use { output ->
                        val buf = ByteArray(64 * 1024)
                        var done = 0L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            done += n
                            if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
                if (total > 0 && out.length() != total) { out.delete(); null } else out
            } finally { conn.disconnect() }
        } catch (e: Exception) { out.delete(); null }
    }

    /** 안드로이드 설치 화면을 연다. 서명이 다른 파일은 안드로이드가 설치를 막는다. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
