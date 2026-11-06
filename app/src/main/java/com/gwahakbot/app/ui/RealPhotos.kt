package com.gwahakbot.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 실사 사진: assets/data/real_photos.json(종 목록 + 문항 연결표), assets/real_photos/ (사진 파일).
@Serializable
data class PhotoFile(
    val file: String,
    val caption: String = "",
    val author: String = "출처 정보 없음",
    val license: String = "",
    val lines: List<String> = emptyList()
)

@Serializable
data class Species(val id: String, val name: String, val cat: String, val file: String, val author: String, val license: String, val lines: List<String> = emptyList())

@Serializable
data class QuestionPhoto(val files: List<PhotoFile> = emptyList(), val space: String? = null)

@Serializable
data class Variant(
    val id: String, val parent: String, val name: String, val file: String,
    val author: String = "", val license: String = "", val lines: List<String> = emptyList(),
    val group: String = ""
)

@Serializable
data class RealPhotoData(
    val species: List<Species>,
    val questions: Map<String, QuestionPhoto>,
    val variants: List<Variant> = emptyList()
)

object RealPhotos {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var cache: RealPhotoData? = null

    fun data(context: Context): RealPhotoData = cache ?: synchronized(this) {
        cache ?: try {
            context.assets.open("data/real_photos.json").use { json.decodeFromString<RealPhotoData>(it.readBytes().decodeToString()) }
        } catch (e: Exception) {
            RealPhotoData(emptyList(), emptyMap())
        }.also { cache = it }
    }

    // 세부 종 사진이 실제로 앱에 들어 있는 것만 보여 준다(사진이 아직 없으면 숨긴다).
    @Volatile private var variantFiles: Set<String>? = null
    fun variantsOf(context: Context, parentId: String): List<Variant> {
        val have = variantFiles ?: (try { context.assets.list("real_photos/species/variants")?.toSet() } catch (e: Exception) { null } ?: emptySet())
            .also { variantFiles = it }
        return data(context).variants.filter { it.parent == parentId && it.file.substringAfterLast('/') in have }
    }

    fun filesFor(context: Context, questionId: String): List<PhotoFile> = data(context).questions[questionId]?.files.orEmpty()
    fun spaceKeyFor(context: Context, questionId: String): String? = data(context).questions[questionId]?.space

    fun load(context: Context, file: String, maxPx: Int): Bitmap? = try {
        val path = "real_photos/$file"
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxPx || bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
        context.assets.open(path).use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    } catch (e: Exception) {
        null
    }
}

private fun sourceLine(author: String, license: String): String {
    if (license.startsWith("예상") || license.contains("AI")) return "AI 예상 그림 · AI로 그린 그림이에요. 실제 사진이 아니에요."
    val a = if (author.isBlank() || author == "출처 정보 없음") "출처 정보 없음" else "사진: $author"
    return if (license.isBlank()) a else "$a · $license · Wikimedia Commons"
}

@Composable
private fun PhotoImage(file: String, maxPx: Int, modifier: Modifier, scale: ContentScale) {
    val context = LocalContext.current
    val bmp by produceState<Bitmap?>(null, file) { value = withContext(Dispatchers.IO) { RealPhotos.load(context, file, maxPx) } }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = scale)
    else Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
}

// 큰 사진 팝업. 사진이 여러 장이면 "다음 사진"으로 넘긴다.
@Composable
fun PhotoDialog(title: String, photos: List<PhotoFile>, lines: List<String> = emptyList(), extra: (@Composable () -> Unit)? = null, onDismiss: () -> Unit) {
    if (photos.isEmpty()) return
    var index by remember { mutableStateOf(0) }
    val p = photos[index]
    val shown = if (lines.isNotEmpty()) lines else p.lines
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface).padding(14.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            PhotoImage(p.file, 1280, Modifier.fillMaxWidth().aspectRatio(1.25f).clip(RoundedCornerShape(12.dp)), ContentScale.Fit)
            if (p.caption.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(p.caption, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            if (shown.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    shown.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            if (extra != null) {
                Spacer(Modifier.height(10.dp))
                extra()
            }
            Spacer(Modifier.height(8.dp))
            val isAi = p.license.startsWith("예상") || p.license.contains("AI")
            if (isAi) {
                Text(
                    "AI 예상 그림", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(sourceLine(p.author, p.license), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
            var showSource by remember(index) { mutableStateOf(false) }
            TextButton(onClick = { showSource = true }) { Text(if (isAi) "AI 그림 안내" else "출처 보기") }
            if (showSource) {
                PhotoSourceDialog(p.author, p.license, PhotoCredits.find(LocalContext.current, p.file)) { showSource = false }
            }
            Spacer(Modifier.height(2.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (photos.size > 1) {
                    TextButton(onClick = { index = (index - 1 + photos.size) % photos.size }) { Text("◀ 이전") }
                    Text("${index + 1}/${photos.size}", style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { index = (index + 1) % photos.size }) { Text("다음 ▶") }
                } else Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("닫기") }
            }
        }
    }
}

// 도감의 "📷 실사" 화면: 갈래별로 사진 카드를 보고, 누르면 크게 본다.
@Composable
fun RealPhotoScreen() {
    val context = LocalContext.current
    val data = remember { RealPhotos.data(context) }
    val cats = listOf("동물", "식물", "자연·생활", "광물")
    var cat by remember { mutableStateOf(cats[0]) }
    var open by remember { mutableStateOf<Species?>(null) }
    val list = remember(cat) { data.species.filter { it.cat == cat } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cats.forEach { c ->
                FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text("$c ${data.species.count { it.cat == c }}") })
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(list, key = { it.id }) { s ->
                Column(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { open = s }.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PhotoImage(s.file, 300, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)), ContentScale.Crop)
                    Spacer(Modifier.height(4.dp))
                    val n = remember(s.id) { RealPhotos.variantsOf(context, s.id).size }
                    IconText(
                        if (n > 0) "${s.name} [paw]$n" else s.name,
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1
                    )
                }
            }
        }
    }
    val o = open
    var variant by remember { mutableStateOf<Variant?>(null) }
    if (o != null) {
        val vs = remember(o.id) { RealPhotos.variantsOf(context, o.id) }
        PhotoDialog(
            o.name, listOf(PhotoFile(o.file, "", o.author, o.license)), o.lines,
            extra = if (vs.isEmpty()) null else ({
                val groups = vs.map { it.group }.filter { it.isNotEmpty() }.distinct()
                var grp by remember(o.id) { mutableStateOf<String?>(null) }
                val shown = if (grp == null) vs else vs.filter { it.group == grp }
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconText("[paw] ${o.name}의 여러 종류 (${vs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (groups.isNotEmpty()) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = grp == null, onClick = { grp = null }, label = { Text("전체 ${vs.size}") })
                            groups.forEach { g ->
                                FilterChip(selected = grp == g, onClick = { grp = g }, label = { Text("$g ${vs.count { it.group == g }}") })
                            }
                        }
                    }
                    shown.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { v ->
                                Column(
                                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { variant = v }.padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    PhotoImage(v.file, 300, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)), ContentScale.Crop)
                                    Text(v.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            })
        ) { open = null }
    }
    val v = variant
    if (v != null) PhotoDialog(v.name, listOf(PhotoFile(v.file, "", v.author, v.license)), v.lines) { variant = null }
}
