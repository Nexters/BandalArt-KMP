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

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.bandalartOverlayTextStyle
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import com.skydoves.balloon.ArrowPositionRules
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.rememberBalloonBuilder
import com.skydoves.balloon.rememberBalloonState

@Composable
internal actual fun HomeBalloonTooltip(
    anchorKey: Long,
    text: String,
    alignTop: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val backgroundColor = MaterialTheme.colorScheme.inverseSurface
    val contentColor = MaterialTheme.colorScheme.inverseOnSurface
    val reduceMotion = isReduceMotionEnabled()
    val style =
        rememberBalloonBuilder(key = backgroundColor to reduceMotion) {
            setArrowSize(10.dp)
            setArrowPositionRules(ArrowPositionRules.ALIGN_ANCHOR)
            setBackgroundColor(backgroundColor)
            setCornerRadius(8.dp)
            setPadding(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 10.dp)
            setMargin(8.dp)
            setMaxWidth(280.dp)
            setBalloonAnimation(if (reduceMotion) BalloonAnimation.NONE else BalloonAnimation.OVERSHOOT)
            setDismissWhenClicked(true)
            setDismissWhenTouchOutside(true)
            setDismissWhenBackPressed(true)
            setAutoDismissDuration(0L)
        }
    val balloonState = rememberBalloonState(style = style, key = anchorKey)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    DisposableEffect(balloonState) {
        balloonState.onDismiss = { currentOnDismiss() }
        onDispose {
            balloonState.dismiss()
            balloonState.onDismiss = null
        }
    }
    LaunchedEffect(balloonState, alignTop) {
        withFrameNanos { }
        if (alignTop) {
            balloonState.showAlignTop()
        } else {
            balloonState.showAlignBottom()
        }
    }

    Balloon(
        state = balloonState,
        modifier = modifier,
        key = anchorKey,
        balloonContent = {
            Text(
                text = text,
                color = contentColor,
                style = bandalartOverlayTextStyle(),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        content = content,
    )
}
