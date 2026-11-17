package com.gwahakbot.app.ui

import kotlinx.coroutines.flow.first
import android.content.Context
import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 계층 도감: 분류(곤충·동물·식물·광석…) → 대분류(g1) → 소분류(g2) → 개체 카드.
// 데이터: assets/data/dex/<key>.json, 사진: assets/real_photos/<file>.
@Serializable
data class DexEntry(
    val id: String, val name: String, val sci: String = "", val sup: String = "", val g1: String = "", val g2: String = "",
    val file: String, val author: String = "", val license: String = "", val lines: List<String> = emptyList()
)

@Serializable
data class DexFile(val cat: String = "", val entries: List<DexEntry> = emptyList())

object Dex {
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = HashMap<String, DexFile>()

    @Synchronized
    fun load(context: Context, key: String): DexFile = cache.getOrPut(key) {
        val store = com.gwahakbot.app.data.ProfileStore(context)
        val userLang = kotlinx.coroutines.runBlocking { store.appLanguage.first() }
        val sysLang = java.util.Locale.getDefault().language
        val lang = if (userLang == "system") sysLang else userLang

        try {
            try {
                context.assets.open("data/$lang/dex/$key.json").use { json.decodeFromString<DexFile>(it.readBytes().decodeToString().trimStart('\uFEFF')) }
            } catch (e: Exception) {
                context.assets.open("data/dex/$key.json").use { json.decodeFromString<DexFile>(it.readBytes().decodeToString().trimStart('\uFEFF')) }
            }
        } catch (e: Exception) {
            DexFile()
        }
    }
}

// 영문 이름과 서식지(광물은 분포): assets/data/dex/extra.tsv — 줄마다 "분류키<TAB>이름<TAB>영문명<TAB>서식지·분포".
object DexExtra {
    class Info(val en: String, val place: String)
    private var map: HashMap<String, Info>? = null

    @Synchronized
    fun get(context: Context, key: String, name: String): Info? {
        val store = com.gwahakbot.app.data.ProfileStore(context)
        val userLang = kotlinx.coroutines.runBlocking { store.appLanguage.first() }
        val sysLang = java.util.Locale.getDefault().language
        val lang = if (userLang == "system") sysLang else userLang
        val m = map ?: HashMap<String, Info>().also { mm ->
            try {
                try {
                    context.assets.open("data/$lang/dex/extra.tsv").use { s ->
                        s.readBytes().decodeToString().trimStart('\uFEFF').lineSequence().forEach { line ->
                            val p = line.split('\t')
                            if (p.size >= 3) mm[p[0].trim() + "|" + p[1].trim()] = Info(p[2].trim(), p.getOrElse(3) { "" }.trim())
                        }
                    }
                } catch (e: Exception) {
                    context.assets.open("data/dex/extra.tsv").use { s ->
                        s.readBytes().decodeToString().trimStart('\uFEFF').lineSequence().forEach { line ->
                            val p = line.split('\t')
                            if (p.size >= 3) mm[p[0].trim() + "|" + p[1].trim()] = Info(p[2].trim(), p.getOrElse(3) { "" }.trim())
                        }
                    }
                }
            } catch (e: Exception) { }
        }.also { map = it }
        return m[key + "|" + name]
    }
}

@Composable
private fun DexImage(file: String, maxPx: Int, modifier: Modifier) {
    val context = LocalContext.current
    val bmp by produceState<Bitmap?>(null, file) { value = withContext(Dispatchers.IO) { RealPhotos.load(context, file, maxPx) } }
    val b = bmp
    if (b != null) Image(b.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
    else Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
}

// 1단계: 대분류 카드(개·말·소 / 나비·나방…) → 2단계: 소분류(품종·종) 카드. 윗줄 칩은 큰 갈래(포유류·조류…)로 거른다.
@Composable
fun DexScreen(key: String) {
    // 번역: 이 도감의 사전을 먼저 찾는다(예: 도감의 "염소"는 goat, 화학 문제의 "염소"는 chlorine).
    L.scopes = listOf("dex_$key", "dex_extra", "photos")
    androidx.compose.runtime.DisposableEffect(key) { onDispose { L.scopes = emptyList() } }
    val context = LocalContext.current
    val data = remember(key) { Dex.load(context, key) }
    var sel by remember(key) { mutableStateOf<String?>(null) }
    var sup by remember(key) { mutableStateOf<String?>(null) }
    var sub by remember(key) { mutableStateOf<String?>(null) }
    var open by remember(key) { mutableStateOf<DexEntry?>(null) }
    androidx.activity.compose.BackHandler(enabled = sel != null) { sel = null; sub = null }

    val groups = remember(key, sup) {
        data.entries.filter { sup == null || it.sup == sup }.groupBy { it.g1 }.toList()
    }
    val sups = remember(key) { data.entries.map { it.sup }.filter { it.isNotEmpty() }.distinct() }

    Column(Modifier.fillMaxSize()) {
        if (sel == null) {
            if (sups.isNotEmpty()) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = sup == null, onClick = { sup = null }, label = { Text("전체") })
                    sups.forEach { s ->
                        FilterChip(selected = sup == s, onClick = { sup = s }, label = { Text(s) })
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (data.entries.isEmpty()) Text("도감 데이터를 불러오지 못했어요.")
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(groups, key = { it.first }) { (g, list) ->
                    Column(
                        Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)
                            .clickable { if (list.size == 1) open = list[0] else { sel = g; sub = null } }.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DexImage(list[0].file, 300, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.height(4.dp))
                        // 영어 이름은 길어서 두 줄까지 보여 준다(한국어는 거의 한 줄).
                        Text(g, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 2,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        // "12가지" 같은 낱말이 문제 사전에 "12"로 들어 있어 틀("{0}가지")로 직접 번역한다.
                        if (list.size > 1) Text(L.t("{0}가지").replace("{0}", list.size.toString()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        } else {
            val all = remember(key, sel) { data.entries.filter { it.g1 == sel } }
            val subs = remember(key, sel) { all.map { it.g2 }.filter { it.isNotEmpty() }.distinct() }
            androidx.compose.material3.TextButton(onClick = { sel = null; sub = null }) { EmojiText("← 도감 목록", fontWeight = FontWeight.Bold) }
            Text("${L.t(sel ?: "")} ${all.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (subs.size > 1) {
                Spacer(Modifier.height(6.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = sub == null, onClick = { sub = null }, label = { Text("모두 ${all.size}") })
                    subs.forEach { s ->
                        FilterChip(selected = sub == s, onClick = { sub = s }, label = { Text("${L.t(s)} ${all.count { it.g2 == s }}") })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            val list = all.filter { sub == null || it.g2 == sub }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id }) { e ->
                    Column(
                        Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)
                            .clickable { open = e }.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DexImage(e.file, 300, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.height(4.dp))
                        Text(e.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
    val o = open
    if (o != null) {
        val info = DexExtra.get(context, key, o.name)
        val head = buildList {
            if (info != null && info.place.isNotEmpty()) add((if (key == "mineral") "분포: " else if (key == "nature") "어디서: " else "서식지: ") + info.place)
        }
        val tail = if (o.sci.isNotEmpty()) listOf("학명: ${o.sci}") else emptyList()
        // 한국어 모드: "한글명 (영문명)", 다른 언어 모드: 영문명만(한글 이름을 보이지 않는다).
        val title = if (info != null && info.en.isNotEmpty()) (if (L.active) info.en else "${o.name} (${info.en})") else o.name
        PhotoDialog(title, listOf(PhotoFile(o.file, "", o.author, o.license)), head + o.lines + tail) { open = null }
    }
}
