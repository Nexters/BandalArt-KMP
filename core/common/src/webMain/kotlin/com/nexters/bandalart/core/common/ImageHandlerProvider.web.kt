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

package com.nexters.bandalart.core.common

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import com.eygraber.uri.Uri
import io.github.aakira.napier.Napier
import org.jetbrains.skia.Image
import kotlin.io.encoding.Base64
import kotlin.time.Clock

private const val PNG_DATA_URI_PREFIX = "data:image/png;base64,"

/** 웹에는 파일 경로가 없어 이미지를 PNG data URI로 주고받고, 실제 저장은 앱인토스 SDK를 아는 쪽에서 [savePng]로 넘겨받는다. */
actual class ImageHandlerProvider(
    private val savePng: (base64: String, fileName: String) -> Unit
) {
    // 토스는 이미지 파일 공유를 지원하지 않는다.
    actual fun externalShareForBitmap(
        bitmap: ImageBitmap,
        onShareCompleted: (Boolean) -> Unit,
    ) {
        Napier.w("이미지 공유는 웹에서 지원하지 않는다.")
        onShareCompleted(false)
    }

    actual fun shareImage(imageUri: Uri) = Napier.w("이미지 공유는 웹에서 지원하지 않는다.")

    actual fun bitmapToFileUri(bitmap: ImageBitmap): Uri? = Uri.parse(saveBitmapToDisk(bitmap))

    actual suspend fun saveImageToGallery(bitmap: ImageBitmap): ImageSaveResult {
        savePng(bitmap.toPngBase64(), newFileName())
        return ImageSaveResult.UNCONFIRMED
    }

    actual suspend fun saveUriToGallery(imageUri: Uri): ImageSaveResult {
        savePng(imageUri.toString().removePrefix(PNG_DATA_URI_PREFIX), newFileName())
        return ImageSaveResult.UNCONFIRMED
    }

    actual fun saveBitmapToDisk(bitmap: ImageBitmap): String = PNG_DATA_URI_PREFIX + bitmap.toPngBase64()

    private fun newFileName(): String = "bandalart_${Clock.System.now().toEpochMilliseconds()}.png"

    private fun ImageBitmap.toPngBase64(): String {
        val data = checkNotNull(Image.makeFromBitmap(asSkiaBitmap()).encodeToData()) { "PNG로 변환하지 못했습니다." }
        return Base64.encode(data.bytes)
    }
}
