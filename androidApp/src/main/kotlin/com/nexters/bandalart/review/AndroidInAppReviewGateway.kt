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

package com.nexters.bandalart.review

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.nexters.bandalart.core.common.InAppReviewGateway
import io.github.aakira.napier.Napier
import java.lang.ref.WeakReference
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class AndroidInAppReviewGateway(
    application: Application,
    private val reviewManagerFactory: (Activity) -> ReviewManager = { activity ->
        ReviewManagerFactory.create(activity)
    },
) : InAppReviewGateway,
    Application.ActivityLifecycleCallbacks {
    private var resumedActivity = WeakReference<Activity>(null)

    init {
        application.registerActivityLifecycleCallbacks(this)
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun requestReview(): Boolean =
        withContext(Dispatchers.Main.immediate) {
            val activity = currentResumedActivity() ?: return@withContext false
            try {
                val reviewManager = reviewManagerFactory(activity)
                val reviewInfo = requestReviewInfo(reviewManager) ?: return@withContext false
                val activeActivity = currentResumedActivity() ?: return@withContext false
                launchReviewFlow(reviewManager, activeActivity, reviewInfo)
            } catch (exception: Exception) {
                Napier.w("Failed to request Android in-app review: ${exception.message}", tag = TAG)
                false
            }
        }

    private fun currentResumedActivity(): Activity? =
        resumedActivity.get()?.takeUnless { it.isFinishing || it.isDestroyed || !it.hasWindowFocus() }

    private suspend fun requestReviewInfo(reviewManager: ReviewManager): ReviewInfo? =
        suspendCancellableCoroutine { continuation ->
            reviewManager
                .requestReviewFlow()
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        continuation.resume(task.result)
                    } else {
                        Napier.w("Play review flow request failed: ${task.exception?.message}", tag = TAG)
                        continuation.resume(null)
                    }
                }
        }

    private suspend fun launchReviewFlow(
        reviewManager: ReviewManager,
        activity: Activity,
        reviewInfo: ReviewInfo,
    ): Boolean =
        suspendCancellableCoroutine { continuation ->
            reviewManager
                .launchReviewFlow(activity, reviewInfo)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (!task.isSuccessful) {
                        Napier.w("Play review flow launch failed: ${task.exception?.message}", tag = TAG)
                    }
                    continuation.resume(task.isSuccessful)
                }
        }

    override fun onActivityResumed(activity: Activity) {
        resumedActivity = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumedActivity.get() === activity) {
            resumedActivity = WeakReference(null)
        }
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?,
    ) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle,
    ) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        if (resumedActivity.get() === activity) {
            resumedActivity = WeakReference(null)
        }
    }

    private companion object {
        private const val TAG = "InAppReview"
    }
}
