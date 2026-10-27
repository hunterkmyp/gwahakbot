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
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import kotlinx.coroutines.launch
import java.time.LocalDate

// 상점 탭: 쿠키로 방 소품과 마스코트 소품을 산다. 가구 스킨은 방 화면에서 산다.
// 한정 탭: 달마다 한 달 동안만, 특별한 날(광복절·국군의 날·할로윈)에만 하루 동안 파는 유니크 소품.
// 한정 소품은 판매 기간 밖이면 살 수 없다. 산 소품은 "가진 것"에 쌓인다. 방에 놓는 것은 방 화면에서 한다.

private enum class ShopTab(val label: String) {
    ROOM("방 소품"),
    MASCOT("마스코트 소품"),
    LIMITED("한정"),
}

@Composable
fun ShopScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    val cookies by repo.totalCookies().collectAsState(initial = 0)
    val today = remember { LocalDate.now() }

    var owned by remember { mutableStateOf(RoomStore.decorOwned(context)) }
    var tab by remember { mutableStateOf(ShopTab.ROOM) }
    var askBuy by remember { mutableStateOf<Decor?>(null) }
    var message by remember { mutableStateOf("") }

    val items = when (tab) {
        ShopTab.ROOM -> DECOR_ITEMS.filter { it.kind == DecorKind.ROOM && it.sale == Sale.Always }
        ShopTab.MASCOT -> DECOR_ITEMS.filter { it.kind == DecorKind.MASCOT }
        ShopTab.LIMITED -> DECOR_ITEMS.filter { it.kind == DecorKind.ROOM && it.sale != Sale.Always }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🛍️ 상점", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("🍪 ${cookies}개", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Text(
            "쿠키로 소품을 살 수 있어요. 일반은 30쿠키, 레어는 100쿠키, 한정(유니크)은 500쿠키예요.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShopTab.values().forEach { t ->
                OutlinedButton(onClick = { tab = t; message = "" }) {
                    Text(if (tab == t) "✓ ${t.label}" else t.label)
                }
            }
        }

        if (tab == ShopTab.LIMITED) {
            Text(
                "한정 소품은 정해진 기간에만 살 수 있어요. 지난 한정 소품은 다시 살 수 없어요.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Text(
            "가진 것 ${items.count { it.id in owned }} / ${items.size}",
            style = MaterialTheme.typography.labelLarge,
        )

        items.forEach { d ->
            val has = d.id in owned
            val onSale = isOnSale(d.sale, today)
            val label = when {
                has -> "✓ ${d.name} (가짐)"
                d.sale == Sale.Always -> "${d.name} · ${d.rarity.label} · 🍪 ${d.price}"
                onSale -> "${d.name} · ${d.rarity.label} · 🍪 ${d.price} · ${saleText(d.sale)} 판매 중"
                else -> "${d.name} · ${d.rarity.label} · ${saleText(d.sale)} 판매 (지금은 못 사요)"
            }
            OutlinedButton(
                onClick = {
                    when {
                        has -> message = "이미 가지고 있어요."
                        !onSale -> message = "${d.name}은 ${saleText(d.sale)} 살 수 있어요."
                        else -> askBuy = d
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(label)
            }
        }

        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }

    askBuy?.let { d ->
        AlertDialog(
            onDismissRequest = { askBuy = null },
            title = { Text(d.name) },
            text = { Text("${d.rarity.label} 등급, 🍪 ${d.price}쿠키로 살까요?") },
            confirmButton = {
                TextButton(onClick = {
                    val target = d
                    askBuy = null
                    scope.launch {
                        // 판매 기간을 한 번 더 확인한다(창을 연 뒤 날짜가 바뀌었을 수 있다).
                        if (!isOnSale(target.sale, LocalDate.now())) {
                            message = "${target.name}은 지금은 판매 기간이 아니에요."
                            return@launch
                        }
                        val result = RoomStore.buyDecor(context, repo, target)
                        owned = RoomStore.decorOwned(context)
                        message = when (result) {
                            BuyResult.Bought -> "${target.name}을 샀어요!"
                            BuyResult.AlreadyOwned -> "이미 가지고 있어요."
                            BuyResult.NotEnoughCookies -> "쿠키가 조금 모자라요. 실험을 더 해 봐요!"
                        }
                    }
                }) { Text("네") }
            },
            dismissButton = { TextButton(onClick = { askBuy = null }) { Text("아니요") } },
        )
    }
}
