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

import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIWindowScene

class IosInAppReviewGateway : InAppReviewGateway {
    @Suppress("TooGenericExceptionCaught")
    override suspend fun requestReview(): Boolean =
        withContext(Dispatchers.Main) {
            try {
                val activeWindowScene =
                    UIApplication.sharedApplication.connectedScenes
                        .mapNotNull { it as? UIWindowScene }
                        .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
                        ?: return@withContext false
                val rootController =
                    activeWindowScene.windows
                        .mapNotNull { it as? platform.UIKit.UIWindow }
                        .firstOrNull { it.isKeyWindow() }
                        ?.rootViewController
                        ?: return@withContext false
                // Don't overlap a system share sheet, permission UI, or another presented controller.
                if (rootController.presentedViewController != null) return@withContext false

                SKStoreReviewController.requestReviewInScene(activeWindowScene)
                true
            } catch (exception: Exception) {
                Napier.w("Failed to request iOS in-app review: ${exception.message}", tag = TAG)
                false
            }
        }

    private companion object {
        private const val TAG = "InAppReview"
    }
}
