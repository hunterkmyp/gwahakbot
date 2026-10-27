package com.gwahakbot.app.space

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONObject

private val SPACE_BG = Color(0xFF0B1026)

// assets/space/<key>.jpg 를 읽는다. 없으면 null (그림 대신 이모지 카드가 나온다).
@Composable
private fun rememberSpaceImage(key: String, sample: Int): ImageBitmap? {
    val context = LocalContext.current
    return remember(key, sample) {
        try {
            context.assets.open("space/$key.jpg").use { s ->
                BitmapFactory.decodeStream(s, null, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
            }
        } catch (e: Exception) {
            null
        }
    }
}

// 사진 출처 표기: assets/space/credits.json (내려받을 때 같이 만들어짐)
@Composable
private fun rememberCredit(key: String): String {
    val context = LocalContext.current
    return remember(key) {
        try {
            val txt = context.assets.open("space/credits.json").bufferedReader().use { it.readText() }
            val o = JSONObject(txt).optJSONObject(key)
            val c = o?.optString("credit").orEmpty()
            if (c.isNotBlank()) "사진: $c" else "사진: NASA"
        } catch (e: Exception) {
            "사진: NASA"
        }
    }
}

/** 우주 도감: 태양계·별과 은하·우주 탐사 카드(NASA 사진)와 별자리 카드(그림). */
@Composable
fun SpaceScreen() {
    var cat by remember { mutableStateOf("전체") }
    var openCard by remember { mutableStateOf<SpaceCard?>(null) }
    var openStar by remember { mutableStateOf<ConstellationCard?>(null) }
    var showQuiz by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Button(onClick = { showQuiz = true }, modifier = Modifier.fillMaxWidth()) { Text("🧩 우주 퀴즈 (별자리·은하수·블랙홀·오로라)") }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SPACE_CATEGORIES.forEach { c ->
                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
            }
        }
        Spacer(Modifier.height(8.dp))
        val cards = if (cat == "전체") SPACE_CARDS else SPACE_CARDS.filter { it.category == cat }
        val stars = if (cat == "전체" || cat == "별자리") CONSTELLATIONS else emptyList()
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (cat != "별자리") items(cards, key = { it.key }) { c ->
                Column(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(SPACE_BG).clickable { openCard = c }
                ) {
                    SpacePhoto(c.key, c.emoji, Modifier.fillMaxWidth().aspectRatio(4f / 3f), 2)
                    Text(c.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                }
            }
            items(stars, key = { it.key }) { s ->
                Column(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(SPACE_BG).clickable { openStar = s }
                ) {
                    ConstellationDrawing(s, Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                    Text("⭐ " + s.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
    if (showQuiz) SpaceQuizDialog(onDismiss = { showQuiz = false })
    openCard?.let { c ->
        SpaceDialog(c.title, c.facts, { openCard = null }) {
            SpacePhoto(c.key, c.emoji, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)), 1)
        }
    }
    openStar?.let { s ->
        SpaceDialog(s.title, s.facts, { openStar = null }) {
            ConstellationDrawing(s, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)))
        }
    }
}

/** 문제 화면 등에서 카드 하나를 바로 열어 보는 창. */
@Composable
fun SpaceCardDialog(key: String, onDismiss: () -> Unit) {
    val star = CONSTELLATIONS.firstOrNull { it.key == key }
    if (star != null) {
        SpaceDialog(star.title, star.facts, onDismiss) {
            ConstellationDrawing(star, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)))
        }
        return
    }
    val c = SPACE_CARDS.firstOrNull { it.key == key } ?: return
    SpaceDialog(c.title, c.facts, onDismiss) {
        SpacePhoto(c.key, c.emoji, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)), 1)
    }
}

@Composable
private fun SpacePhoto(key: String, emoji: String, modifier: Modifier, sample: Int) {
    val img = rememberSpaceImage(key, sample)
    Box(modifier.background(SPACE_BG), contentAlignment = Alignment.Center) {
        if (img != null) Image(img, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Text(emoji, fontSize = 44.sp)
    }
}

@Composable
private fun ConstellationDrawing(s: ConstellationCard, modifier: Modifier) {
    Canvas(modifier.background(SPACE_BG)) {
        val pad = 22.dp.toPx()
        val w = size.width - 2 * pad
        val h = size.height - 2 * pad
        fun p(i: Int) = Offset(pad + s.stars[i].first * w, pad + s.stars[i].second * h)
        s.lines.forEach { (a, b) -> drawLine(Color(0x88B3E5FC), p(a), p(b), strokeWidth = 1.5f.dp.toPx()) }
        s.stars.indices.forEach { i ->
            drawCircle(Color(0x33FFF59D), 9.dp.toPx(), p(i))
            drawCircle(Color(0xFFFFF59D), 4.dp.toPx(), p(i))
        }
    }
}

@Composable
private fun SpaceDialog(title: String, facts: List<String>, onDismiss: () -> Unit, media: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 40.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    media()
                    val key = SPACE_CARDS.firstOrNull { it.title == title }?.key
                    if (key != null) {
                        Text(rememberCredit(key), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    facts.forEach { f ->
                        Text("• $f", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Start)
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("닫기") }
            }
        }
    }
}
