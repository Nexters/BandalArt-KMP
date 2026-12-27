/*
 * Copyright 2025 easyhooon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.nexters.bandalart.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.designsystem.theme.MainColor
import androidx.compose.ui.tooling.preview.Preview
import com.nexters.bandalart.feature.home.isReduceMotionEnabled
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val RATIO_DELAY_MILLIS = 150
private const val RATIO_MILLIS = 600
private const val BUMP_GROW_MILLIS = 200
private const val BUMP_SHRINK_MILLIS = 400
private const val BUMP_THICKNESS = 1.6f

/** 헤더의 달성률 숫자와 막대가 함께 쓰는 움직이는 달성률. */
@Stable
internal class CompletionRatioMotion(
    initialRatio: Float,
) {
    private val ratioAnimation = Animatable(initialRatio)
    private val thicknessAnimation = Animatable(1f)
    private var shown: Pair<Long, Int>? = null

    /** 0~100 */
    val ratio: Float get() = ratioAnimation.value

    /** 막대 두께 배율 */
    val thickness: Float get() = thicknessAnimation.value

    suspend fun show(
        bandalartId: Long,
        completionRatio: Int,
        reduceMotion: Boolean,
    ) {
        val increased = isRatioIncreased(shown, bandalartId, completionRatio)
        shown = bandalartId to completionRatio
        thicknessAnimation.snapTo(1f)
        if (reduceMotion) {
            ratioAnimation.snapTo(completionRatio.toFloat())
            return
        }
        coroutineScope {
            launch {
                ratioAnimation.animateTo(
                    completionRatio.toFloat(),
                    tween(RATIO_MILLIS, RATIO_DELAY_MILLIS, LinearOutSlowInEasing),
                )
            }
            if (increased) {
                thicknessAnimation.animateTo(BUMP_THICKNESS, tween(BUMP_GROW_MILLIS, RATIO_DELAY_MILLIS))
                thicknessAnimation.animateTo(1f, tween(BUMP_SHRINK_MILLIS))
            }
        }
    }
}

/** 같은 표에서 달성률이 올랐을 때만 true. 첫 표시와 표 전환은 강조하지 않는다. */
internal fun isRatioIncreased(
    shown: Pair<Long, Int>?,
    bandalartId: Long,
    completionRatio: Int,
): Boolean = shown != null && shown.first == bandalartId && completionRatio > shown.second

@Composable
internal fun rememberCompletionRatioMotion(
    bandalartId: Long,
    completionRatio: Int,
): CompletionRatioMotion {
    val reduceMotion = isReduceMotionEnabled()
    val motion = remember { CompletionRatioMotion(if (reduceMotion) completionRatio.toFloat() else 0f) }
    LaunchedEffect(motion, bandalartId, completionRatio, reduceMotion) {
        motion.show(bandalartId, completionRatio, reduceMotion)
    }
    return motion
}

@Composable
internal fun CompletionRatioProgressBar(
    motion: CompletionRatioMotion,
    progressColor: Color,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Spacer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(8.dp)
                .graphicsLayer { scaleY = motion.thickness }
                .drawBehind {
                    val radius = CornerRadius(5.dp.toPx())
                    drawRoundRect(trackColor, cornerRadius = radius)
                    drawRoundRect(
                        color = progressColor,
                        size = size.copy(width = size.width * motion.ratio / 100f),
                        cornerRadius = radius,
                    )
                },
    )
}

// @ComponentPreview
@Preview
@Composable
private fun CompletionRatioProgressBarPreview() {
    BandalartTheme {
        CompletionRatioProgressBar(
            motion = remember { CompletionRatioMotion(initialRatio = 66f) },
            progressColor = MainColor,
        )
    }
}
