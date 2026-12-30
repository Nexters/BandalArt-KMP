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

package com.nexters.bandalart.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.nexters.bandalart.core.designsystem.theme.bandalartOverlayTextStyle
import com.nexters.bandalart.core.ui.isReduceMotionEnabled

@Composable
internal actual fun HomeBalloonTooltip(
    anchorKey: Long,
    text: String,
    alignTop: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val reduceMotion = isReduceMotionEnabled()
    val popProgress = remember(anchorKey) { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(anchorKey, reduceMotion) {
        if (reduceMotion) {
            popProgress.snapTo(1f)
        } else {
            popProgress.snapTo(0f)
            popProgress.animateTo(1f, tween(TOOLTIP_POP_MILLIS, easing = EaseOutBack))
        }
    }

    Box(modifier = modifier) {
        content()
        Popup(
            alignment = if (alignTop) Alignment.TopCenter else Alignment.BottomEnd,
            offset = IntOffset(x = 0, y = if (alignTop) -40 else 40),
            onDismissRequest = onDismiss,
            properties = PopupProperties(focusable = false),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shape = RoundedCornerShape(8.dp),
                modifier =
                    Modifier
                        .padding(8.dp)
                        .widthIn(max = 280.dp)
                        .graphicsLayer {
                            val progress = if (reduceMotion) 1f else popProgress.value
                            val scale = TOOLTIP_START_SCALE + (1f - TOOLTIP_START_SCALE) * progress
                            scaleX = scale
                            scaleY = scale
                            translationY =
                                (if (alignTop) TOOLTIP_SLIDE_DISTANCE else -TOOLTIP_SLIDE_DISTANCE).toPx() * (1f - progress)
                            alpha = progress.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, if (alignTop) 1f else 0f)
                        }.clickable(onClick = onDismiss),
            ) {
                Text(
                    text = text,
                    style = bandalartOverlayTextStyle(),
                    modifier =
                        Modifier
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
    }
}

private const val TOOLTIP_POP_MILLIS = 280
private const val TOOLTIP_START_SCALE = 0.84f
private val TOOLTIP_SLIDE_DISTANCE = 6.dp
