package com.nexters.bandalart.core.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import dev.chrisbanes.haze.hazeSource
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme

/**
 * iOS 홈에서 시트 컨테이너를 [BandalartSheetContent]가 직접 그릴지 여부.
 * 리퀴드 글래스 토글 상태와 무관하게 컨테이너 구조를 고정해 토글 시 시트 전체가 재생성·깜빡이지 않게 한다.
 */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun usesCustomIosSheetContainer(): Boolean = currentTheme == Theme.Cupertino && LocalHomeHazeState.current != null

@Composable
private fun isSheetGlassActive(): Boolean = isBandalartGlassEnabled() && LocalHomeHazeState.current != null

/** 시트 내용 최상위 배경색. iOS 커스텀 시트면 면이 가려지지 않게 투명하게 둔다. */
@Composable
fun bandalartSheetBackgroundColor(): Color = if (usesCustomIosSheetContainer()) Color.Transparent else MaterialTheme.colorScheme.surface

/**
 * `ModalBottomSheet`의 `containerColor`.
 * iOS 커스텀 시트면 면을 [BandalartSheetContent]가 그리고, 떠 있는 시트의 바깥 여백이 비치도록 투명하게 둔다.
 */
@Composable
fun bandalartSheetContainerColor(): Color = if (usesCustomIosSheetContainer()) Color.Transparent else MaterialTheme.colorScheme.surface

/** 시트 안 강조 면(선택된 행 등)의 색. Liquid Glass 시트면 뒤가 비치도록 반투명하게 둔다. */
@Composable
fun bandalartSheetTintColor(color: Color): Color = if (isSheetGlassActive()) color.copy(alpha = GLASS_TINT_ALPHA) else color

/** `ModalBottomSheet`의 `contentWindowInsets`. iOS 커스텀 시트면 inset을 [BandalartSheetContent] 안에서 주므로 비운다. */
@Composable
fun bandalartSheetWindowInsets(insets: WindowInsets): WindowInsets = if (usesCustomIosSheetContainer()) WindowInsets(0) else insets

/**
 * 바텀 시트 내용.
 * iOS(Cupertino)에서 [LocalHomeHazeState]가 있으면 네이티브 시트처럼 그리고 [insets]를 안쪽 패딩으로 준다.
 * - 중간 높이 + 유리 켜짐: 화면 가장자리에서 떨어진 떠 있는 Liquid Glass 면.
 * - 최대 높이(>= 85%) 또는 유리 꺼짐: 가장자리에 붙은 불투명 면.
 * 유리 켜기/끄기 전환 시 여백·유리 알파가 점진적으로 보간되며 컴포지션 트리를 유지한다.
 * 그 외(Android 등)는 [content]를 그대로 그린다.
 */
@Composable
fun BandalartSheetContent(
    insets: WindowInsets,
    content: @Composable () -> Unit,
) {
    val hazeState = LocalHomeHazeState.current
    if (!usesCustomIosSheetContainer() || hazeState == null) {
        content()
        return
    }
    val glassEnabled = isBandalartGlassEnabled()
    val windowHeight = LocalWindowInfo.current.containerSize.height
    var sheetHeight by remember { mutableIntStateOf(0) }
    val isFullHeight = windowHeight > 0 && sheetHeight >= windowHeight * FULL_HEIGHT_FRACTION
    val useFloatingGlass = glassEnabled && !isFullHeight
    val reduceMotion = isReduceMotionEnabled()
    val glassProgress = rememberGlassTransitionProgress(enabled = useFloatingGlass)
    val progress = glassProgress.value
    val floatingMargin by animateDpAsState(
        targetValue = if (useFloatingGlass) FLOATING_MARGIN else 0.dp,
        animationSpec =
            if (reduceMotion) {
                tween(durationMillis = 0)
            } else {
                tween(durationMillis = GLASS_TRANSITION_MILLIS, easing = FastOutSlowInEasing)
            },
        label = "sheet_floating_margin",
    )
    val opaqueColor = bandalartFullHeightSheetColor()
    val surfaceModifier =
        if (progress > 0f) {
            Modifier
                .then(
                    if (progress < 1f) {
                        Modifier.background(opaqueColor.copy(alpha = 1f - progress), FloatingSheetShape)
                    } else {
                        Modifier
                    },
                ).bandalartHazeGlassSurface(
                    hazeState = hazeState,
                    shape = FloatingSheetShape,
                    selection = HomeOnlyHazeSelection,
                    alphaState = glassProgress,
                )
        } else {
            Modifier.background(opaqueColor, FullHeightSheetShape)
        }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .onSizeChanged { sheetHeight = it.height }
                .padding(start = floatingMargin, end = floatingMargin, bottom = floatingMargin)
                .hazeSource(hazeState, zIndex = SHEET_HAZE_SOURCE_Z_INDEX, key = SHEET_HAZE_KEY)
                .then(surfaceModifier),
    ) {
        Box(modifier = Modifier.windowInsetsPadding(insets)) {
            content()
        }
    }
}

/** 이 비율 이상 화면 높이를 차지하면 네이티브 최대 높이 시트처럼 불투명 면으로 그린다. */
private const val FULL_HEIGHT_FRACTION = 0.85f
private const val GLASS_TINT_ALPHA = 0.6f
private const val SHEET_HAZE_KEY = "sheet"

/** 네이티브 중간 높이 시트의 좌우·아래 여백 (iOS 27.2 측정값 8pt). */
private val FLOATING_MARGIN = 8.dp

/** 네이티브 중간 높이 시트 모양. 위 36pt, 아래는 기기 모서리를 따라 50pt (iOS 27.2 측정값). */
private val FloatingSheetShape =
    ContinuousRoundedCornerShape(
        topStart = 36.dp,
        topEnd = 36.dp,
        bottomEnd = 50.dp,
        bottomStart = 50.dp,
    )

/** 네이티브 최대 높이 시트 모양. 위 36pt, 아래는 화면 끝에 붙는다. */
private val FullHeightSheetShape =
    ContinuousRoundedCornerShape(
        topStart = 36.dp,
        topEnd = 36.dp,
        bottomEnd = 0.dp,
        bottomStart = 0.dp,
    )
