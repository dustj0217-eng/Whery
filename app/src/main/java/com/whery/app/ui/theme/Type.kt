package com.whery.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.Default, fontWeight = weight, fontSize = size.sp,
    lineHeight = line.sp, letterSpacing = 0.sp)
val Typography = Typography(
    headlineLarge = style(32, 42, FontWeight.Bold), headlineMedium = style(28, 36, FontWeight.Bold),
    headlineSmall = style(24, 32, FontWeight.SemiBold), titleLarge = style(24, 32, FontWeight.SemiBold),
    titleMedium = style(18, 26, FontWeight.SemiBold), titleSmall = style(16, 23, FontWeight.Medium),
    bodyLarge = style(16, 24), bodyMedium = style(15, 22), bodySmall = style(13, 19),
    labelLarge = style(15, 22, FontWeight.SemiBold), labelMedium = style(13, 19, FontWeight.Medium),
    labelSmall = style(12, 17, FontWeight.Medium))
