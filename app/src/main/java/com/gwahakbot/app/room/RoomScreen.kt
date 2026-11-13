package com.gwahakbot.app.room

import com.gwahakbot.app.ui.IconText
import com.gwahakbot.app.ui.EmojiText

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

// 내 실험실(꾸미기 방) 화면.
// - 가구(책상, 선반, 실험대)를 누르면 스킨을 고르고, 가진 방 소품을 가구 위에 올린다(가구마다 1개).
// - 벽·바닥·창문·천장에 붙는 소품은 "배경"으로 하나만 고른다.
// - 태극기 날에는 방에 태극기 액자가 걸리고 안내 한 줄이 보인다.
// 1차에는 그림이 없어서 이모지와 이름으로 보여 준다(그림은 목요일부터).

private val FURNITURE_NAME = mapOf(Furniture.DESK to "책상", Furniture.SHELF to "선반", Furniture.LAB_TABLE to "실험대", Furniture.STUDY to "공부 책상")
private val FURNITURE_ICON = mapOf(Furniture.DESK to com.gwahakbot.app.R.drawable.ic_furn_desk, Furniture.SHELF to com.gwahakbot.app.R.drawable.ic_furn_shelf, Furniture.LAB_TABLE to com.gwahakbot.app.R.drawable.ic_furn_lab, Furniture.STUDY to com.gwahakbot.app.R.drawable.ic_furn_study)

private fun selectedMapOf(context: android.content.Context): Map<Furniture, String?> =
    Furniture.values().associateWith { RoomStore.selected(context, it) }

private fun placedMapOf(context: android.content.Context): Map<Furniture, List<String>> =
    Furniture.values().associateWith { RoomStore.placed(context, it) }

private fun nameOf(id: String): String = DECOR_ITEMS.firstOrNull { it.id == id }?.name ?: id

@Composable
fun RoomScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    val cookies by repo.totalCookies().collectAsState(initial = 0)
    val today = remember { LocalDate.now() }

    var owned by remember { mutableStateOf(RoomStore.owned(context)) }
    var selected by remember { mutableStateOf(selectedMapOf(context)) }
    var placed by remember { mutableStateOf(placedMapOf(context)) }
    var background by remember { mutableStateOf(RoomStore.background(context)) }
    var wallpaper by remember { mutableStateOf(RoomStore.wallpaper(context)) }
    var chosen by remember { mutableStateOf<Furniture?>(null) }
    var askBuy by remember { mutableStateOf<Skin?>(null) }
    var detailSkin by remember { mutableStateOf<Skin?>(null) }
    var message by remember { mutableStateOf("") }

    val decorOwned = RoomStore.decorOwned(context)
    val ownedRoomDecor = DECOR_ITEMS.filter { it.kind == DecorKind.ROOM && it.id in decorOwned }
    val flagText = flagMessage(today)
    // 마지막으로 놀러 온 마스코트와 그 한마디(방에 머문다). 아직 방문이 없으면 비워 둔다.
    val visitor = RoomStore.lastVisitor(context)?.let { id -> ROOM_MASCOTS.firstOrNull { it.id == id } }
    val visitorLine = remember(visitor?.id) { visitor?.let { visitLine(it) } }

    // 다이얼로그 창 안에서는 내비게이션 바 여백이 0으로 들어와 "닫기" 버튼이 바에 가려진다.
    // 그래서 액티비티 창의 실제 하단 내비게이션 바 높이를 읽어 그 위에 0.5cm(약 19dp)를 더 띄운다.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val navBottom = remember(context) {
        val activity = context as? android.app.Activity
        val px = activity?.window?.decorView?.let { decor ->
            androidx.core.view.ViewCompat.getRootWindowInsets(decor)
                ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars())?.bottom
        } ?: 0
        // 값을 못 읽으면 일반적인 내비게이션 바 높이(약 48dp)를 쓴다.
        if (px > 0) (px / density.density).dp else 48.dp
    }

    // decorFitsSystemWindows = true: 다이얼로그 창이 시스템 바 사이에 놓이도록 한다.
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = navBottom + 19.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("내 실험실", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    com.gwahakbot.app.ui.StatPill(com.gwahakbot.app.R.drawable.ic_stat_cookie, "$cookies")
                }

                // 태극기 날: 벽에 태극기 액자가 걸린다(액자 그림은 목요일부터, 지금은 이모지).
                if (flagText != null) {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            EmojiText("🇰🇷 벽에 태극기 액자가 걸려 있어요", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(flagText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                RoomScene(
                    selected = selected,
                    placed = placed,
                    backgroundId = background,
                    wallpaperId = wallpaper,
                    flagDay = flagText != null,
                    today = today,
                    onFurnitureClick = { chosen = it; message = "" },
                    visitor = visitor,
                    visitorLine = visitorLine,
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("가구를 누르면 스킨을 고르고, 소품을 올릴 수 있어요.", style = MaterialTheme.typography.bodyMedium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Furniture.values().forEach { f ->
                                val skinName = selected[f]?.let { id -> ROOM_SKINS.firstOrNull { it.id == id }?.name } ?: "기본"
                                OutlinedButton(
                                    onClick = { chosen = f; message = "" },
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        FURNITURE_ICON[f]?.let { com.gwahakbot.app.ui.IconChip(it, 36.dp) }
                                        Text(FURNITURE_NAME[f] ?: "")
                                        Text(skinName, style = MaterialTheme.typography.labelSmall)
                                        Text("소품 ${placed[f]?.size ?: 0}/$MAX_PER_SLOT", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // 벽지: 무료로 언제든 바꾼다. 누르면 바로 벽에 적용된다.
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("벽지 고르기 (무료)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            WALLPAPERS.forEach { wp ->
                                val on = wallpaper == wp.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(72.dp).clickable {
                                        RoomStore.setWallpaper(context, wp.id)
                                        wallpaper = wp.id
                                        message = "벽지를 ${wp.name}(으)로 바꿨어요."
                                    },
                                ) {
                                    WallpaperFill(
                                        wp.id,
                                        Modifier.size(width = 64.dp, height = 44.dp)
                                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                            .border(
                                                if (on) 3.dp else 1.dp,
                                                if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                                            ),
                                    )
                                    IconText(
                                        (if (on) "[ok] " else "") + wp.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                chosen?.let { f ->
                    Text("${FURNITURE_NAME[f]} 스킨", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    com.gwahakbot.app.ui.ChoiceCard(
                        title = "기본 모습",
                        subtitle = if (selected[f] == null) "사용 중" else "눌러서 기본 모습으로 바꾸기",
                        checked = selected[f] == null,
                        onClick = {
                            RoomStore.clearSelected(context, f)
                            selected = selectedMapOf(context)
                            message = "기본 모습으로 바꿨어요."
                        }
                    )

                    // 가진 스킨 + 지금 파는 스킨(월별 한정은 그 달만, 레어는 이번 주 진열만)
                    ROOM_SKINS.filter { skin ->
                        skin.furniture == f && (skin.id in owned || (isOnSale(skin.sale, today) &&
                            (skin.rarity != Rarity.RARE || RareRotation.isAvailable(context, "skin", skin.id, today))))
                    }.forEach { skin ->
                        val has = skin.id in owned
                        val inUse = selected[f] == skin.id
                        com.gwahakbot.app.ui.ChoiceCard(
                            title = skin.name,
                            subtitle = when {
                                inUse -> "${skin.rarity.label} · 사용 중"
                                has -> "${skin.rarity.label} · 눌러서 고르기"
                                else -> skin.rarity.label
                            },
                            price = if (has) null else skin.price,
                            checked = inUse,
                            leading = { DecorImage(id = skin.imageId, folder = skin.imageFolder, size = 60.dp) },
                            onClick = { detailSkin = skin; message = "" }
                        )
                    }

                    // 가구 위에 올린 소품
                    Text("${FURNITURE_NAME[f]} 위의 소품 (${placed[f]?.size ?: 0}/$MAX_PER_SLOT)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val onTop = placed[f].orEmpty()
                    if (onTop.isEmpty()) {
                        Text("아직 올린 소품이 없어요.", style = MaterialTheme.typography.bodyMedium)
                    }
                    onTop.forEach { id ->
                        com.gwahakbot.app.ui.ChoiceCard(
                            title = nameOf(id),
                            subtitle = "올려 둠 · 눌러서 내리기",
                            checked = true,
                            leading = { DecorImage(id = id, size = 48.dp) },
                            onClick = {
                                RoomStore.unplaceItem(context, f, id)
                                placed = placedMapOf(context)
                                message = "${nameOf(id)}을 내렸어요."
                            }
                        )
                    }

                    // 올릴 수 있는 소품: 가진 것 중 이 가구에 맞는 것
                    val canPlace = ownedRoomDecor.filter { it.slot == f.decorSlot && it.id !in onTop }
                    if (canPlace.isEmpty()) {
                        Text("이 가구에 올릴 수 있는 소품이 없어요. 상점에서 사 봐요!", style = MaterialTheme.typography.bodyMedium)
                    }
                    canPlace.forEach { d ->
                        com.gwahakbot.app.ui.ChoiceCard(
                            title = d.name,
                            subtitle = "눌러서 올리기",
                            leading = { DecorImage(id = d.id, size = 48.dp) },
                            onClick = {
                                if (RoomStore.placeItem(context, f, d.id)) {
                                    placed = placedMapOf(context)
                                    message = "${d.name}을 올렸어요!"
                                } else {
                                    message = "${FURNITURE_NAME[f]}에는 ${MAX_PER_SLOT}개까지만 올릴 수 있어요."
                                }
                            }
                        )
                    }
                }

                // 배경: 벽·바닥·창문·천장에 붙는 소품 중 하나
                Text("방 배경", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                com.gwahakbot.app.ui.ChoiceCard(
                    title = "배경 소품 없음",
                    subtitle = if (background == null) "사용 중" else "눌러서 빼기",
                    checked = background == null,
                    onClick = {
                        RoomStore.setBackground(context, null)
                        background = null
                        message = "배경 소품을 뺐어요."
                    }
                )
                ownedRoomDecor.filter { it.slot == null }.forEach { d ->
                    com.gwahakbot.app.ui.ChoiceCard(
                        title = d.name,
                        subtitle = if (background == d.id) "사용 중" else "눌러서 바꾸기",
                        checked = background == d.id,
                        leading = { DecorImage(id = d.id, size = 48.dp) },
                        onClick = {
                            RoomStore.setBackground(context, d.id)
                            background = d.id
                            message = "${d.name}으로 바꿨어요."
                        }
                    )
                }

                if (message.isNotEmpty()) {
                    Text(message, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("닫기") }
            }
        }
    }

    detailSkin?.let { skin ->
        val has = skin.id in owned
        val enough = cookies >= skin.price
        ItemDetailPopup(
            title = skin.name,
            imageId = skin.imageId,
            imageFolder = skin.imageFolder,
            lines = skinInfo(skin, today),
            priceText = if (has) null else "[cookie] ${skin.price}",
            statusText = when {
                has && selected[skin.furniture] == skin.id -> "[ok] 지금 쓰고 있어요"
                has -> null
                !enough -> "쿠키가 ${skin.price - cookies}개 더 필요해요"
                else -> null
            },
            actionLabel = if (has) "고르기" else "사기",
            actionEnabled = has || enough,
            onAction = {
                detailSkin = null
                if (has) {
                    RoomStore.select(context, skin)
                    selected = selectedMapOf(context)
                    message = "${skin.name}으로 바꿨어요."
                } else askBuy = skin
            },
            onClose = { detailSkin = null },
        )
    }

    askBuy?.let { skin ->
        AlertDialog(
            onDismissRequest = { askBuy = null },
            title = { Text(skin.name) },
            text = { IconText("[cookie] ${skin.price}쿠키로 살까요?") },
            confirmButton = {
                TextButton(onClick = {
                    val target = skin
                    askBuy = null
                    scope.launch {
                        val result = RoomStore.buy(context, repo, target)
                        owned = RoomStore.owned(context)
                        selected = selectedMapOf(context)
                        message = when (result) {
                            BuyResult.Bought -> "${target.name}을 샀어요!"
                            BuyResult.AlreadyOwned -> "이미 가지고 있어요."
                            BuyResult.NotEnoughCookies -> "쿠키가 모자라요. 실험을 더 해 봐요!"
                        }
                    }
                }) { Text("네") }
            },
            dismissButton = { TextButton(onClick = { askBuy = null }) { Text("아니요") } }
        )
    }
}

/**
 * 실험을 끝내서 마스코트가 놀러 왔을 때 보여 주는 카드.
 * 발도장 쿠키 1개를 주고, 그 표시는 2초 뒤에 사라진다. 카드는 "고마워!"를 눌러야 닫힌다.
 */
@Composable
fun VisitCard(visit: Visit, repo: ProgressRepository, onClose: () -> Unit) {
    var stampShown by remember(visit) { mutableStateOf(true) }
    LaunchedEffect(visit) {
        repo.addCookies(1, "room_visit", visit.topic.name)
        delay(2000)
        stampShown = false
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconText(
                "[paw] " + greetingOf(visit.topic, visit.visitor),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconText("[chat] " + visitLine(visit.visitor), style = MaterialTheme.typography.bodyLarge)
            if (stampShown) {
                IconText("[cookie] +1 발도장!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onClose) { Text("고마워!") }
        }
    }
}
