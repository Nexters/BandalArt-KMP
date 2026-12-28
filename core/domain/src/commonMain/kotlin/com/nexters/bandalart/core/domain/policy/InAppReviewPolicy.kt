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

package com.nexters.bandalart.core.domain.policy

const val IN_APP_REVIEW_COOLDOWN_DAYS = 90L
const val IN_APP_REVIEW_COOLDOWN_MILLIS = IN_APP_REVIEW_COOLDOWN_DAYS * 24L * 60L * 60L * 1000L

data class InAppReviewHistory(
    val lastRequestedAtEpochMillis: Long? = null,
    val lastRequestedAppVersion: String? = null,
)

fun shouldRequestInAppReview(
    history: InAppReviewHistory,
    currentAppVersion: String,
    nowEpochMillis: Long,
    cooldownMillis: Long = IN_APP_REVIEW_COOLDOWN_MILLIS,
): Boolean {
    if (currentAppVersion.isBlank()) return false
    if (history.lastRequestedAppVersion == currentAppVersion) return false
    val lastRequestedAt = history.lastRequestedAtEpochMillis
    if (lastRequestedAt != null && nowEpochMillis - lastRequestedAt < cooldownMillis) {
        return false
    }
    return true
}
