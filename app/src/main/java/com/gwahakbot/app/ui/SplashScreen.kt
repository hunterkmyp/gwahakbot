package com.gwahakbot.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Character
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// 앱을 켜면 처음 나오는 화면: 마스코트 10명이 한 명씩 통통 튀며 나타나 함께 서 있다.
// - 마스코트를 누르면 표정이 바뀌고 한 줄 인사(대사 'touch')가 나온다.
// - 빈 곳을 누르거나 '시작하기'를 누르면 바로 넘어간다. 안 눌러도 저절로 넘어간다.
// - 평소에는 짧게(약 2.4초), 앱을 처음 설치하고 켰을 때만 길게(약 6.5초) 보여 준다.
// - 마스코트를 누르는 동안에는 마지막으로 누른 뒤 3.5초가 지나야 넘어간다.
private val SPLASH_ORDER = listOf("photy", "elec", "celly", "vault", "boyle", "luna", "clou", "pi", "force", "echo")

private const val SHORT_MILLIS = 2400L
private const val LONG_MILLIS = 6500L
private const val AFTER_TOUCH_MILLIS = 3500L

/** 마스코트를 누를 때마다 표정을 한 단계씩 바꾼다. */
internal fun nextSplashExpression(current: String): String = when (current) {
    "default" -> "happy"
    "happy" -> "surprised"
    "surprised" -> "cheer"
    else -> "default"
}

@Composable
fun SplashScreen(
    characters: List<Character>,
    dialogue: Map<String, Map<String, List<String>>>,
    firstRun: Boolean,
    onDone: () -> Unit
) {
    BackHandler(onBack = onDone)
    val list = remember(characters) {
        val ordered = SPLASH_ORDER.mapNotNull { id -> characters.firstOrNull { it.id == id } }
        ordered.ifEmpty { characters }
    }
    val expressions = remember { mutableStateMapOf<String, String>() }
    var bubble by remember { mutableStateOf<Pair<String, String>?>(null) }
    var touches by remember { mutableStateOf(0) }

    // 안 누르면 저절로 넘어간다. 마스코트를 누를 때마다 기다리는 시간을 다시 센다.
    LaunchedEffect(touches) {
        delay(if (touches == 0) (if (firstRun) LONG_MILLIS else SHORT_MILLIS) else AFTER_TOUCH_MILLIS)
        onDone()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDone() }
    ) {
        // 화면 폭과 높이에 맞춰 마스코트 크기를 정한다(접이식 폰, 가로 화면에서도 잘리지 않게).
        val itemSize: Dp = minOf(maxWidth / 5.6f, 132.dp, (maxHeight - 300.dp) / 2.7f).coerceAtLeast(44.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "실험콩",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (firstRun) androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.home_welcome_first) else androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.home_welcome_again),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            list.chunked(5).forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    row.forEachIndexed { i, c ->
                        SplashMascot(
                            character = c,
                            order = rowIndex * 5 + i,
                            size = itemSize,
                            expression = expressions[c.id] ?: "default",
                            onClick = {
                                expressions[c.id] = nextSplashExpression(expressions[c.id] ?: "default")
                                val lines = dialogue[c.id]?.get("touch").orEmpty()
                                bubble = c.displayName to (lines.randomOrNull() ?: "안녕!")
                                touches += 1
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            // 말풍선 자리는 늘 같은 높이로 잡아 두어, 글이 나타나도 화면이 출렁이지 않게 한다.
            SplashBubbleSlot {
                val b = bubble
                if (b != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            "${b.first}: ${b.second}",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (firstRun) {
                Button(onClick = onDone) { Text("시작하기") }
            } else {
                Text(
                    "빈 곳을 누르면 바로 시작해요",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.alpha(0.6f)
                )
            }
        }
    }
}

@Composable
private fun SplashBubbleSlot(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxWidth().height(72.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun SplashMascot(
    character: Character,
    order: Int,
    size: Dp,
    expression: String,
    onClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val appear = remember { Animatable(0f) }
    val jump = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(order * 140L)
        appear.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    // 나타난 뒤에는 제자리에서 살짝살짝 오르내린다(마스코트마다 박자를 조금씩 다르게).
    val idle = rememberInfiniteTransition(label = "splashIdle")
    val bob by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900 + order * 70, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashBob"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = appear.value
                scaleY = appear.value
                translationY = -(bob * 5.dp.toPx() + jump.value * 16.dp.toPx()) * appear.value
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                scope.launch {
                    jump.animateTo(1f, tween(110))
                    jump.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                onClick()
            }
    ) {
        MascotAvatar(
            mascotId = character.id,
            nameKo = character.displayName,
            size = size,
            expression = expression
        )
        Text(
            character.displayName,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
