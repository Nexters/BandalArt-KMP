package com.nexters.bandalart.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.hazeGlass
import zone.ien.hig.theme.CupertinoTheme

/**
 * iOS용 Haze 2 Liquid Glass 버튼.
 * [isBandalartGlassEnabled] 전환 시 불투명 바탕과 유리 질감 사이를 점진적으로 보간한다.
 * [hazeState]가 없을 때도 유리 효과는 배경에만 적용한다. 글자·아이콘은 굴절과 틴트 밖에 둔다.
 */
@Composable
fun BandalartGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hazeState: HazeState? = null,
    selection: HazeSourceSelection = HazeSourceSelection.Behind,
    shape: RoundedCornerShape = CircleShape,
    containerColor: Color? = null,
    contentColor: Color =
        if (containerColor != null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = CupertinoTheme.colorScheme.isDark
    val glassProgress = rememberGlassTransitionProgress(enabled = isBandalartGlassEnabled())
    val progress = glassProgress.value
    val effectiveContainerColor = if (enabled) containerColor else null
    val effectiveContentColor = glassControlContentColor(enabled, isDark, contentColor)
    val style =
        rememberBandalartControlGlassStyle(
            shape = shape,
            isDark = isDark,
            containerColor = effectiveContainerColor,
            pressedScale = if (enabled) BUTTON_PRESSED_SCALE else 1f,
            alphaState = glassProgress,
        )
    val fallbackColor = effectiveContainerColor ?: if (isDark) OpaqueControlDark else OpaqueControlLight
    val surfaceModifier =
        if (progress > 0f) {
            val input =
                if (hazeState != null) {
                    HazeInput.Sources(state = hazeState, selection = selection)
                } else {
                    HazeInput.Content
                }
            Modifier
                .then(
                    if (progress < 1f) {
                        Modifier.background(fallbackColor.copy(alpha = 1f - progress), shape)
                    } else {
                        Modifier
                    },
                ).hazeGlass(
                    input = input,
                    style = style,
                    interactionSource = interactionSource,
                )
        } else {
            Modifier.background(fallbackColor, shape)
        }

    Box(
        modifier =
            modifier
                .defaultMinSize(minHeight = GLASS_CONTROL_MIN_SIZE)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        // Content input must never include the foreground label. A themed, stable
        // base also keeps the tint legible when no backdrop capture is available.
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .then(surfaceModifier)
                    .then(if (hazeState == null) Modifier.background(fallbackColor, shape) else Modifier),
        )
        // Haze can brighten even a dark self-content surface: the physical
        // device rendered a neutral button around RGB(91, 91, 93), rather than
        // OpaqueControlDark. Composite a contrast backplate AFTER Haze, keeping
        // its outer rim and the independent foreground layer.
        if (progress > 0f) {
            glassNeutralLabelScrim(isDark, hazeState != null, effectiveContainerColor)?.let { scrim ->
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .padding(1.dp)
                            .background(scrim, shape),
                )
            }
        }
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides effectiveContentColor) {
                content()
            }
        }
    }
}

/**
 * iOS용 48dp 원형 Haze 2 Liquid Glass 아이콘 버튼.
 * [isBandalartGlassEnabled] 전환 시 불투명 원형 바탕과 유리 질감 사이를 점진적으로 보간한다.
 */
@Composable
fun BandalartGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = GLASS_CONTROL_MIN_SIZE,
    hazeState: HazeState? = null,
    selection: HazeSourceSelection = HazeSourceSelection.Behind,
    containerColor: Color? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    val isDark = CupertinoTheme.colorScheme.isDark
    val glassProgress = rememberGlassTransitionProgress(enabled = isBandalartGlassEnabled())
    val progress = glassProgress.value
    val effectiveContainerColor = if (enabled) containerColor else null
    val effectiveContentColor = glassControlContentColor(enabled, isDark, contentColor)
    val style =
        rememberBandalartControlGlassStyle(
            shape = CircleShape,
            isDark = isDark,
            containerColor = effectiveContainerColor,
            pressedScale = if (enabled) ICON_BUTTON_PRESSED_SCALE else 1f,
            alphaState = glassProgress,
        )
    val fallbackColor = effectiveContainerColor ?: if (isDark) OpaqueControlDark else OpaqueControlLight
    val surfaceModifier =
        if (progress > 0f) {
            val input =
                if (hazeState != null) {
                    HazeInput.Sources(state = hazeState, selection = selection)
                } else {
                    HazeInput.Content
                }
            Modifier
                .then(
                    if (progress < 1f) {
                        Modifier.background(fallbackColor.copy(alpha = 1f - progress), CircleShape)
                    } else {
                        Modifier
                    },
                ).hazeGlass(
                    input = input,
                    style = style,
                    interactionSource = interactionSource,
                )
        } else {
            Modifier.background(fallbackColor, CircleShape)
        }

    Box(
        modifier =
            modifier
                .size(size)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .then(surfaceModifier)
                    .then(if (hazeState == null) Modifier.background(fallbackColor, CircleShape) else Modifier),
        )
        CompositionLocalProvider(LocalContentColor provides effectiveContentColor) {
            content()
        }
    }
}

private val GLASS_CONTROL_MIN_SIZE = 48.dp
private const val BUTTON_PRESSED_SCALE = 1.04f
private const val ICON_BUTTON_PRESSED_SCALE = 1.06f

internal fun glassControlContentColor(
    enabled: Boolean,
    isDark: Boolean,
    contentColor: Color
): Color =
    if (enabled)
        contentColor
    else if (isDark)
        DisabledContentDark
    else
        DisabledContentLight

/**
 * Only dark neutral self-content text controls need this contrast backplate.
 * 85% dark fill over even a white rendered glass yields a sufficiently dark
 * center while leaving the Haze rim and a small amount of its variation.
 */
internal fun glassNeutralLabelScrim(
    isDark: Boolean,
    hasBackdrop: Boolean,
    containerColor: Color?,
): Color? =
    if (isDark && !hasBackdrop && containerColor == null)
        Color(0xFF1C1C1E).copy(alpha = 0.85f)
    else
        null

private val DisabledContentDark = Color(0xFFB8BEC9)
private val DisabledContentLight = Color(0xFF4B5563)
internal val OpaqueControlDark = Color(0xFF2C2C2E)
internal val OpaqueControlLight = Color(0xFFE5E5EA)
