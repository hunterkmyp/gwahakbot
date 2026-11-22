package com.gwahakbot.app.room

import com.gwahakbot.app.ui.IconText

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import com.gwahakbot.app.ui.Text
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.gwahakbot.app.ui.MascotAvatar
import java.time.LocalDate

// 내 실험실 그림 장면: 초등학생이 공부하고 노는 방 느낌.
// - 벽은 연한 하늘색, 바닥은 따뜻한 나무색, 벽 아래 노란 띠. 천장에는 알록달록 깃발 줄.
// - 창문(왼쪽 위): 창밖 그림(둥근 창틀까지 그려진 그림)을 벽에 바로 건다. 고른 "창밖" 소품이 없으면 기본 우주 창문.
//   창 안쪽이 비어 있는 그림에 대비해 창 안쪽에 하늘색(바닷속은 바다색) 동그라미를 먼저 깐다.
// - 벽에는 오늘의 공부 게시판, 바닥에는 공·화분·곰인형으로 놀이 공간을 만든다(이모지는 임시 장식).
// - 가구: 선반은 뒤쪽 벽에 붙여 바닥에 세우고, 책상(왼쪽 앞)·실험대(오른쪽 앞)는 앞쪽에 엇갈려 놓는다.
//   가구 그림은 투명 여백을 잘라 다리가 그림자 위에 닿게 하고, 가구 위 소품은 가구 윗면에 얹는다.
// - 바닥 깔개는 바닥 위에 납작하게(원근감) 깐다.

private val FLOOR_DECOR = setOf("room_rug", "room_gravel_mat")

// 창밖 소품을 고르지 않았을 때 보여 주는 기본 창밖 풍경
private const val DEFAULT_WINDOW_VIEW = "room_space_window"

private data class SeasonLook(val sky: Color, val icon: String, val label: String)

private fun seasonOf(today: LocalDate): SeasonLook = when (today.monthValue) {
    3, 4, 5 -> SeasonLook(Color(0xFFCFEBFF), "🌸", "봄")
    6, 7, 8 -> SeasonLook(Color(0xFF9FDCFF), "☀️", "여름")
    9, 10, 11 -> SeasonLook(Color(0xFFFFE0B0), "🍁", "가을")
    else -> SeasonLook(Color(0xFFE3EEFF), "❄️", "겨울")
}

// 가구 한 칸 크기와 가구 위 소품 크기.
private val FURNITURE_SIZE = 84.dp
private val TOP_ITEM_SIZE = 40.dp
private val WINDOW_SIZE = 80.dp

// 가구 줄 맞추기: 뒤줄(벽에 붙임)은 바닥 윗선 바로 아래, 앞줄(책상·실험대)은 두 가구 다리 끝을 같은 선에 둔다.
private val BACK_ROW_Y = 112.dp
private val FRONT_ROW_Y = 34.dp
private val BACK_SIDE_PAD = 14.dp
private val FRONT_SIDE_PAD = 14.dp

// 깃발 줄 색 (빨강, 노랑, 파랑, 초록, 보라)
private val FLAG_COLORS = listOf(
    Color(0xFFFF6B6B), Color(0xFFFFD93D), Color(0xFF4D96FF), Color(0xFF6BCB77), Color(0xFFB983FF)
)

@Composable
fun RoomScene(
    selected: Map<Furniture, String?>,
    placed: Map<Furniture, List<String>>,
    backgroundId: String?,
    wallpaperId: String? = null,
    flagDay: Boolean,
    today: LocalDate,
    onFurnitureClick: (Furniture) -> Unit,
    visitor: RoomMascot? = null,
    visitorLine: String? = null,
) {
    val season = seasonOf(today)
    // "창밖 ..." 소품(id가 _window로 끝남)은 벽 중앙이 아니라 창문 자리에 걸린다.
    val windowView = backgroundId?.takeIf { it.endsWith("_window") } ?: DEFAULT_WINDOW_VIEW
    val wallBackground = backgroundId?.takeIf { !it.endsWith("_window") }
    val windowInside = if (windowView == "room_sea_window") Color(0xFF5BB8E8) else season.sky

    Box(
        Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(20.dp))
    ) {
        // 벽과 바닥: 연한 하늘색 벽, 노란 띠, 따뜻한 나무 바닥 (바닥 윗선은 위에서 약 233dp)
        Column(Modifier.fillMaxSize()) {
            WallpaperFill(wallpaperId, Modifier.fillMaxWidth().weight(0.64f))
            Box(Modifier.fillMaxWidth().height(6.dp).background(Color(0xFFFFC94D)))
            Box(Modifier.fillMaxWidth().weight(0.36f).background(Color(0xFFE8B88A)))
        }

        // 천장 깃발 줄 (맨 위)
        Row(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            repeat(9) { i ->
                Box(
                    Modifier.size(12.dp).clip(CircleShape)
                        .background(FLAG_COLORS[i % FLAG_COLORS.size])
                )
            }
        }

        // 바닥 깔개: 바닥 위에 납작하게
        if (wallBackground != null && wallBackground in FLOOR_DECOR) {
            rememberDecorBitmap(wallBackground, trim = true)?.let { rug ->
                Image(
                    bitmap = rug,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                        .size(width = 210.dp, height = 78.dp),
                    contentScale = ContentScale.FillBounds,
                )
            }
        }

        // 창문(왼쪽 위): 창밖 그림을 벽에 바로 건다
        Box(
            Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 20.dp).size(WINDOW_SIZE),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(windowInside))
            DecorImage(id = windowView, size = WINDOW_SIZE)
        }

        // 날짜 게시판(오른쪽 벽 위): 창문과 마주 보게 걸어 벽 양쪽 균형을 맞춘다
        Column(
            Modifier.align(Alignment.TopEnd).padding(end = 18.dp, top = 26.dp)
                .size(width = 84.dp, height = 56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFFFBEF))
                .border(3.dp, Color(0xFFE0A050), RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            com.gwahakbot.app.ui.ClayText("📅 " + com.gwahakbot.app.ui.L.t("오늘"), color = Color(0xFF5A3E1E), fontSize = 12.sp)
            Text("${today.monthValue}월 ${today.dayOfMonth}일", style = MaterialTheme.typography.labelLarge, color = Color(0xFF3A2A1A))
        }

        // 벽에 거는 배경 소품 (창밖·바닥 깔개가 아닌 것)
        if (wallBackground != null && wallBackground !in FLOOR_DECOR) {
            DecorImage(
                id = wallBackground,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                size = 120.dp,
            )
        }

        // 태극기 날: 벽에 액자
        if (flagDay) {
            DecorImage(
                id = "frame_taegeukgi",
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 116.dp, top = 20.dp),
                size = 60.dp,
            )
        }

        // 선반: 뒤쪽 벽에 붙여 바닥에 세운다 (밑면이 바닥 윗선보다 조금 아래)
        FurnitureSlot(
            f = Furniture.SHELF,
            skinId = selected[Furniture.SHELF],
            placedIds = placed[Furniture.SHELF].orEmpty(),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = BACK_SIDE_PAD, bottom = BACK_ROW_Y),
            onClick = { onFurnitureClick(Furniture.SHELF) },
        )

        // 놀이 공간: 바닥 공, 가운데 화분, 곰인형 (임시 이모지 장식)
        GroundShadow(Modifier.align(Alignment.BottomStart).padding(start = 90.dp, bottom = 5.dp), 30.dp, 10.dp)
        DecorImage(
            id = "room_ball",
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 92.dp, bottom = 10.dp),
            size = 28.dp,
            alignment = Alignment.BottomCenter,
            trim = true,
        )

        // 마지막으로 놀러 온 마스코트: 공부 책상 앞에 선다. 한마디는 벽 위 말풍선에.
        // 말풍선은 처음 6초 동안 보이고 사라진다. 마스코트를 누르면 다시 말한다(공부 책상을 오래 가리지 않게).
        var showBubble by remember(visitor?.id, visitorLine) { mutableStateOf(true) }
        LaunchedEffect(showBubble) {
            if (showBubble) {
                delay(6000)
                showBubble = false
            }
        }
        if (visitor != null) {
            GroundShadow(Modifier.align(Alignment.BottomCenter).padding(bottom = 0.dp), 84.dp, 16.dp)
            MascotAvatar(
                mascotId = visitor.id,
                nameKo = visitor.name,
                size = 104.dp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp).zIndex(1f)
                    .clickable { showBubble = true },
            )
        }
        if (visitor != null && visitorLine != null) AnimatedVisibility(
            visible = showBubble,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 112.dp).zIndex(2f),
        ) {
            // 말풍선: 마스코트 머리 바로 위에 띄우고, 꼬리(▼)가 마스코트를 가리킨다. 가구보다 앞에 그린다.
            Column {
                Column(
                    Modifier.widthIn(max = 210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFFFFFF))
                        .border(2.dp, Color(0xFFE0A050), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(visitor.name, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8A6A4A))
                    Text(visitorLine, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF3A2A1A))
                }
                Text(
                    "▼",
                    fontSize = 16.sp,
                    color = Color(0xFFE0A050),
                    modifier = Modifier.padding(start = 106.dp).offset(y = (-6).dp),
                )
            }
        }
        GroundShadow(Modifier.align(Alignment.BottomEnd).padding(end = BACK_SIDE_PAD + 6.dp, bottom = BACK_ROW_Y - 6.dp), 40.dp, 12.dp)
        DecorImage(
            id = "room_plant",
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = BACK_SIDE_PAD + 4.dp, bottom = BACK_ROW_Y),
            size = 44.dp,
            alignment = Alignment.BottomCenter,
            trim = true,
        )
        GroundShadow(Modifier.align(Alignment.BottomEnd).padding(end = 94.dp, bottom = 3.dp), 36.dp, 11.dp)
        DecorImage(
            id = "room_teddy",
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 96.dp, bottom = 8.dp),
            size = 36.dp,
            alignment = Alignment.BottomCenter,
            trim = true,
        )

        // 공부 책상: 벽 한가운데, 벽과 바닥이 만나는 선에 놓는다. 위에 책상용 소품을 올린다.
        FurnitureSlot(
            f = Furniture.STUDY,
            skinId = selected[Furniture.STUDY],
            placedIds = placed[Furniture.STUDY].orEmpty(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = BACK_ROW_Y),
            onClick = { onFurnitureClick(Furniture.STUDY) },
        )

        // 책상: 왼쪽 앞
        FurnitureSlot(
            f = Furniture.DESK,
            skinId = selected[Furniture.DESK],
            placedIds = placed[Furniture.DESK].orEmpty(),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = FRONT_SIDE_PAD, bottom = FRONT_ROW_Y),
            onClick = { onFurnitureClick(Furniture.DESK) },
        )

        // 실험대: 오른쪽 앞 (실험 자리)
        FurnitureSlot(
            f = Furniture.LAB_TABLE,
            skinId = selected[Furniture.LAB_TABLE],
            placedIds = placed[Furniture.LAB_TABLE].orEmpty(),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = FRONT_SIDE_PAD, bottom = FRONT_ROW_Y),
            onClick = { onFurnitureClick(Furniture.LAB_TABLE) },
        )
    }
}

/**
 * 가구 한 자리: 바닥 그림자 → 가구 그림(투명 여백을 잘라 아래에 붙임) → 가구 윗면에 얹은 소품.
 * 자리의 밑변이 가구 다리 끝이다. 소품이 있으면 그만큼 위로 자란다.
 */
@Composable
private fun FurnitureSlot(
    f: Furniture,
    skinId: String?,
    placedIds: List<String>,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val skin = skinId?.let { id -> ROOM_SKINS.firstOrNull { it.id == id } }
    val imageId = skin?.imageId ?: "furn_${furnKey(f)}_base"
    val folder = skin?.imageFolder ?: "items"
    val bmp = rememberDecorBitmap(imageId, folder, trim = true)
    Box(modifier.width(FURNITURE_SIZE).clickable { onClick() }) {
        // 바닥 그림자: 실제 가구 폭의 90%, 가장자리가 부드럽게 사라지는 타원. 다리 끝 선 위에 얹는다.
        val shadowW = if (bmp != null) {
            val r = bmp.width.toFloat() / bmp.height
            (if (r >= 1f) FURNITURE_SIZE else FURNITURE_SIZE * r) * 0.9f
        } else FURNITURE_SIZE * 0.8f
        GroundShadow(Modifier.align(Alignment.BottomCenter).offset(y = 6.dp), shadowW * 1.08f, 22.dp)
        Column(
            Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (placedIds.isNotEmpty()) {
                // 가구 윗면에 8dp 걸쳐 얹는다. 가구 그림보다 앞에 그린다.
                Row(
                    Modifier.zIndex(1f).offset(y = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy((-6).dp),
                ) {
                    placedIds.forEach { id -> DecorImage(id = id, size = TOP_ITEM_SIZE, alignment = Alignment.BottomCenter, trim = true) }
                }
            }
            if (bmp != null) {
                val ratio = bmp.width.toFloat() / bmp.height
                val imageModifier = if (ratio >= 1f) {
                    Modifier.width(FURNITURE_SIZE).aspectRatio(ratio)
                } else {
                    Modifier.height(FURNITURE_SIZE).aspectRatio(ratio)
                }
                Image(bitmap = bmp, contentDescription = null, modifier = imageModifier, contentScale = ContentScale.Fit)
            } else {
                Box(Modifier.size(FURNITURE_SIZE))
            }
        }
    }
}

// 공부 책상은 전용 그림 furn_study_base를 쓴다.
private fun furnKey(f: Furniture): String = when (f) {
    Furniture.DESK -> "desk"
    Furniture.STUDY -> "study"
    Furniture.SHELF -> "shelf"
    Furniture.LAB_TABLE -> "lab"
}


// 바닥 접지 그림자: 물건이 바닥에 닿는 자리에 깐다. 가운데가 진하고 가장자리가 연한 두 겹 타원.
// 자리의 밑변(= 물건 바닥 선)에 걸쳐서, 다리가 그림자 위에 서 있는 것처럼 보이게 한다.
@Composable
private fun GroundShadow(modifier: Modifier, width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp = 14.dp) {
    Box(
        modifier.size(width = width, height = height).drawBehind {
            drawOval(Color(0x22000000))
            drawOval(
                Color(0x3A000000),
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.16f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.68f),
            )
        }
    )
}
