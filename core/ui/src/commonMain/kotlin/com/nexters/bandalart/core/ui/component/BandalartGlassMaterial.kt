package com.nexters.bandalart.core.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.LocalBandalartLiquidGlassEnabled
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import zone.ien.hig.Accessibility
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme
import zone.ien.hig.isReduceTransparencyEnabled
import zone.ien.hig.theme.CupertinoTheme

/** 홈 콘텐츠와 시트를 함께 기록하는 Haze 2 상태. iOS 홈 화면이 제공한다. */
val LocalHomeHazeState = staticCompositionLocalOf<HazeState?> { null }

/** 홈 콘텐츠 `hazeSource` zIndex. */
const val HOME_HAZE_SOURCE_Z_INDEX = 0f

/** 바텀 시트 `hazeSource` zIndex. 홈 콘텐츠 위에 겹쳐 시트 위 다이얼로그가 함께 샘플링한다. */
const val SHEET_HAZE_SOURCE_Z_INDEX = 1f

/** 리퀴드 글래스 켜기/끄기 전환 애니메이션 시간(ms). */
internal const val GLASS_TRANSITION_MILLIS = 360

/**
 * 시트 면이 자기 자신(`zIndex = 1f`)을 제외한 홈 콘텐츠(`zIndex < 1f`)만 샘플링하도록 고정한 선택자.
 * Haze 2의 `where`는 람다 인스턴스 동일성으로 비교하므로 최상위 상수로 호이스트한다.
 */
val HomeOnlyHazeSelection: HazeSourceSelection =
    HazeSourceSelection.Behind.where { source -> source.zIndex < SHEET_HAZE_SOURCE_Z_INDEX }

/**
 * 다이얼로그·시트 면과 유리 컨트롤을 Liquid Glass로 그릴지 여부.
 * iOS(Cupertino)에서만 쓰고, 앱 설정에서 Liquid Glass를 껐거나 접근성 "투명도 줄이기"가 켜져 있으면 불투명 면으로 둔다.
 */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun isBandalartGlassEnabled(): Boolean =
    currentTheme == Theme.Cupertino &&
        LocalBandalartLiquidGlassEnabled.current &&
        !Accessibility.isReduceTransparencyEnabled

/**
 * Liquid Glass 켜기/끄기 전환 진행도 (`0f` = 불투명, `1f` = 유리).
 * 시스템 "동작 줄이기"가 켜져 있으면 즉시 전환한다.
 */
@Composable
internal fun rememberGlassTransitionProgress(enabled: Boolean): State<Float> {
    val reduceMotion = isReduceMotionEnabled()
    return if (reduceMotion) {
        rememberUpdatedState(if (enabled) 1f else 0f)
    } else {
        animateFloatAsState(
            targetValue = if (enabled) 1f else 0f,
            animationSpec = tween(durationMillis = GLASS_TRANSITION_MILLIS, easing = FastOutSlowInEasing),
            label = "glass_transition_progress",
        )
    }
}

/** 네이티브 최대 높이 시트 및 불투명 폴백 면 색 (iOS 27.2 측정값: 다크 `#1C1C1E`, 라이트 흰색). */
@Composable
fun bandalartFullHeightSheetColor(): Color = if (CupertinoTheme.colorScheme.isDark) FullHeightSheetDark else Color.White

/**
 * Haze 2 기반 시트·다이얼로그·메뉴 유리 재질.
 * `GlassStyle.regular`는 호스트 시스템 테마를 읽으므로, 앱 내 `ThemeMode` 설정과 어긋나지 않도록
 * `isDark`에 따른 바탕·틴트·테두리·하이라이트를 명시적으로 지정한다.
 */
@Composable
fun rememberBandalartSurfaceGlassStyle(
    shape: ContinuousRoundedCornerShape,
    isDark: Boolean = CupertinoTheme.colorScheme.isDark,
    alphaState: State<Float>? = null,
): GlassStyle {
    val baseColor = if (isDark) FullHeightSheetDark else Color.White
    val tintColor = if (isDark) HazeDarkSurfaceTint else HazeLightSurfaceTint
    return remember(shape, isDark, alphaState) {
        GlassStyle.regular.then {
            shape(shape)
            // UIKit 광고 배너처럼 기록되지 않은 투명 영역이 유리 너머로 비치지 않게 불투명 바탕을 합성한다.
            backgroundColor(baseColor)
            tint(tintColor)
            if (alphaState != null) {
                alpha(alphaState.value)
            }
            if (isDark) {
                rimHighlight(intensity = 0.28f, width = 1.dp, sides = 0f)
                edgeOutline(color = Color.Black.copy(alpha = 0.60f), width = 0.7.dp, topAndBottomStrength = 0.1f)
                specularIntensity(0.42f)
                ambientResponse(0.18f)
            } else {
                rimHighlight(intensity = 0.70f, width = 1.dp, sides = 0f)
                edgeOutline(color = Color.Black.copy(alpha = 0.50f), width = 0.7.dp, topAndBottomStrength = 0.35f)
                specularIntensity(0.55f)
                ambientResponse(0.20f)
            }
        }
    }
}

/**
 * Haze 2 기반 버튼·아이콘 버튼 유리 재질.
 * `pressedScale > 1f`이면 눌림 시 유리가 살짝 커지며 포인터 위치 광원이 반응한다.
 */
@Composable
fun rememberBandalartControlGlassStyle(
    shape: RoundedCornerShape,
    isDark: Boolean = CupertinoTheme.colorScheme.isDark,
    containerColor: Color? = null,
    pressedScale: Float = 1.04f,
    alphaState: State<Float>? = null,
): GlassStyle {
    val tintColor =
        containerColor?.copy(alpha = if (isDark) PROMINENT_DARK_TINT_ALPHA else PROMINENT_LIGHT_TINT_ALPHA)
            ?: if (isDark) HazeDarkControlTint else HazeLightControlTint
    return remember(shape, isDark, containerColor, pressedScale, alphaState) {
        GlassStyle.regular.then {
            shape(shape)
            tint(tintColor)
            if (alphaState != null) {
                alpha(alphaState.value)
            }
            if (isDark) {
                rimHighlight(intensity = 0.30f, width = 1.dp, sides = 0f)
                edgeOutline(color = Color.Black.copy(alpha = 0.55f), width = 0.7.dp, topAndBottomStrength = 0.12f)
                specularIntensity(0.45f)
            } else {
                rimHighlight(intensity = 0.75f, width = 1.dp, sides = 0f)
                edgeOutline(color = Color.Black.copy(alpha = 0.45f), width = 0.7.dp, topAndBottomStrength = 0.35f)
                specularIntensity(0.55f)
            }
            if (pressedScale != 1f) {
                pressed {
                    scale(pressedScale)
                }
            }
        }
    }
}

/** Haze 2 기반 시트·다이얼로그·메뉴 유리 면 Modifier. */
@Composable
fun Modifier.bandalartHazeGlassSurface(
    hazeState: HazeState,
    shape: ContinuousRoundedCornerShape,
    selection: HazeSourceSelection = HazeSourceSelection.Behind,
    alphaState: State<Float>? = null,
): Modifier {
    val style = rememberBandalartSurfaceGlassStyle(shape = shape, alphaState = alphaState)
    return hazeGlass(
        input = HazeInput.Sources(state = hazeState, selection = selection),
        style = style,
    )
}

private const val PROMINENT_DARK_TINT_ALPHA = 0.78f
private const val PROMINENT_LIGHT_TINT_ALPHA = 0.82f

private val FullHeightSheetDark = Color(0xFF1C1C1E)
private val HazeDarkSurfaceTint = Color(0xFF2C2C2E).copy(alpha = 0.42f)
private val HazeLightSurfaceTint = Color.White.copy(alpha = 0.46f)
private val HazeDarkControlTint = Color(0xFF2C2C2E).copy(alpha = 0.50f)
private val HazeLightControlTint = Color.White.copy(alpha = 0.40f)
