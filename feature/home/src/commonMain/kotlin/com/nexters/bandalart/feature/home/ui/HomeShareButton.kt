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
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_share
import bandalart.core.designsystem.generated.resources.ic_share
import bandalart.core.designsystem.generated.resources.share_description
import com.nexters.bandalart.core.common.extension.rememberSingleClick
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.LocalHomeHazeState
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import dev.chrisbanes.haze.HazeState
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi

/** iOS(Cupertino)는 Haze 2 유리 버튼, 그 외는 기존 Material 버튼으로 그린다. [hazeState]는 유리 버튼이 굴절시킬 배경이다. */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun HomeShareButton(
    onShareButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHomeHazeState.current,
) {
    AdaptiveWidget(
        material = {
            val reduceMotion = isReduceMotionEnabled()
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScale = remember { Animatable(1f) }

            LaunchedEffect(isPressed, reduceMotion) {
                if (reduceMotion) {
                    pressScale.snapTo(1f)
                } else if (isPressed) {
                    pressScale.animateTo(SHARE_BUTTON_PRESS_SCALE, tween(SHARE_BUTTON_PRESS_MILLIS))
                } else {
                    pressScale.animateTo(1f, tween(SHARE_BUTTON_RELEASE_MILLIS, easing = EaseOutBack))
                }
            }

            Box(
                modifier =
                    modifier
                        .wrapContentSize()
                        .graphicsLayer {
                            val scale = if (reduceMotion) 1f else pressScale.value
                            scaleX = scale
                            scaleY = scale
                        }.clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = rememberSingleClick(onShareButtonClick),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                HomeShareLabel(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 20.dp, bottom = 8.dp))
            }
        },
        cupertino = {
            // Material 쪽 clickableSingle처럼 중복 탭으로 공유가 두 번 열리지 않게 한다.
            BandalartGlassButton(
                onClick = rememberSingleClick(onShareButtonClick),
                hazeState = hazeState,
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 20.dp, bottom = 8.dp),
                modifier = modifier,
            ) {
                HomeShareLabel()
            }
        },
    )
}

@Composable
private fun HomeShareLabel(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_share),
            contentDescription = stringResource(Res.string.share_description),
            tint = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(Res.string.action_share),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.W700,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

private const val SHARE_BUTTON_PRESS_SCALE = 0.95f
private const val SHARE_BUTTON_PRESS_MILLIS = 80
private const val SHARE_BUTTON_RELEASE_MILLIS = 260

// @ComponentPreview
@Preview
@Composable
private fun HomeShareButtonPreview() {
    BandalartTheme {
        HomeShareButton(
            onShareButtonClick = {},
        )
    }
}
