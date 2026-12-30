/*
 * Copyright 2026 easyhooon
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
package com.nexters.bandalart.feature.home.ui.bandalart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

/** 셀 하나의 완료 효과(색 채움, 체크) 전체 길이. */
internal const val CELL_COMPLETION_MILLIS = 560

private const val FILL_MILLIS = 300f
private const val SETTLE_START_MILLIS = 260f
private const val SETTLE_MILLIS = 260f
private const val CHECK_POP_START_MILLIS = 260f
private const val CHECK_POP_MILLIS = 260f
private const val CHECK_STROKE_START_MILLIS = 340f
private const val CHECK_STROKE_MILLIS = 220f

private const val WAVE_START_MILLIS = 300f
private const val WAVE_STEP_MILLIS = 60f
private const val WAVE_CELL_MILLIS = 300f
private const val WAVE_MAX_DISTANCE = 3
private const val WAVE_SCALE = 0.08f

/** 서브 목표 묶음을 모두 채웠을 때 물결 효과 전체 길이. */
internal const val GROUP_WAVE_MILLIS = (WAVE_START_MILLIS + WAVE_STEP_MILLIS * WAVE_MAX_DISTANCE + WAVE_CELL_MILLIS).toInt()

private const val TEMPLATE_REVEAL_STEP_MILLIS = 65f
private const val TEMPLATE_REVEAL_CELL_MILLIS = 300f
private const val TEMPLATE_REVEAL_MAX_DISTANCE = 2
private const val TEMPLATE_REVEAL_START_SCALE = 0.84f
private const val BOARD_CENTER_INDEX = 2

/** 템플릿으로 새 표를 만들 때 가운데부터 바깥으로 채워지는 효과 전체 길이. */
internal const val TEMPLATE_REVEAL_MILLIS =
    (TEMPLATE_REVEAL_STEP_MILLIS * TEMPLATE_REVEAL_MAX_DISTANCE + TEMPLATE_REVEAL_CELL_MILLIS).toInt()

private val CheckColor = Color(0xFF6B7280)
private const val CHECK_VIEWPORT = 20f

private class CompletionHistory(
    var isCompleted: Boolean,
)

/**
 * 미완료에서 완료로 바뀐 순간부터 지난 시간(ms)을 돌려준다.
 * 처음 표시할 때, 다른 셀로 바뀔 때, 완료를 취소할 때와 [enabled]가 false일 때는 효과가 끝난 값([durationMillis])이다.
 * 완료색이 한 프레임 먼저 보이지 않도록 전환을 effect가 아닌 컴포지션에서 판단한다.
 */
@Composable
internal fun rememberCompletionElapsed(
    cellId: Long,
    isCompleted: Boolean,
    enabled: Boolean,
    durationMillis: Int,
): () -> Float {
    val history = remember(cellId) { CompletionHistory(isCompleted) }
    val elapsed =
        remember(cellId, isCompleted) {
            Animatable(if (shouldPlayCompletion(history.isCompleted, isCompleted, enabled)) 0f else durationMillis.toFloat())
        }
    SideEffect { history.isCompleted = isCompleted }
    LaunchedEffect(elapsed) {
        if (elapsed.value < durationMillis) {
            elapsed.animateTo(durationMillis.toFloat(), tween(durationMillis, easing = LinearEasing))
        }
    }
    return remember(elapsed, enabled) {
        { if (enabled) elapsed.value else durationMillis.toFloat() }
    }
}

internal fun shouldPlayCompletion(
    wasCompleted: Boolean,
    isCompleted: Boolean,
    enabled: Boolean,
): Boolean = enabled && !wasCompleted && isCompleted

/** [distance]칸 떨어진 셀의 물결 배율. 서브 목표 셀에서 멀수록 늦게 커졌다 돌아온다. */
internal fun groupWaveScale(
    elapsedMillis: Float,
    distance: Int,
): Float {
    val progress = phase(elapsedMillis, WAVE_START_MILLIS + WAVE_STEP_MILLIS * distance, WAVE_CELL_MILLIS)
    return 1f + WAVE_SCALE * sin(PI.toFloat() * progress)
}

@Composable
internal fun rememberTemplateRevealElapsed(
    bandalartId: Long,
    enabled: Boolean,
): () -> Float {
    val elapsed =
        remember(bandalartId, enabled) {
            Animatable(if (shouldPlayTemplateReveal(enabled)) 0f else TEMPLATE_REVEAL_MILLIS.toFloat())
        }
    LaunchedEffect(elapsed, enabled) {
        if (enabled && elapsed.value < TEMPLATE_REVEAL_MILLIS) {
            elapsed.animateTo(
                TEMPLATE_REVEAL_MILLIS.toFloat(),
                tween(TEMPLATE_REVEAL_MILLIS, easing = LinearEasing),
            )
        }
    }
    return remember(elapsed, enabled) {
        { if (enabled) elapsed.value else TEMPLATE_REVEAL_MILLIS.toFloat() }
    }
}

internal fun shouldPlayTemplateReveal(enabled: Boolean): Boolean = enabled

/** 5x5 반다라트 표에서 가운데 메인 셀(2, 2)로부터의 링 거리(0~2). */
internal fun templateBoardDistance(
    boardRow: Int,
    boardCol: Int,
): Int = max(abs(boardRow - BOARD_CENTER_INDEX), abs(boardCol - BOARD_CENTER_INDEX))

internal fun templateRevealAlpha(
    elapsedMillis: Float,
    distance: Int,
): Float = EaseOutCubic.transform(phase(elapsedMillis, TEMPLATE_REVEAL_STEP_MILLIS * distance, TEMPLATE_REVEAL_CELL_MILLIS * 0.6f))

internal fun templateRevealScale(
    elapsedMillis: Float,
    distance: Int,
): Float {
    val progress = phase(elapsedMillis, TEMPLATE_REVEAL_STEP_MILLIS * distance, TEMPLATE_REVEAL_CELL_MILLIS)
    val eased = EaseOutBack.transform(progress)
    return TEMPLATE_REVEAL_START_SCALE + (1f - TEMPLATE_REVEAL_START_SCALE) * eased
}

/** 누른 자리([origin])에서 [accent]가 퍼진 뒤 완료색으로 가라앉는 태스크 셀 배경. */
internal fun DrawScope.drawTaskCompletion(
    elapsedMillis: Float,
    origin: Offset?,
    initial: Color,
    accent: Color,
    completed: Color,
) {
    val center = origin ?: size.center
    val reach =
        Offset(max(center.x, size.width - center.x), max(center.y, size.height - center.y)).getDistance()
    drawRect(initial)
    drawCircle(
        color = lerp(accent, completed, phase(elapsedMillis, SETTLE_START_MILLIS, SETTLE_MILLIS)),
        radius = reach * EaseOutCubic.transform(phase(elapsedMillis, 0f, FILL_MILLIS)),
        center = center,
    )
}

/** 글자가 묻히지 않도록 색만 바뀌는 서브 목표 셀 배경. */
internal fun DrawScope.drawSubCompletion(
    elapsedMillis: Float,
    initial: Color,
    completed: Color,
) {
    drawRect(lerp(initial, completed, phase(elapsedMillis, 0f, SETTLE_START_MILLIS + SETTLE_MILLIS)))
}

/** 완료 표시. 원이 튀어나온 뒤 체크 획이 그려진다. */
@Composable
internal fun CompletionCheck(
    elapsedMillis: () -> Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier =
            modifier
                .size(20.dp)
                .semantics {
                    this.contentDescription = contentDescription
                    role = Role.Image
                }.drawWithCache {
                    val unit = size.width / CHECK_VIEWPORT
                    val check =
                        Path().apply {
                            moveTo(6.109f * unit, 10.556f * unit)
                            lineTo(8.068f * unit, 12.123f * unit)
                            cubicTo(8.528f * unit, 12.491f * unit, 9.195f * unit, 12.436f * unit, 9.588f * unit, 11.998f * unit)
                            lineTo(13.887f * unit, 7.222f * unit)
                        }
                    val measure = PathMeasure().apply { setPath(check, false) }
                    val drawnCheck = Path()
                    val stroke = Stroke(width = 1.5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    onDrawBehind {
                        val elapsed = elapsedMillis()
                        val pop = phase(elapsed, CHECK_POP_START_MILLIS, CHECK_POP_MILLIS)
                        if (pop == 0f) return@onDrawBehind
                        scale(EaseOutBack.transform(pop)) {
                            drawCircle(Color.White, radius = 9.25f * unit)
                            drawCircle(CheckColor, radius = 9.25f * unit, style = Stroke(1.5f * unit))
                            val strokeProgress = phase(elapsed, CHECK_STROKE_START_MILLIS, CHECK_STROKE_MILLIS)
                            if (strokeProgress > 0f) {
                                drawnCheck.reset()
                                measure.getSegment(0f, measure.length * strokeProgress, drawnCheck, true)
                                drawPath(drawnCheck, CheckColor, style = stroke)
                            }
                        }
                    }
                },
    )
}

private fun phase(
    elapsedMillis: Float,
    startMillis: Float,
    durationMillis: Float,
): Float = ((elapsedMillis - startMillis) / durationMillis).coerceIn(0f, 1f)
