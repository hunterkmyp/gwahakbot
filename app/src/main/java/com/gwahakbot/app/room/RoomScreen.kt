package com.gwahakbot.app.room

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
// - 가구(책상, 선반, 실험대)를 누르면 스킨을 고르고, 가진 방 소품을 가구 위에 올린다(가구마다 최대 3개).
// - 벽·바닥·창문·천장에 붙는 소품은 "배경"으로 하나만 고른다.
// - 태극기 날에는 방에 태극기 액자가 걸리고 안내 한 줄이 보인다.
// 1차에는 그림이 없어서 이모지와 이름으로 보여 준다(그림은 목요일부터).

private val FURNITURE_NAME = mapOf(Furniture.DESK to "책상", Furniture.SHELF to "선반", Furniture.LAB_TABLE to "실험대")
private val FURNITURE_EMOJI = mapOf(Furniture.DESK to "🪑", Furniture.SHELF to "📚", Furniture.LAB_TABLE to "🧪")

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
    var chosen by remember { mutableStateOf<Furniture?>(null) }
    var askBuy by remember { mutableStateOf<Skin?>(null) }
    var message by remember { mutableStateOf("") }

    val decorOwned = RoomStore.decorOwned(context)
    val ownedRoomDecor = DECOR_ITEMS.filter { it.kind == DecorKind.ROOM && it.id in decorOwned }
    val flagText = flagMessage(today)

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏠 내 실험실", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("🍪 ${cookies}개", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                // 태극기 날: 벽에 태극기 액자가 걸린다(액자 그림은 목요일부터, 지금은 이모지).
                if (flagText != null) {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("🇰🇷 벽에 태극기 액자가 걸려 있어요", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(flagText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("가구를 누르면 스킨을 고르고, 소품을 올릴 수 있어요.", style = MaterialTheme.typography.bodyMedium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Furniture.values().forEach { f ->
                                val skinName = selected[f]?.let { id -> ROOM_SKINS.firstOrNull { it.id == id }?.name } ?: "기본"
                                OutlinedButton(onClick = { chosen = f; message = "" }) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(FURNITURE_EMOJI[f] ?: "")
                                        Text(FURNITURE_NAME[f] ?: "")
                                        Text(skinName, style = MaterialTheme.typography.labelSmall)
                                        Text("소품 ${placed[f]?.size ?: 0}/\${MAX_PER_SLOT}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                chosen?.let { f ->
                    Text("${FURNITURE_NAME[f]} 스킨", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            RoomStore.clearSelected(context, f)
                            selected = selectedMapOf(context)
                            message = "기본 모습으로 바꿨어요."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (selected[f] == null) "✓ 기본 모습 (사용 중)" else "기본 모습으로 바꾸기") }

                    ROOM_SKINS.filter { it.furniture == f }.forEach { skin ->
                        val has = skin.id in owned
                        val inUse = selected[f] == skin.id
                        OutlinedButton(
                            onClick = {
                                if (has) {
                                    RoomStore.select(context, skin)
                                    selected = selectedMapOf(context)
                                    message = "${skin.name}으로 바꿨어요."
                                } else {
                                    askBuy = skin
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                when {
                                    inUse -> "✓ ${skin.name} (사용 중)"
                                    has -> "${skin.name} 고르기"
                                    else -> "${skin.name} · 🍪 ${skin.price}"
                                }
                            )
                        }
                    }

                    // 가구 위에 올린 소품
                    Text("${FURNITURE_NAME[f]} 위의 소품 (${placed[f]?.size ?: 0}/${MAX_PER_SLOT}MAX_PER_SLOT)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val onTop = placed[f].orEmpty()
                    if (onTop.isEmpty()) {
                        Text("아직 올린 소품이 없어요.", style = MaterialTheme.typography.bodyMedium)
                    }
                    onTop.forEach { id ->
                        OutlinedButton(
                            onClick = {
                                RoomStore.unplaceItem(context, f, id)
                                placed = placedMapOf(context)
                                message = "${nameOf(id)}을 내렸어요."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("✓ ${nameOf(id)} (내리기)") }
                    }

                    // 올릴 수 있는 소품: 가진 것 중 이 가구에 맞는 것
                    val canPlace = ownedRoomDecor.filter { it.slot == f && it.id !in onTop }
                    if (canPlace.isEmpty()) {
                        Text("이 가구에 올릴 수 있는 소품이 없어요. 상점에서 사 봐요!", style = MaterialTheme.typography.bodyMedium)
                    }
                    canPlace.forEach { d ->
                        OutlinedButton(
                            onClick = {
                                if (RoomStore.placeItem(context, f, d.id)) {
                                    placed = placedMapOf(context)
                                    message = "${d.name}을 올렸어요!"
                                } else {
                                    message = "${FURNITURE_NAME[f]}에는 ${MAX_PER_SLOT}개까지만 올릴 수 있어요."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("${d.name} 올리기") }
                    }
                }

                // 배경: 벽·바닥·창문·천장에 붙는 소품 중 하나
                Text("방 배경", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = {
                        RoomStore.setBackground(context, null)
                        background = null
                        message = "기본 벽으로 바꿨어요."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (background == null) "✓ 기본 벽 (사용 중)" else "기본 벽") }
                ownedRoomDecor.filter { it.slot == null }.forEach { d ->
                    OutlinedButton(
                        onClick = {
                            RoomStore.setBackground(context, d.id)
                            background = d.id
                            message = "${d.name}으로 바꿨어요."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (background == d.id) "✓ ${d.name} (사용 중)" else d.name) }
                }

                if (message.isNotEmpty()) {
                    Text(message, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("닫기") }
            }
        }
    }

    askBuy?.let { skin ->
        AlertDialog(
            onDismissRequest = { askBuy = null },
            title = { Text(skin.name) },
            text = { Text("🍪 ${skin.price}쿠키로 살까요?") },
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
                            BuyResult.NotEnoughCookies -> "쿠키가 조금 모자라요. 실험을 더 해 봐요!"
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
            Text(
                "🐾 " + greetingOf(visit.topic, visit.visitor),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("💬 " + visitLine(visit.visitor), style = MaterialTheme.typography.bodyLarge)
            if (stampShown) {
                Text("🍪 +1 발도장!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onClose) { Text("고마워!") }
        }
    }
}
