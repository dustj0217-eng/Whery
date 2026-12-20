package com.whery.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WheryScheme = lightColorScheme(
    primary = WheryBlue, onPrimary = Color.White,
    primaryContainer = WheryBlueSoft, onPrimaryContainer = WheryInk,
    secondary = WherySecondary, onSecondary = Color.White,
    secondaryContainer = WherySoft, onSecondaryContainer = WheryInk,
    tertiary = WheryGreen, onTertiary = Color.White,
    tertiaryContainer = WheryGreenSoft, onTertiaryContainer = WheryInk,
    background = WheryBackground, onBackground = WheryInk,
    surface = WheryBackground, onSurface = WheryInk,
    surfaceVariant = WherySoft, onSurfaceVariant = WheryMuted,
    outline = WheryMuted, outlineVariant = WheryBorder,
    error = WheryError, onError = Color.White
)

// 기존 화면이 흰 배경을 직접 사용하므로 이번 버전은 일관된 라이트 테마를 적용.
@Suppress("UNUSED_PARAMETER")
@Composable
fun WheryTheme(darkTheme: Boolean = false, dynamicColor: Boolean = false,
               content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WheryScheme, typography = Typography,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp),
            extraLarge = RoundedCornerShape(28.dp)), content = content)
}
