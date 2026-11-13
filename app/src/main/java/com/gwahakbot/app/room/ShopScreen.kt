package com.gwahakbot.app.room

import com.gwahakbot.app.ui.IconText

import androidx.compose.runtime.DisposableEffect

import com.gwahakbot.app.SoundManager

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.ProgressRepository
import com.gwahakbot.app.data.db.GwahakDatabase
import kotlinx.coroutines.launch
import java.time.LocalDate

// 상점 탭: 쿠키로 방 소품과 마스코트 소품을 산다. 가구 스킨은 방 화면에서 산다.
// 한정 탭: 달마다 한 달 동안만, 특별한 날(광복절·국군의 날·할로윈)에만 하루 동안 파는 유니크 소품(방 소품, 마스코트 소품).
// 한정 소품은 판매 기간 밖이면 살 수 없다. 산 소품은 "가진 것"에 쌓인다. 방에 놓는 것은 방 화면에서 한다.

private enum class ShopTab(val labelRes: Int) {
    ROOM(com.gwahakbot.app.R.string.shop_tab_room),
    MASCOT(com.gwahakbot.app.R.string.shop_tab_mascot),
    LIMITED(com.gwahakbot.app.R.string.shop_tab_limited),
}

@Composable
fun ShopScreen() {
    DisposableEffect(Unit) {
        SoundManager.playBgm(SoundManager.Bgm.BRIGHT)
        onDispose { SoundManager.playBgm(SoundManager.Bgm.MAIN) }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProgressRepository(GwahakDatabase.get(context)) }
    val cookies by repo.totalCookies().collectAsState(initial = 0)
    val today = remember { LocalDate.now() }

    var owned by remember { mutableStateOf(RoomStore.decorOwned(context)) }
    var tab by remember { mutableStateOf(ShopTab.ROOM) }
    var askBuy by remember { mutableStateOf<Decor?>(null) }
    var message by remember { mutableStateOf("") }

    val overlayId = remember { holidayOverlayId(today) }
    var ownerLine by remember { mutableStateOf(OwnerLines.greet.random()) }
    var detail by remember { mutableStateOf<Decor?>(null) }
    fun say(group: List<OwnerLine>) {
        val choices = group.filter { it.text != ownerLine.text }.ifEmpty { group }
        ownerLine = choices.random()
    }

    // 레어는 이번 주 진열(주간 순환)에 든 것만 보인다. 이미 가진 것은 계속 보인다.
    fun shown(d: Decor): Boolean = d.id in owned || d.rarity != Rarity.RARE || d.sale != Sale.Always ||
        RareRotation.isAvailable(context, if (d.kind == DecorKind.ROOM) "room" else "mascot", d.id, today)

    val items = when (tab) {
        ShopTab.ROOM -> DECOR_ITEMS.filter { it.kind == DecorKind.ROOM && it.sale == Sale.Always && shown(it) }
        ShopTab.MASCOT -> DECOR_ITEMS.filter { it.kind == DecorKind.MASCOT && it.sale == Sale.Always && shown(it) }
        ShopTab.LIMITED -> DECOR_ITEMS.filter { it.sale != Sale.Always }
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
            Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.shop_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            com.gwahakbot.app.ui.StatPill(com.gwahakbot.app.R.drawable.ic_stat_cookie, "$cookies")
        }
        ShopOwnerHeader(line = ownerLine, overlayId = overlayId, onTapOwner = {
            val pool = OwnerLines.greet + OwnerLines.info + OwnerLines.idle +
                (if (tab != ShopTab.LIMITED) OwnerLines.rare else emptyList()) +
                (if (tab == ShopTab.LIMITED || overlayId != null) OwnerLines.event else emptyList())
            say(pool)
        })
        Text(
            androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.shop_desc),
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShopTab.values().forEach { t ->
                androidx.compose.material3.FilterChip(
                    selected = tab == t,
                    onClick = {
                        tab = t; message = ""
                        say(if (t == ShopTab.LIMITED) OwnerLines.event else OwnerLines.rare)
                    },
                    label = {
                        Text(androidx.compose.ui.res.stringResource(t.labelRes), maxLines = 1, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    },
                    modifier = Modifier.weight(1f).height(44.dp)
                )
            }
        }

        if (tab != ShopTab.LIMITED) {
            Text(
                "레어는 매주 일요일에 진열이 바뀌어요. 다음 교체까지 ${daysUntilRotation(today)}일 남았어요.",
                style = MaterialTheme.typography.bodySmall,
            )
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
            val unavailable = !has && !onSale && d.sale != Sale.Always
            val sub = when {
                has -> "${d.rarity.label} · 가지고 있어요"
                d.sale == Sale.Always -> d.rarity.label
                onSale -> "${d.rarity.label} · ${saleText(d.sale)} 판매 중"
                else -> "${d.rarity.label} · ${saleText(d.sale)} 판매 (지금은 못 사요)"
            }
            com.gwahakbot.app.ui.ChoiceCard(
                title = d.name,
                subtitle = sub,
                price = if (has || unavailable) null else d.price,
                checked = has,
                warn = unavailable,
                leading = { DecorImage(id = d.id, size = 60.dp) },
                onClick = { detail = d; message = "" }
            )
        }

        if (message.isNotEmpty()) {
            Text(message, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }

    detail?.let { d ->
        val has = d.id in owned
        val onSale = isOnSale(d.sale, today)
        val enough = cookies >= d.price
        ItemDetailPopup(
            title = d.name,
            imageId = d.id,
            imageFolder = "items",
            lines = decorInfo(d, today),
            priceText = "[cookie] ${d.price}",
            statusText = when {
                has -> "[ok] 이미 가지고 있어요"
                !onSale -> "지금은 살 수 없어요"
                !enough -> "쿠키가 ${d.price - cookies}개 더 필요해요"
                else -> null
            },
            actionLabel = if (has) null else "사기",
            actionEnabled = !has && onSale && enough,
            onAction = { detail = null; askBuy = d },
            onClose = {
                detail = null
                if (has) say(OwnerLines.owned) else if (!onSale) say(OwnerLines.closed) else if (!enough) say(OwnerLines.short)
            },
        )
    }

    askBuy?.let { d ->
        AlertDialog(
            onDismissRequest = { askBuy = null },
            title = { Text(d.name) },
            text = { IconText("${d.rarity.label} 등급, [cookie] ${d.price}쿠키로 살까요?") },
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
                            BuyResult.Bought -> { say(OwnerLines.bought); "${target.name}을 샀어요!" }
                            BuyResult.AlreadyOwned -> { say(OwnerLines.owned); "이미 가지고 있어요." }
                            BuyResult.NotEnoughCookies -> { say(OwnerLines.short); "쿠키가 모자라요. 실험을 더 해 봐요!" }
                        }
                    }
                }) { Text("네") }
            },
            dismissButton = { TextButton(onClick = { askBuy = null }) { Text("아니요") } },
        )
    }
}
