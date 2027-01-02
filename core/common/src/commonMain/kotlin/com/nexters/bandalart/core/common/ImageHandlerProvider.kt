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

package com.nexters.bandalart.core.common

import androidx.compose.ui.graphics.ImageBitmap
import com.eygraber.uri.Uri

enum class ImageSaveResult {
    SAVED,
    FAILED,

    /** Handoff started, but platform gives no definitive completion signal. */
    UNCONFIRMED,
}

expect class ImageHandlerProvider {
    fun externalShareForBitmap(
        bitmap: ImageBitmap,
        onShareCompleted: (Boolean) -> Unit = {},
    )

    fun bitmapToFileUri(bitmap: ImageBitmap): Uri?

    fun shareImage(imageUri: Uri)

    suspend fun saveImageToGallery(bitmap: ImageBitmap): ImageSaveResult

    suspend fun saveUriToGallery(imageUri: Uri): ImageSaveResult

    fun saveBitmapToDisk(bitmap: ImageBitmap): String
}
