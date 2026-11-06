package com.gwahakbot.app.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 문제 그림에 나오는 준비물 목록(assets/question_items.json). items: 문항 ID → [이름, 꼬리표], info: 이름 → [이모지, 설명]. */
@Serializable
data class PrepFile(
    val items: Map<String, List<List<String>>> = emptyMap(),
    val info: Map<String, List<String>> = emptyMap(),
)

data class PrepItem(val name: String, val emoji: String, val text: String, val tag: String)

object PrepItems {
    private var cache: PrepFile? = null

    fun parse(json: String): PrepFile = Json { ignoreUnknownKeys = true }.decodeFromString(PrepFile.serializer(), json)

    private fun load(context: Context): PrepFile {
        cache?.let { return it }
        val file = try {
            parse(context.assets.open("question_items.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
        } catch (e: Exception) {
            PrepFile()
        }
        cache = file
        return file
    }

    fun forQuestion(file: PrepFile, questionId: String): List<PrepItem> =
        (file.items[questionId] ?: emptyList()).mapNotNull { entry ->
            val name = entry.getOrNull(0) ?: return@mapNotNull null
            val info = file.info[name] ?: return@mapNotNull null
            PrepItem(name, info.getOrElse(0) { "🧰" }, info.getOrElse(1) { "" }, entry.getOrElse(1) { "" })
        }

    fun forQuestion(context: Context, questionId: String): List<PrepItem> = forQuestion(load(context), questionId)
}

// 문제 그림 아래의 "준비물 눌러 보기". 칩을 누르면 그 물건의 쓰임과 주의점이 나온다.
@Composable
fun PrepItemsPanel(questionId: String) {
    val context = LocalContext.current
    val items = remember(questionId) { PrepItems.forQuestion(context, questionId) }
    if (items.isEmpty()) return
    var open by remember(questionId) { mutableStateOf(false) }
    var picked by remember(questionId) { mutableStateOf<PrepItem?>(null) }
    TextButton(onClick = { open = !open }) {
        IconChip(com.gwahakbot.app.R.drawable.ic_icon_hint_box, 24.dp)
        Spacer(Modifier.width(8.dp))
        Text(if (open) "준비물 접기" else "준비물 눌러 보기 (${items.size})", fontWeight = FontWeight.Bold)
    }
    if (open) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            items.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { item ->
                        AssistChip(onClick = { picked = item }, label = { com.gwahakbot.app.ui.EmojiText(item.emoji + " " + item.name) })
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
    picked?.let { item ->
        AlertDialog(
            onDismissRequest = { picked = null },
            confirmButton = { TextButton(onClick = { picked = null }) { Text("알았어요") } },
            title = { com.gwahakbot.app.ui.EmojiText(item.emoji + " " + item.name, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(item.text, style = MaterialTheme.typography.bodyLarge)
                    if (item.tag.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("선생님 한마디: " + item.tag, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            },
        )
    }
}
