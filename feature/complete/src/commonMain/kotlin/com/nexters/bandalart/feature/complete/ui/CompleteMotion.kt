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
package com.nexters.bandalart.feature.complete.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlin.math.PI
import kotlin.math.sin

/** 완료 화면 카드 등장과 이모지 바운스 전체 길이. */
internal const val COMPLETE_ENTRANCE_MILLIS = 520

private const val CARD_POP_MILLIS = 400f
private const val CARD_ALPHA_MILLIS = 240f
private const val CARD_START_SCALE = 0.94f

private const val EMOJI_BOUNCE_START_MILLIS = 150f
private const val EMOJI_BOUNCE_MILLIS = 370f
private const val EMOJI_START_SCALE = 0.65f
private const val EMOJI_MAX_ROTATION = 8f

@Composable
internal fun rememberCompleteEntranceElapsed(
    enabled: Boolean,
): () -> Float {
    val elapsed =
        remember(enabled) {
            Animatable(if (shouldPlayCompleteEntrance(enabled)) 0f else COMPLETE_ENTRANCE_MILLIS.toFloat())
        }
    LaunchedEffect(elapsed, enabled) {
        if (enabled && elapsed.value < COMPLETE_ENTRANCE_MILLIS) {
            elapsed.animateTo(
                COMPLETE_ENTRANCE_MILLIS.toFloat(),
                tween(COMPLETE_ENTRANCE_MILLIS, easing = LinearEasing),
            )
        }
    }
    return remember(elapsed, enabled) {
        { if (enabled) elapsed.value else COMPLETE_ENTRANCE_MILLIS.toFloat() }
    }
}

internal fun shouldPlayCompleteEntrance(enabled: Boolean): Boolean = enabled

internal fun completeCardAlpha(elapsedMillis: Float): Float =
    EaseOutCubic.transform(phase(elapsedMillis, 0f, CARD_ALPHA_MILLIS))

internal fun completeCardScale(elapsedMillis: Float): Float {
    val eased = EaseOutBack.transform(phase(elapsedMillis, 0f, CARD_POP_MILLIS))
    return CARD_START_SCALE + (1f - CARD_START_SCALE) * eased
}

internal fun completeCardTranslationY(
    elapsedMillis: Float,
    maxOffsetPx: Float,
): Float {
    val eased = EaseOutBack.transform(phase(elapsedMillis, 0f, CARD_POP_MILLIS))
    return maxOffsetPx * (1f - eased)
}

internal fun completeEmojiScale(elapsedMillis: Float): Float {
    val progress = phase(elapsedMillis, EMOJI_BOUNCE_START_MILLIS, EMOJI_BOUNCE_MILLIS)
    if (progress == 0f) return EMOJI_START_SCALE
    val eased = EaseOutBack.transform(progress)
    return EMOJI_START_SCALE + (1f - EMOJI_START_SCALE) * eased
}

internal fun completeEmojiRotation(elapsedMillis: Float): Float {
    val progress = phase(elapsedMillis, EMOJI_BOUNCE_START_MILLIS, EMOJI_BOUNCE_MILLIS)
    if (progress <= 0f || progress >= 1f) return 0f
    return EMOJI_MAX_ROTATION * sin(2f * PI.toFloat() * progress) * (1f - progress)
}

private fun phase(
    elapsedMillis: Float,
    startMillis: Float,
    durationMillis: Float,
): Float = ((elapsedMillis - startMillis) / durationMillis).coerceIn(0f, 1f)
