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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import io.github.aakira.napier.Napier

@Composable
internal actual fun PlatformNetworkImage(
    imageUri: String?,
    contentDescription: String?,
    modifier: Modifier,
    placeholder: Painter?,
    contentScale: ContentScale,
) {
    AsyncImage(
        model = imageUri,
        contentDescription = contentDescription,
        modifier = modifier,
        placeholder = placeholder,
        error = placeholder,
        alignment = Alignment.Center,
        contentScale = contentScale,
        onError = { state ->
            Napier.e("AsyncImage.Error", state.result.throwable)
        },
    )
}
