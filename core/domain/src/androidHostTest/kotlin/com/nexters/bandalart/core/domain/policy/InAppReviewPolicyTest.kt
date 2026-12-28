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

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InAppReviewPolicyTest {
    @Test
    fun firstRequestWithValidVersionIsAllowed() {
        assertTrue(
            shouldRequestInAppReview(
                history = InAppReviewHistory(),
                currentAppVersion = "2.10.1",
                nowEpochMillis = 1_000_000L,
            ),
        )
    }

    @Test
    fun blankAppVersionIsBlocked() {
        assertFalse(
            shouldRequestInAppReview(
                history = InAppReviewHistory(),
                currentAppVersion = " ",
                nowEpochMillis = 1_000_000L,
            ),
        )
    }

    @Test
    fun sameAppVersionIsBlockedEvenAfterCooldown() {
        val lastRequestedAt = 1_000_000L
        assertFalse(
            shouldRequestInAppReview(
                history =
                    InAppReviewHistory(
                        lastRequestedAtEpochMillis = lastRequestedAt,
                        lastRequestedAppVersion = "2.10.1",
                    ),
                currentAppVersion = "2.10.1",
                nowEpochMillis = lastRequestedAt + IN_APP_REVIEW_COOLDOWN_MILLIS + 1L,
            ),
        )
    }

    @Test
    fun differentVersionWithinCooldownIsBlocked() {
        val lastRequestedAt = 1_000_000L
        assertFalse(
            shouldRequestInAppReview(
                history =
                    InAppReviewHistory(
                        lastRequestedAtEpochMillis = lastRequestedAt,
                        lastRequestedAppVersion = "2.10.1",
                    ),
                currentAppVersion = "2.11.0",
                nowEpochMillis = lastRequestedAt + IN_APP_REVIEW_COOLDOWN_MILLIS - 1L,
            ),
        )
    }

    @Test
    fun differentVersionAtOrAfterCooldownIsAllowed() {
        val lastRequestedAt = 1_000_000L
        assertTrue(
            shouldRequestInAppReview(
                history =
                    InAppReviewHistory(
                        lastRequestedAtEpochMillis = lastRequestedAt,
                        lastRequestedAppVersion = "2.10.1",
                    ),
                currentAppVersion = "2.11.0",
                nowEpochMillis = lastRequestedAt + IN_APP_REVIEW_COOLDOWN_MILLIS,
            ),
        )
    }

    @Test
    fun clockSkewBackwardsIsBlocked() {
        val lastRequestedAt = 10_000_000L
        assertFalse(
            shouldRequestInAppReview(
                history =
                    InAppReviewHistory(
                        lastRequestedAtEpochMillis = lastRequestedAt,
                        lastRequestedAppVersion = "2.10.1",
                    ),
                currentAppVersion = "2.11.0",
                nowEpochMillis = lastRequestedAt - 5_000L,
            ),
        )
    }
}
