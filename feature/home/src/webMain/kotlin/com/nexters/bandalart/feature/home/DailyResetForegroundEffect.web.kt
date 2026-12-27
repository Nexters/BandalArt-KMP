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

package com.nexters.bandalart.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.browser.document
import org.w3c.dom.events.Event

@Composable
internal actual fun DailyResetForegroundEffect(
    onForeground: () -> Unit,
    onBackground: () -> Unit,
) {
    val currentOnForeground = rememberUpdatedState(onForeground)
    val currentOnBackground = rememberUpdatedState(onBackground)

    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = {
            if (isDocumentVisible()) {
                currentOnForeground.value()
            } else {
                currentOnBackground.value()
            }
        }
        document.addEventListener("visibilitychange", listener)
        onDispose {
            document.removeEventListener("visibilitychange", listener)
        }
    }
}
