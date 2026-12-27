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

package com.nexters.bandalart.core.ui

import androidx.compose.runtime.Composable
import io.github.compose.jindong.Jindong
import io.github.compose.jindong.JindongProvider
import io.github.compose.jindong.core.model.HapticIntensity
import io.github.compose.jindong.dsl.Haptic
import kotlin.time.Duration.Companion.milliseconds

@Composable
actual fun PlatformHapticProvider(content: @Composable () -> Unit) {
    JindongProvider(content = content)
}

@Composable
actual fun PlatformTaskCompletionHaptic(
    key: Any?,
    durationMillis: Int,
) {
    Jindong(key) {
        Haptic(
            duration = durationMillis.milliseconds,
            intensity = HapticIntensity.MEDIUM,
        )
    }
}
