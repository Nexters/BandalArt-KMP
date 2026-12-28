package com.nexters.bandalart.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DefaultTypography = Typography()
private const val BANDALART_LETTER_SPACING_RATIO = -0.02f
private const val BANDALART_LINE_HEIGHT_RATIO = 1.4f

@Composable
internal fun bandalartTypography(): Typography {
    val fontFamily = pretendardFontFamily()

    return Typography(
        displayLarge = DefaultTypography.displayLarge.toBandalartStyle(fontFamily, overrideLineHeight = false),
        displayMedium = DefaultTypography.displayMedium.toBandalartStyle(fontFamily, overrideLineHeight = false),
        displaySmall = DefaultTypography.displaySmall.toBandalartStyle(fontFamily, overrideLineHeight = false),
        headlineLarge = DefaultTypography.headlineLarge.toBandalartStyle(fontFamily, overrideLineHeight = false),
        headlineMedium = DefaultTypography.headlineMedium.toBandalartStyle(fontFamily, overrideLineHeight = false),
        headlineSmall = DefaultTypography.headlineSmall.toBandalartStyle(fontFamily),
        titleLarge = DefaultTypography.titleLarge.toBandalartStyle(fontFamily),
        titleMedium = DefaultTypography.titleMedium.toBandalartStyle(fontFamily),
        titleSmall = DefaultTypography.titleSmall.toBandalartStyle(fontFamily),
        bodyLarge = DefaultTypography.bodyLarge.toBandalartStyle(fontFamily),
        bodyMedium = DefaultTypography.bodyMedium.toBandalartStyle(fontFamily),
        bodySmall = DefaultTypography.bodySmall.toBandalartStyle(fontFamily),
        labelLarge = DefaultTypography.labelLarge.toBandalartStyle(fontFamily),
        labelMedium = DefaultTypography.labelMedium.toBandalartStyle(fontFamily),
        labelSmall = DefaultTypography.labelSmall.toBandalartStyle(fontFamily),
    )
}

@Composable
fun bandalartOverlayTextStyle(): TextStyle =
    MaterialTheme.typography.bodyMedium.copy(
        fontSize = 13.sp,
        lineHeight = 18.2.sp,
        fontWeight = FontWeight.W600,
        letterSpacing = (-0.26).sp,
    )

private fun TextStyle.toBandalartStyle(
    fontFamily: FontFamily,
    overrideLineHeight: Boolean = true,
): TextStyle =
    copy(
        fontFamily = fontFamily,
        letterSpacing = (fontSize.value * BANDALART_LETTER_SPACING_RATIO).sp,
        lineHeight =
            if (overrideLineHeight) {
                (fontSize.value * BANDALART_LINE_HEIGHT_RATIO).sp
            } else {
                lineHeight
            },
    )
