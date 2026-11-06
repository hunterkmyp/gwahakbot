package com.gwahakbot.app.room

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

/** 쿠키봉 상점 주인의 표정(expr)과 대사(text). expr는 cookiebong_<expr> 이미지 이름과 연결된다. */
class OwnerLine(val expr: String, val text: String)

object OwnerLines {
    val greet = listOf(
        OwnerLine("wave", "어서 와! 쿠키 실험실 상점이야!"),
        OwnerLine("happy", "오늘은 어떤 멋진 물건을 찾아볼까?"),
        OwnerLine("proud", "실험 열심히 했구나! 쿠키 냄새가 솔솔 나!"),
        OwnerLine("happy", "또 왔구나! 보고 싶었어!"),
        OwnerLine("default", "천천히 구경해도 돼. 서두르지 않아도 괜찮아!"),
    )
    val bought = listOf(
        OwnerLine("cheer", "좋은 선택이야! 방이 더 멋져지겠다!"),
        OwnerLine("thanks", "고마워! 소중히 쓰면 좋겠어!"),
        OwnerLine("celebrate", "와, 새 물건이 생겼네! 방에 꾸며 봐!"),
        OwnerLine("happy", "이 물건은 이름이 정말 멋지지?"),
        OwnerLine("thinking", "사고 나서 방에 올려 보는 거 잊지 마!"),
    )
    val short = listOf(
        OwnerLine("sad", "아이고, 쿠키가 조금 모자라네..."),
        OwnerLine("cheer", "다음에 쿠키를 모아서 또 와! 기다릴게!"),
        OwnerLine("thinking", "쿠키는 실험하고 문제를 풀면 모여!"),
        OwnerLine("happy", "모자라도 속상해하지 마. 구경은 공짜야!"),
        OwnerLine("sorry", "미안, 아직은 쿠키가 모자라서 줄 수 없어."),
    )
    val rare = listOf(
        OwnerLine("surprised", "이번 주 특별 진열이야! 다음 주엔 다른 게 나와!"),
        OwnerLine("thinking", "오늘 못 사도 괜찮아. 언젠가 또 돌아와!"),
        OwnerLine("thinking", "다음 주엔 어떤 물건이 나올지 궁금하지?"),
        OwnerLine("default", "이 물건은 몇 주 뒤에 다시 만날 수 있어!"),
    )
    val event = listOf(
        OwnerLine("celebrate", "오늘은 특별한 날이라 가게를 꾸몄어!"),
        OwnerLine("surprised", "이달에만 파는 물건이 있어! 구경해 봐!"),
        OwnerLine("thinking", "창밖을 봐! 계절이 바뀌고 있어!"),
        OwnerLine("happy", "오늘 날씨도 실험하기 좋은걸!"),
    )
    val info = listOf(
        OwnerLine("proud", "이건 이미 가지고 있네! 도감에서 볼 수 있어."),
        OwnerLine("happy", "방은 마음에 들게 꾸몄어?"),
        OwnerLine("thinking", "소품은 가구 위에 세 개까지 올릴 수 있어!"),
        OwnerLine("cheer", "마스코트 친구들에게도 멋진 모자를 씌워 줘!"),
    )
    val idle = listOf(OwnerLine("sleepy", "졸려... 쿠키 한 입 먹고 힘내야겠다!"))
    val bye = listOf(OwnerLine("wave", "또 놀러 와! 잘 가!"))
    val owned = listOf(OwnerLine("surprised", "이미 가지고 있어!"))
    val closed = listOf(OwnerLine("sad", "지금은 팔 수 없는 물건이야. 때가 되면 또 와!"))
}

@Composable
fun ShopOwnerHeader(line: OwnerLine, overlayId: String?, onTapOwner: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(Modifier.align(Alignment.Center).size(260.dp)) {
          Box(Modifier.size(260.dp).graphicsLayer(scaleX = 1.4f, scaleY = 1.4f, translationY = 18f)) {
            val (sky, view) = when (LocalTime.now().hour) {
                in 6..16 -> Color(0xFF9ED8F5) to "☀️  ☁️"
                in 17..18 -> Color(0xFFF7B267) to "🌇"
                else -> Color(0xFF1E2A55) to "🌙 ✨"
            }
            Box(
                Modifier.offset(80.dp, 50.dp).size(100.dp, 64.dp).background(sky),
                contentAlignment = Alignment.Center,
            ) { com.gwahakbot.app.ui.EmojiText(view, fontSize = 30.sp) }
            DecorImage("shop_bg_window_cut_v2", Modifier.align(Alignment.Center), 260.dp, "shop")
          }
            if (overlayId != null) {
                DecorImage(overlayId, Modifier.align(Alignment.TopEnd).padding(6.dp), 110.dp, "holiday")
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).width(260.dp).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            DecorImage("cookiebong_" + line.expr, Modifier.clickable { onTapOwner() }, 88.dp, "shop")
            Surface(
                Modifier.weight(1f).padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text("쿠키봉: " + line.text, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
