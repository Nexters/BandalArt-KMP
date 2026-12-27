package com.nexters.bandalart.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.ui.isReduceMotionEnabled

private val INDICATOR_HEIGHT = 8.dp
private val INDICATOR_INACTIVE_WIDTH = 8.dp
private val INDICATOR_ACTIVE_WIDTH = 22.dp
private const val INDICATOR_ANIM_MILLIS = 260

@Composable
fun PagerIndicator(
    pageCount: Int,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = isReduceMotionEnabled()
    val widthSpec =
        if (reduceMotion) {
            snap<Dp>()
        } else {
            tween<Dp>(durationMillis = INDICATOR_ANIM_MILLIS, easing = EaseOutBack)
        }
    val colorSpec =
        if (reduceMotion) {
            snap<Color>()
        } else {
            tween<Color>(durationMillis = INDICATOR_ANIM_MILLIS)
        }

    Box(modifier = modifier) {
        Row(
            modifier =
                Modifier
                    .height(32.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pageCount) { iteration ->
                val isSelected = pagerState.currentPage == iteration
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) INDICATOR_ACTIVE_WIDTH else INDICATOR_INACTIVE_WIDTH,
                    animationSpec = widthSpec,
                    label = "pagerIndicatorWidth",
                )
                val fillColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                    animationSpec = colorSpec,
                    label = "pagerIndicatorFill",
                )
                val borderColor by animateColorAsState(
                    targetValue =
                        if (isSelected) {
                            Color.Transparent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    animationSpec = colorSpec,
                    label = "pagerIndicatorBorder",
                )
                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = 4.dp)
                            .width(dotWidth)
                            .height(INDICATOR_HEIGHT)
                            .background(fillColor, CircleShape)
                            .border(1.dp, borderColor, CircleShape),
                )
            }
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun PagerIndicatorPreview() {
    val pageCount = 2
    val pagerState = rememberPagerState(pageCount = { pageCount })

    BandalartTheme {
        PagerIndicator(
            pageCount = 2,
            pagerState = pagerState,
        )
    }
}
