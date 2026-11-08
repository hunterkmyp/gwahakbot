package com.gwahakbot.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 과학봇 색표. 값은 docs/07_디자인규칙.md 와 같아야 합니다. 색을 바꿀 때는 두 곳을 함께 고칩니다.
// 화면에서 색을 직접 쓰지 말고 MaterialTheme.colorScheme 또는 아래 공용 색을 씁니다.

val GwahakPrimary = Color(0xFF0B6CF2)
val GwahakPrimaryLight = Color(0xFFE6F0FE)
val GwahakPrimaryDark = Color(0xFF0A4FB3)
val GwahakAccentPoint = Color(0xFFFFB020)   // 쿠키·보상 전용
val GwahakSuccess = Color(0xFF22A06B)       // 정답·완료
val GwahakError = Color(0xFFE5484D)         // 오답·경고 전용
val GwahakTextPrimary = Color(0xFF1F2937)
val GwahakTextSecondary = Color(0xFF6B7280)
val GwahakBackground = Color(0xFFF4F7FC)   // 바탕: 아주 연한 하늘색(카드가 떠 보이게)
val GwahakSurface = Color(0xFFF5F7FA)
val GwahakBorder = Color(0xFFE3E7ED)

val GwahakDarkBackground = Color(0xFF0F1620)
val GwahakDarkSurface = Color(0xFF1A2330)
val GwahakDarkTextPrimary = Color(0xFFF3F4F6)
val GwahakDarkTextSecondary = Color(0xFF9CA3AF)
val GwahakDarkBorder = Color(0xFF2E3B4E)    // 다크: 카드 테두리(카드 색과 구분되도록 한 단계 밝게)
val GwahakDarkPrimary = Color(0xFF5B9DFF)   // 다크: 어두운 바탕에서 글씨·버튼이 또렷하도록 밝은 파랑

private val LightScheme = lightColorScheme(
    primary = GwahakPrimary,
    onPrimary = Color.White,
    primaryContainer = GwahakPrimaryLight,
    onPrimaryContainer = GwahakPrimaryDark,
    secondary = GwahakTextSecondary,
    onSecondary = Color.White,
    tertiary = GwahakAccentPoint,
    onTertiary = GwahakTextPrimary,
    error = GwahakError,
    onError = Color.White,
    background = GwahakBackground,
    onBackground = GwahakTextPrimary,
    surface = Color.White,
    onSurface = GwahakTextPrimary,
    surfaceVariant = GwahakSurface,
    onSurfaceVariant = GwahakTextSecondary,
    outline = GwahakBorder,
    outlineVariant = Color(0xFFDCE3EC),
    // 카드 바탕: 기본 보라빛 대신 민트·크림 계열로 밝고 깨끗하게
    secondaryContainer = Color(0xFFE4F6EF),
    onSecondaryContainer = Color(0xFF17483A),
    tertiaryContainer = Color(0xFFFFF1D6),
    onTertiaryContainer = Color(0xFF6B4300),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFE),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF1F5FA),
    surfaceContainerHighest = Color(0xFFE9EEF5)
)

private val DarkScheme = darkColorScheme(
    primary = GwahakDarkPrimary,
    onPrimary = GwahakDarkBackground,
    primaryContainer = GwahakPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = GwahakDarkTextSecondary,
    onSecondary = GwahakDarkBackground,
    tertiary = GwahakAccentPoint,
    onTertiary = GwahakDarkBackground,
    error = GwahakError,
    onError = Color.White,
    background = GwahakDarkBackground,
    onBackground = GwahakDarkTextPrimary,
    surface = Color(0xFF151E2A),
    onSurface = GwahakDarkTextPrimary,
    surfaceVariant = GwahakDarkSurface,
    onSurfaceVariant = GwahakDarkTextSecondary,
    outline = GwahakDarkBorder,
    outlineVariant = Color(0xFF263244),
    // 다크 카드: 칙칙한 회보라 대신 깊은 청록·남색 계열
    secondaryContainer = Color(0xFF173341),
    onSecondaryContainer = Color(0xFFD5F1EA),
    tertiaryContainer = Color(0xFF272C5C),
    onTertiaryContainer = Color(0xFFE6E4FF),
    surfaceContainerLowest = Color(0xFF0B111A),
    surfaceContainerLow = Color(0xFF131B26),
    surfaceContainer = Color(0xFF17202C),
    surfaceContainerHigh = Color(0xFF1C2735),
    surfaceContainerHighest = Color(0xFF223042)
)

// 글꼴: 프리텐다드 (SIL 오픈 폰트 라이선스, 라이선스 전문은 docs/08_프리텐다드_라이선스.txt)
val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_medium, FontWeight.Medium),
    Font(R.font.pretendard_bold, FontWeight.Bold)
)

// 글자 크기 체계는 docs/07_디자인규칙.md 3절과 같습니다.
// title 24 bold, heading 20 bold, body 16 regular, label 14 medium, caption 12 regular
private val base = Typography()

private val GwahakTypography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = Pretendard),
    displayMedium = base.displayMedium.copy(fontFamily = Pretendard),
    displaySmall = base.displaySmall.copy(fontFamily = Pretendard),
    headlineLarge = base.headlineLarge.copy(fontFamily = Pretendard),
    headlineMedium = base.headlineMedium.copy(fontFamily = Pretendard),
    headlineSmall = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleMedium = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleSmall = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = Pretendard),
    bodySmall = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp),   // 버튼 글씨: 아이들이 읽기 쉽게 크고 굵게
    labelMedium = TextStyle(fontFamily = Pretendard, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = base.labelSmall.copy(fontFamily = Pretendard)
)

// 시스템이 다크 모드면 다크 색표, 아니면 라이트 색표를 씁니다. 글꼴은 프리텐다드입니다.
@Composable
fun GwahakTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // 라이트 모드에서는 상태 표시줄 글자를 어둡게, 다크 모드에서는 밝게 해서 시간·배터리가 보이게 한다.
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = GwahakTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}
