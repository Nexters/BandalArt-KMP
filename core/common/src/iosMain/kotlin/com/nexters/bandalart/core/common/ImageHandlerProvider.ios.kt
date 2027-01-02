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
import io.github.aakira.napier.Napier
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreGraphics.CGBitmapContextCreate
import platform.CoreGraphics.CGBitmapContextCreateImage
import platform.CoreGraphics.CGColorSpaceCreateWithName
import platform.CoreGraphics.CGImageAlphaInfo
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.kCGBitmapByteOrder32Little
import platform.CoreGraphics.kCGColorSpaceSRGB
import platform.Foundation.NSDate
import platform.Foundation.NSString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.stringByAppendingPathComponent
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusNotDetermined
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.popoverPresentationController
import kotlin.coroutines.resume

actual class ImageHandlerProvider {
    @Suppress("TooGenericExceptionCaught")
    actual fun externalShareForBitmap(
        bitmap: ImageBitmap,
        onShareCompleted: (Boolean) -> Unit,
    ) {
        try {
            val image = bitmap.toUiImage()
            shareBitmap(image, onShareCompleted)
        } catch (e: Exception) {
            Napier.e("[externalShareFoBitmap] message: ${e.message}")
            onShareCompleted(false)
        }
    }

    @Suppress("TooGenericExceptionCaught")
    actual fun bitmapToFileUri(bitmap: ImageBitmap): Uri? =
        try {
            val filePath = saveBitmapToDisk(bitmap)
            NSURL.fileURLWithPath(filePath).absoluteString?.let { Uri.parse(it) }
        } catch (e: Exception) {
            Napier.e("Failed to convert bitmap to URI: ${e.message}")
            null
        }

    @Suppress("TooGenericExceptionCaught")
    actual fun shareImage(imageUri: Uri) {
        try {
            val nsUrl = NSURL.URLWithString(imageUri.toString()) ?: return
            shareUrl(nsUrl)
        } catch (e: Exception) {
            Napier.e("Failed to share image: ${e.message}")
        }
    }

    actual fun saveBitmapToDisk(bitmap: ImageBitmap): String {
        val fileName = "shared_image_${NSDate().timeIntervalSince1970}.png"
        val tempDir = NSTemporaryDirectory()
        val filePath = (tempDir as NSString).stringByAppendingPathComponent(fileName)

        val image = bitmap.toUiImage()
        if (image != null) {
            UIImagePNGRepresentation(image)?.writeToFile(filePath, true)
        }

        return filePath
    }

    @OptIn(ExperimentalForeignApi::class)
    @Suppress("TooGenericExceptionCaught")
    actual suspend fun saveImageToGallery(bitmap: ImageBitmap): ImageSaveResult =
        try {
            saveImage(bitmap.toUiImage())
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            ImageSaveResult.FAILED
        }

    @OptIn(ExperimentalForeignApi::class)
    @Suppress("TooGenericExceptionCaught")
    actual suspend fun saveUriToGallery(imageUri: Uri): ImageSaveResult =
        try {
            val path = NSURL.URLWithString(imageUri.toString())?.path
            saveImage(path?.let { UIImage.imageWithContentsOfFile(it) })
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            ImageSaveResult.FAILED
        }

    @OptIn(ExperimentalForeignApi::class)
    private suspend fun saveImage(image: UIImage?): ImageSaveResult {
        image ?: return ImageSaveResult.FAILED
        // Preserve the existing add-only Photos permission boundary.
        val status = PHPhotoLibrary.authorizationStatusForAccessLevel(PHAccessLevelAddOnly)
        val authorized =
            if (status == PHAuthorizationStatusNotDetermined) {
                suspendCancellableCoroutine { continuation ->
                    PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelAddOnly) { granted ->
                        if (continuation.isActive) continuation.resume(granted == PHAuthorizationStatusAuthorized)
                    }
                }
            } else {
                status == PHAuthorizationStatusAuthorized
            }
        if (!authorized) return ImageSaveResult.FAILED
        return suspendCancellableCoroutine { continuation ->
            PHPhotoLibrary.sharedPhotoLibrary().performChanges(
                changeBlock = { PHAssetChangeRequest.creationRequestForAssetFromImage(image) },
                completionHandler = { success, error ->
                    if (continuation.isActive) {
                        continuation.resume(if (success && error == null) ImageSaveResult.SAVED else ImageSaveResult.FAILED)
                    }
                },
            )
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ImageBitmap.toUiImage(): UIImage? {
        val buffer = IntArray(width * height)
        readPixels(buffer)

        // https://github.com/takahirom/roborazzi/blob/main/roborazzi-compose-ios/src/iosMain/kotlin/io/github/takahirom/roborazzi/RoborazziIos.kt#L88C51-L88C68
        val colorSpace = CGColorSpaceCreateWithName(kCGColorSpaceSRGB)
        val bitmapInfo = CGImageAlphaInfo.kCGImageAlphaPremultipliedFirst.value or kCGBitmapByteOrder32Little
        val context =
            CGBitmapContextCreate(
                data = buffer.refTo(0),
                width = width.toULong(),
                height = height.toULong(),
                bitsPerComponent = 8u,
                bytesPerRow = (4 * width).toULong(),
                space = colorSpace,
                bitmapInfo = bitmapInfo,
            )

        val cgImage = CGBitmapContextCreateImage(context)
        return cgImage?.let { UIImage.imageWithCGImage(it) }
    }

    private fun shareBitmap(
        bitmap: UIImage?,
        onShareCompleted: (Boolean) -> Unit,
    ) {
        if (bitmap == null) {
            onShareCompleted(false)
            return
        }
        val activityViewController =
            UIActivityViewController(
                activityItems = listOf(bitmap),
                applicationActivities = null,
            )
        activityViewController.completionWithItemsHandler = { _, completed, _, error ->
            onShareCompleted(completed && error == null)
        }
        if (!presentShareSheet(activityViewController)) onShareCompleted(false)
    }

    private fun shareUrl(nsUrl: NSURL) {
        val activityViewController =
            UIActivityViewController(
                activityItems = listOf(nsUrl),
                applicationActivities = null,
            )
        presentShareSheet(activityViewController)
    }

    // iPad는 공유 시트를 popover로 띄우므로 기준 위치가 없으면 NSException으로 앱이 종료된다.
    // 공유 버튼 위치를 알 수 없어 화면 가운데에 화살표 없이 띄운다. iPhone에서는 popover 설정이 무시된다.
    @OptIn(ExperimentalForeignApi::class)
    private fun presentShareSheet(activityViewController: UIActivityViewController): Boolean {
        val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return false
        if (rootViewController.presentedViewController != null) return false
        activityViewController.popoverPresentationController?.let { popover ->
            val rootView = rootViewController.view
            popover.sourceView = rootView
            popover.sourceRect =
                rootView.bounds.useContents { CGRectMake(origin.x + size.width / 2, origin.y + size.height / 2, 0.0, 0.0) }
            popover.permittedArrowDirections = 0uL
        }
        rootViewController.presentViewController(
            activityViewController,
            animated = true,
            completion = null,
        )
        return true
    }
}
