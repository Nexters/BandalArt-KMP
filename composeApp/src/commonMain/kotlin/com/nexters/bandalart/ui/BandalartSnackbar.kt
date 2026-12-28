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

package com.nexters.bandalart.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.bandalartOverlayTextStyle
import com.nexters.bandalart.core.ui.isReduceMotionEnabled

@Composable
internal fun BandalartSnackbar(
    message: String,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = isReduceMotionEnabled()
    val entranceProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(message, reduceMotion) {
        if (reduceMotion) {
            entranceProgress.snapTo(1f)
        } else {
            entranceProgress.snapTo(0f)
            entranceProgress.animateTo(1f, tween(SNACKBAR_ENTRANCE_MILLIS, easing = EaseOutBack))
        }
    }

    Surface(
        modifier =
            modifier
                .widthIn(min = 120.dp, max = 360.dp)
                .graphicsLayer {
                    val progress = if (reduceMotion) 1f else entranceProgress.value
                    val scale = SNACKBAR_START_SCALE + (1f - SNACKBAR_START_SCALE) * progress
                    scaleX = scale
                    scaleY = scale
                    translationY = -SNACKBAR_SLIDE_DISTANCE.toPx() * (1f - progress)
                    alpha = progress.coerceIn(0f, 1f)
                },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 8.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.12f)),
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            style = bandalartOverlayTextStyle(),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}

private const val SNACKBAR_ENTRANCE_MILLIS = 320
private const val SNACKBAR_START_SCALE = 0.90f
private val SNACKBAR_SLIDE_DISTANCE = 18.dp

// @ComponentPreview
// @Composable
// private fun BandalartSnackbarPreview() {
//     BandalartTheme {
//         BandalartSnackbar(message = "새로운 반다라트를 생성했어요")
//     }
// }
