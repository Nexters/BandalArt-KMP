package com.nexters.bandalart.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorFilter
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import zone.ien.hig.Accessibility
import zone.ien.hig.CupertinoDropdownMenuDefaults
import zone.ien.hig.ExperimentalCupertinoApi
import zone.ien.hig.LocalCupertinoReduceTransparency
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme
import zone.ien.hig.isReduceTransparencyEnabled
import zone.ien.hig.theme.CupertinoTheme

/**
 * 다이얼로그·시트 면을 Liquid Glass로 그릴지 여부.
 * iOS(Cupertino)에서만 쓰고, 앱 설정에서 Liquid Glass를 껐거나 접근성 "투명도 줄이기"가 켜져 있으면 hig 컴포넌트처럼 불투명 면으로 둔다.
 */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
internal fun isBandalartGlassEnabled(): Boolean =
    currentTheme == Theme.Cupertino &&
        !(LocalCupertinoReduceTransparency.current ?: Accessibility.isReduceTransparencyEnabled)

/** 네이티브 최대 높이 시트의 불투명 면 색 (iOS 27.2 측정값: 다크 `#1C1C1E`, 라이트 흰색). */
@Composable
internal fun bandalartFullHeightSheetColor(): Color = if (CupertinoTheme.colorScheme.isDark) FullHeightSheetDark else Color.White

/**
 * iOS 드롭다운 메뉴 면의 덧칠 색. [rememberBandalartMenuBackdrop]과 함께 써서 시트·다이얼로그와 같은 유리로 보이게 한다.
 * hig 기본값은 82~86% 불투명해 뒤 화면이 거의 비치지 않는다. 유리를 끄면 hig의 불투명 색을 그대로 쓴다.
 */
@OptIn(ExperimentalCupertinoApi::class)
@Composable
fun bandalartMenuContainerColor(): Color =
    when {
        !isBandalartGlassEnabled() -> CupertinoDropdownMenuDefaults.ContainerColor
        CupertinoTheme.colorScheme.isDark -> DarkTint
        else -> LightTint
    }

/**
 * iOS 드롭다운 메뉴 뒤에 비칠 화면 기록. 메뉴 면은 hig가 그려 효과를 바꿀 수 없으므로,
 * [bandalartGlassSurface]의 불투명 바탕과 채도 보정을 [backdrop]에 미리 입혀 넘긴다.
 * 메뉴는 시트와 달리 뒤 화면을 어둡게 하지 않으므로 dim은 걸지 않는다.
 */
@Composable
fun rememberBandalartMenuBackdrop(backdrop: Backdrop): Backdrop {
    val baseColor = bandalartFullHeightSheetColor()
    return rememberBackdrop(backdrop) { drawBackdrop ->
        // blur는 면 바깥까지 읽으므로 그만큼 넓게 깔지 않으면 가장자리가 비어 뒤 화면이 그대로 보인다.
        val bounds = size.toRect().inflate(GLASS_BLUR_RADIUS.toPx() * 2)
        drawIntoCanvas { it.saveLayer(bounds, Paint().apply { colorFilter = MenuBackdropFilter }) }
        drawRect(baseColor, topLeft = bounds.topLeft, size = bounds.size)
        drawBackdrop()
        drawIntoCanvas { it.restore() }
    }
}

/**
 * 네이티브 iOS alert·중간 높이 시트 재질에 맞춘 유리 면.
 * 측정값과 근거는 `docs/architecture/design-system/HIG_ADAPTIVE_LIQUID_GLASS_STRATEGY.md`의 "다이얼로그·시트 유리 재질 네이티브 맞춤"을 따른다.
 * 네이티브는 어두워진 배경에 회색 tint를 섞은 뒤 채도를 올린다. 기록된 화면은 어두워지기 전 값이라 backdrop에 dim 배율과 채도를 함께 건다.
 */
@Composable
internal fun Modifier.bandalartGlassSurface(
    backdrop: Backdrop,
    shape: Shape,
): Modifier {
    val isDark = CupertinoTheme.colorScheme.isDark
    val tint = if (isDark) DarkTint else LightTint
    val backdropFilter = if (isDark) DarkBackdropFilter else LightBackdropFilter
    // 기록된 화면에서 UIKit 뷰(광고 배너) 자리는 투명하게 비어 있어, 그대로 두면 유리 면 너머로 그 뷰가 비친다.
    // 유리 아래에 불투명 바탕을 깔아 빈 자리만 시트 색으로 채운다.
    return background(bandalartFullHeightSheetColor(), shape).drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorFilter(backdropFilter)
            blur(GLASS_BLUR_RADIUS.toPx())
            lens(GLASS_REFRACTION_HEIGHT.toPx(), GLASS_REFRACTION_AMOUNT.toPx())
        },
        highlight = { Highlight.Default.copy(alpha = GLASS_HIGHLIGHT_ALPHA) },
        onDrawSurface = { drawRect(tint) },
    )
}

/** 배경을 [dim] 배율로 어둡게 하고 Rec.709 휘도 기준으로 채도를 [saturation]배 올리는 색 행렬. */
private fun dimAndSaturateFilter(
    dim: Float,
    saturation: Float = GLASS_SATURATION,
): ColorFilter {
    val s = saturation
    val r = 0.2126f * (1f - s)
    val g = 0.7152f * (1f - s)
    val b = 0.0722f * (1f - s)
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                dim * (r + s), dim * g, dim * b, 0f, 0f,
                dim * r, dim * (g + s), dim * b, 0f, 0f,
                dim * r, dim * g, dim * (b + s), 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}

private const val GLASS_SATURATION = 1.9f

/** hig 메뉴가 자체로 1.2배 올리는 채도를 빼고 넘겨 최종 채도를 시트와 맞춘다. */
private const val MENU_BACKDROP_SATURATION = GLASS_SATURATION / 1.2f
private const val GLASS_HIGHLIGHT_ALPHA = 0.35f
private val GLASS_BLUR_RADIUS = 30.dp
private val GLASS_REFRACTION_HEIGHT = 6.dp
private val GLASS_REFRACTION_AMOUNT = 8.dp

private val FullHeightSheetDark = Color(0xFF1C1C1E)
private val DarkTint = Color(0xFF5B5B5B).copy(alpha = 0.35f)
private val LightTint = Color.White.copy(alpha = 0.53f)
private val DarkBackdropFilter = dimAndSaturateFilter(dim = 0.52f)
private val LightBackdropFilter = dimAndSaturateFilter(dim = 0.80f)
private val MenuBackdropFilter = dimAndSaturateFilter(dim = 1f, saturation = MENU_BACKDROP_SATURATION)
