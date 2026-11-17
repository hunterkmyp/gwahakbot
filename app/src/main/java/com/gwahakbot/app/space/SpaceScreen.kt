package com.gwahakbot.app.space

import com.gwahakbot.app.ui.IconText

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
import androidx.compose.foundation.layout.width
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
import com.gwahakbot.app.ui.Text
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
    // 번역: 우주 카드 사전을 먼저 찾는다.
    com.gwahakbot.app.ui.L.scopes = listOf("spacecode", "spacequiz")
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { com.gwahakbot.app.ui.L.scopes = emptyList() } }
    var g1 by remember { mutableStateOf<String?>(null) }
    var showQuiz by remember { mutableStateOf(false) }
    val top = g1
    if (top != null) {
        SpaceBrowse(top) { g1 = null }
        return
    }
    Column(Modifier.fillMaxSize()) {
        Button(
            onClick = { showQuiz = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        ) {
            com.gwahakbot.app.ui.IconChip(com.gwahakbot.app.R.drawable.ic_icon_idea, 28.dp)
            Spacer(Modifier.width(8.dp))
            Text("우주 퀴즈 풀기", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        val tops = listOf(
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.space_solar_system),
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.space_stars_galaxies),
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.space_exploration),
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.space_constellations)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tops, key = { it }) { t ->
                val n = if (t == "별자리") CONSTELLATIONS.size else SPACE_CARDS.count { it.category == t }
                val first = if (t == "별자리") null else SPACE_CARDS.firstOrNull { it.category == t }
                Column(Modifier.clip(RoundedCornerShape(14.dp)).background(SPACE_BG).clickable { g1 = t }) {
                    if (first != null) SpacePhoto(first.key, first.emoji, Modifier.fillMaxWidth().aspectRatio(4f / 3f), 2)
                    else ConstellationDrawing(CONSTELLATIONS[0], Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                    val nStr = androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.space_items_count, n)
                    Text("$t · $nStr", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(10.dp))
                }
            }
        }
    }
    if (showQuiz) SpaceQuizDialog(onDismiss = { showQuiz = false })
}

private fun cardSub(c: SpaceCard): String = SPACE_SUB_FIX[c.key] ?: when (c.key) {
    "sun", "flare", "eclipse" -> "태양과 태양 현상"
    "mercury", "venus", "earth", "mars", "jupiter", "saturn", "uranus", "neptune", "redspot" -> "행성"
    "moon", "pluto", "comet" -> "달·왜소행성·혜성"
    "milkyway", "andromeda", "deepfield" -> "은하"
    "orionneb", "pillars", "crab" -> "성운"
    "blackhole" -> "블랙홀"
    "iss", "spacewalk", "apollo11", "earthrise" -> "우주인과 정거장"
    "curiosity", "hubble", "webb" -> "탐사선·망원경"
    "launch", "aurora" -> "로켓·지구 하늘"
    else -> SPACE_SUB_EXTRA[c.key] ?: SPACE_SUB_MORE[c.key] ?: SPACE_SUB_MORE2[c.key] ?: SPACE_SUB_MORE3[c.key] ?: SPACE_SUB_MORE4[c.key] ?: SPACE_SUB_MORE5[c.key] ?: "그 밖의 것"
}

private fun starSub(s: ConstellationCard): String = when (s.key) {
    "leo", "virgo", "bootes", "cancer", "corona" -> "봄 별자리"
    "cygnus", "lyra", "aquila", "scorpius", "sagittarius", "hercules" -> "여름 별자리"
    "pegasus", "andromeda" -> "가을 별자리"
    "orion" -> "겨울 별자리"
    "bigdipper", "cassiopeia" -> "북쪽 하늘 별자리"
    else -> "그 밖의 별자리"
}

@Composable
private fun SpaceBrowse(top: String, onBack: () -> Unit) {
    var openCard by remember { mutableStateOf<SpaceCard?>(null) }
    var openStar by remember { mutableStateOf<ConstellationCard?>(null) }
    var sub by remember(top) { mutableStateOf("전체") }
    androidx.activity.compose.BackHandler(onBack = onBack)
    val allCards = if (top == "별자리") emptyList() else SPACE_CARDS.filter { it.category == top }
    val allStars = if (top == "별자리") CONSTELLATIONS else emptyList()
    val subs = (allCards.map { cardSub(it) } + allStars.map { starSub(it) }).distinct()
    Column(Modifier.fillMaxSize()) {
        androidx.compose.material3.TextButton(onClick = onBack) { Text("← 우주 도감 목록") }
        Text("$top ${allCards.size + allStars.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(6.dp))
        if (subs.size > 1) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf("전체") + subs).forEach { c ->
                    val n = if (c == "전체") allCards.size + allStars.size
                    else allCards.count { cardSub(it) == c } + allStars.count { starSub(it) == c }
                    FilterChip(selected = sub == c, onClick = { sub = c }, label = { Text("$c $n") })
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        val cards = if (sub == "전체") allCards else allCards.filter { cardSub(it) == sub }
        val stars = if (sub == "전체") allStars else allStars.filter { starSub(it) == sub }
        val cat = if (top == "별자리") "별자리" else "x"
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
                    IconText("⭐ " + s.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
    openCard?.let { c ->
        SpaceDialog(c.title, withDistance(c), { openCard = null }) {
            SpacePhoto(c.key, c.emoji, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(14.dp)), 1)
        }
    }
    openStar?.let { s ->
        SpaceDialog(s.title, listOf("지구와의 거리: $CONSTELLATION_DIST") + s.facts, { openStar = null }) {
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
    SpaceDialog(c.title, withDistance(c), onDismiss) {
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
    // assets/space/const_<key>.jpg 그림이 있으면 별 모양 뒤에 깔아 준다. 없으면 별만 그린다.
    val art = rememberSpaceImage("const_${s.key}", 2)
    Box(modifier.background(SPACE_BG)) {
    if (art != null) Image(art, contentDescription = null, contentScale = ContentScale.Crop, alpha = 0.6f, modifier = Modifier.fillMaxSize())
    Canvas(Modifier.fillMaxSize()) {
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
}

@Composable
private fun SpaceDialog(title: String, facts: List<String>, onDismiss: () -> Unit, media: @Composable () -> Unit) {
    // 다이얼로그 창 안에서는 하단 내비게이션 바 여백이 0으로 들어와 "닫기" 버튼이 가려질 수 있다.
    // 액티비티 창의 실제 내비게이션 바 높이를 읽어 그 위에 0.5cm(약 19dp)를 더 띄운다.
    val context = LocalContext.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val navBottom = remember(context) {
        val activity = context as? android.app.Activity
        val px = activity?.window?.decorView?.let { decor ->
            androidx.core.view.ViewCompat.getRootWindowInsets(decor)
                ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars())?.bottom
        } ?: 0
        if (px > 0) (px / density.density).dp else 48.dp
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = navBottom + 19.dp)) {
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
