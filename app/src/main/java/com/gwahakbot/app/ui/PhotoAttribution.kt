package com.gwahakbot.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 사진 출처 목록: assets/data/photo_attribution_20261105.json (Wikimedia Commons에서 확인한 사진 35장).
@Serializable
data class PhotoCredit(
    val file: String,
    val license: String = "",
    val author: String = "찾지 못함",
    val authorStatus: String = "",
    val source: String = ""
)

object PhotoCredits {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var cache: List<PhotoCredit>? = null

    fun all(context: Context): List<PhotoCredit> = cache ?: synchronized(this) {
        cache ?: try {
            context.assets.open("data/photo_attribution_20261105.json").use {
                json.decodeFromString<List<PhotoCredit>>(it.readBytes().decodeToString().removePrefix("\uFEFF"))
            }
        } catch (e: Exception) {
            emptyList()
        }.also { cache = it }
    }

    private fun norm(s: String) = s.substringAfterLast('/').replace(' ', '_').lowercase()

    /** 앱 사진 파일 이름과 Commons 파일 이름이 같으면 그 출처를 돌려준다. */
    fun find(context: Context, appFile: String): PhotoCredit? {
        val n = norm(appFile)
        return all(context).firstOrNull { norm(it.file) == n || n.endsWith(norm(it.file)) }
    }
}

fun creditAuthor(c: PhotoCredit): String =
    if (c.authorStatus == "찾지 못함" || c.author.isBlank()) "찾지 못함" else c.author

// 설정(프로필) 화면의 "사진 출처" 목록.
@Composable
fun PhotoAttributionDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val credits = remember { PhotoCredits.all(context) }
    val uri = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("사진 출처") },
        text = {
            Column {
                Text(
                    "실사 사진은 Wikimedia Commons의 공개 사진이에요. AI가 그린 예상 그림은 따로 'AI 예상 그림'이라고 표시해요 도감 사진의 출처는 각 항목 설명 맨 아래에 있어요.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                if (credits.isEmpty()) {
                    Text("출처 목록을 불러오지 못했어요.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(credits) { c ->
                            Column(Modifier.fillMaxWidth()) {
                                Text(c.file, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("저작자: ${creditAuthor(c)}", style = MaterialTheme.typography.bodySmall)
                                Text("라이선스: ${c.license}", style = MaterialTheme.typography.bodySmall)
                                if (c.source.isNotBlank()) {
                                    TextButton(onClick = { runCatching { uri.openUri(c.source) } }) {
                                        Text("출처 링크 열기", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("닫기") } }
    )
}

// 사진 옆 "출처 보기" 팝업.
@Composable
fun PhotoSourceDialog(author: String, license: String, credit: PhotoCredit?, onDismiss: () -> Unit) {
    val uri = LocalUriHandler.current
    val isAi = license.startsWith("예상") || license.contains("AI")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAi) "AI 예상 그림" else "사진 출처") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isAi) {
                    Text("AI가 그린 예상 그림이에요. 실제 사진이 아니에요.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val a = credit?.let { creditAuthor(it) } ?: author.ifBlank { "출처 정보 없음" }
                    val l = credit?.license ?: license
                    Text("저작자: ${if (a == "출처 정보 없음") "찾지 못함" else a}", style = MaterialTheme.typography.bodyMedium)
                    if (l.isNotBlank()) Text("라이선스: $l", style = MaterialTheme.typography.bodyMedium)
                    Text("제공: Wikimedia Commons", style = MaterialTheme.typography.bodySmall)
                    credit?.source?.takeIf { it.isNotBlank() }?.let { s ->
                        TextButton(onClick = { runCatching { uri.openUri(s) } }) { Text("원본 페이지 열기") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("닫기") } }
    )
}
