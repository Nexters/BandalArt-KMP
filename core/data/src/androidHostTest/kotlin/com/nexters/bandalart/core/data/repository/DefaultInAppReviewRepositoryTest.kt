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

package com.nexters.bandalart.core.data.repository

import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.domain.policy.InAppReviewHistory
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DefaultInAppReviewRepositoryTest {
    private val dataStore = mockk<BandalartDataStore>(relaxed = true)
    private val repository = DefaultInAppReviewRepository(dataStore)

    @Test
    fun historyIsMappedFromDataStore() =
        runTest {
            coEvery { dataStore.getInAppReviewLastRequestedAtEpochMillis() } returns 1_700_000_000_000L
            coEvery { dataStore.getInAppReviewLastRequestedAppVersion() } returns "2.10.1"

            assertEquals(
                InAppReviewHistory(
                    lastRequestedAtEpochMillis = 1_700_000_000_000L,
                    lastRequestedAppVersion = "2.10.1",
                ),
                repository.getInAppReviewHistory(),
            )
        }

    @Test
    fun recordedRequestIsPersistedToDataStore() =
        runTest {
            repository.recordInAppReviewRequested(
                requestedAtEpochMillis = 1_700_000_000_000L,
                appVersion = "2.10.1",
            )

            coVerify(exactly = 1) {
                dataStore.recordInAppReviewRequested(
                    requestedAtEpochMillis = 1_700_000_000_000L,
                    appVersion = "2.10.1",
                )
            }
        }
}
