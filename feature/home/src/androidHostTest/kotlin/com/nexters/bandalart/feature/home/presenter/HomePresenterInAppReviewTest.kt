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

package com.nexters.bandalart.feature.home.presenter

import app.cash.turbine.ReceiveTurbine
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.policy.InAppReviewHistory
import com.nexters.bandalart.core.domain.repository.InAppReviewRepository
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.model.ShareRatio
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomePresenterInAppReviewTest {
    @Test
    fun saveImageTriggersInAppReviewAfterDelayAndRecordsOnLaunch() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestSave)
                val saving = awaitState { it.imageRequest == HomeScreen.ImageRequest.Save }
                saving.eventSink(HomeScreen.Event.ImageSaveCompleted(saved = true))
                awaitState { it.imageRequest == null }

                advanceTimeBy(HOME_SAVE_IN_APP_REVIEW_DELAY_MILLIS - 1L)
                expectNoEvents()

                advanceTimeBy(1L)
                val reviewState = awaitState { it.effect == HomeScreen.Effect.RequestInAppReview }
                reviewState.eventSink(HomeScreen.Event.InAppReviewAttempted(launched = true))
                reviewState.eventSink(HomeScreen.Event.ConsumeEffect)
                advanceUntilIdle()

                assertEquals(
                    InAppReviewHistory(
                        lastRequestedAtEpochMillis = NOW_EPOCH_MILLIS,
                        lastRequestedAppVersion = CURRENT_APP_VERSION,
                    ),
                    reviewRepository.history,
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun shareSheetCompletedOnIosTriggersInAppReview() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestShare(ShareRatio.STORY))
                val sharing = awaitState { it.imageRequest == HomeScreen.ImageRequest.Share(ShareRatio.STORY) }
                sharing.eventSink(HomeScreen.Event.ImageRequestHandled)
                val afterShare = awaitState { it.imageRequest == null }

                afterShare.eventSink(HomeScreen.Event.ShareSheetCompleted(completed = true))
                advanceTimeBy(HOME_SHARE_IN_APP_REVIEW_DELAY_MILLIS)

                val reviewState = awaitState { it.effect == HomeScreen.Effect.RequestInAppReview }
                assertEquals(HomeScreen.Effect.RequestInAppReview, reviewState.effect)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun shareSheetCanceledDoesNotTriggerInAppReviewEvenAfterForeground() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestShare(ShareRatio.STORY))
                val sharing = awaitState { it.imageRequest == HomeScreen.ImageRequest.Share(ShareRatio.STORY) }
                sharing.eventSink(HomeScreen.Event.ImageRequestHandled)
                val afterShare = awaitState { it.imageRequest == null }

                afterShare.eventSink(HomeScreen.Event.ShareSheetCompleted(completed = false))
                afterShare.eventSink(HomeScreen.Event.DeadlineReminderForegrounded)
                advanceUntilIdle()

                expectNoEvents()
                assertNull(reviewRepository.history.lastRequestedAtEpochMillis)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun unconfirmedAndroidShareReturnToForegroundNeverRequestsReview() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestShare(ShareRatio.STORY))
                val sharing = awaitState { it.imageRequest == HomeScreen.ImageRequest.Share(ShareRatio.STORY) }
                sharing.eventSink(HomeScreen.Event.ImageRequestHandled)
                val afterShare = awaitState { it.imageRequest == null }

                afterShare.eventSink(HomeScreen.Event.DeadlineReminderForegrounded)
                advanceUntilIdle()

                expectNoEvents()
                assertNull(reviewRepository.history.lastRequestedAtEpochMillis)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun failedOrUnconfirmedGallerySaveDoesNotRequestReview() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestSave)
                val saving = awaitState { it.imageRequest == HomeScreen.ImageRequest.Save }
                saving.eventSink(HomeScreen.Event.ImageSaveCompleted(saved = false))
                awaitState { it.imageRequest == null }
                advanceUntilIdle()
                expectNoEvents()
                assertNull(reviewRepository.history.lastRequestedAtEpochMillis)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun genericImageRequestHandledIsNotSaveSuccess() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestSave)
                val saving = awaitState { it.imageRequest == HomeScreen.ImageRequest.Save }
                saving.eventSink(HomeScreen.Event.ImageRequestHandled)
                awaitState { it.imageRequest == null }

                advanceUntilIdle()
                expectNoEvents()
                assertNull(reviewRepository.history.lastRequestedAtEpochMillis)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun sameVersionHistoryBlocksInAppReviewAfterSave() =
        runTest {
            val reviewRepository =
                FakeInAppReviewRepository(
                    initialHistory =
                        InAppReviewHistory(
                            lastRequestedAtEpochMillis = 0L,
                            lastRequestedAppVersion = CURRENT_APP_VERSION,
                        ),
                )
            val presenter = createPresenter(reviewRepository = reviewRepository)

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestSave)
                val saving = awaitState { it.imageRequest == HomeScreen.ImageRequest.Save }
                saving.eventSink(HomeScreen.Event.ImageSaveCompleted(saved = true))
                awaitState { it.imageRequest == null }

                advanceUntilIdle()
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun unlaunchedReviewAttemptDoesNotRecordHistory() =
        runTest {
            val reviewRepository = FakeInAppReviewRepository()
            val presenter =
                createPresenter(
                    reviewRepository = reviewRepository,
                    saveDelayMillis = 0L,
                )

            presenter.test {
                val initial = awaitLoadedState(this@runTest)
                initial.eventSink(HomeScreen.Event.RequestSave)
                val saving = awaitState { it.imageRequest == HomeScreen.ImageRequest.Save }
                saving.eventSink(HomeScreen.Event.ImageSaveCompleted(saved = true))

                val reviewState = awaitState { it.effect == HomeScreen.Effect.RequestInAppReview }
                reviewState.eventSink(HomeScreen.Event.InAppReviewAttempted(launched = false))
                advanceUntilIdle()

                assertNull(reviewRepository.history.lastRequestedAtEpochMillis)
                assertNull(reviewRepository.history.lastRequestedAppVersion)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun createPresenter(
        reviewRepository: InAppReviewRepository,
        saveDelayMillis: Long = HOME_SAVE_IN_APP_REVIEW_DELAY_MILLIS,
        shareDelayMillis: Long = HOME_SHARE_IN_APP_REVIEW_DELAY_MILLIS,
    ): HomePresenter {
        val mainCell = BandalartCellEntity(id = 10L, title = "2027 목표", parentId = null)
        val subCell = BandalartCellEntity(id = 11L, title = "건강", parentId = mainCell.id)
        val taskCell = BandalartCellEntity(id = 12L, title = "러닝", parentId = subCell.id)
        val bandalart =
            BandalartEntity(
                id = 1L,
                mainColor = "#3FFFBA",
                subColor = "#111827",
                profileEmoji = "🎯",
                title = "2027 목표",
                description = null,
                dueDate = null,
                isCompleted = false,
                completionRatio = 25,
            )
        return HomePresenter(
            navigator = FakeNavigator(HomeScreen),
            bandalartRepository =
                FakeBandalartRepository(
                    initialBandalarts = listOf(bandalart),
                    recentBandalartId = 1L,
                    createdBandalart = bandalart,
                    mainCells = mapOf(1L to mainCell),
                    childCells = mapOf(mainCell.id to listOf(subCell), subCell.id to listOf(taskCell)),
                ),
            bandalartSlotRepository = FakeBandalartSlotRepository(maxSlots = 1),
            inAppUpdateRepository = FakeInAppUpdateRepository(),
            settingsRepository = FakeSettingsRepository(initialTaskCompletionTooltipDismissed = true),
            inAppReviewRepository = reviewRepository,
            currentAppVersion = { CURRENT_APP_VERSION },
            nowEpochMillis = { NOW_EPOCH_MILLIS },
            saveInAppReviewDelayMillis = saveDelayMillis,
            shareInAppReviewDelayMillis = shareDelayMillis,
        )
    }

    private suspend fun ReceiveTurbine<HomeScreen.State>.awaitLoadedState(scope: TestScope): HomeScreen.State {
        scope.advanceUntilIdle()
        var state = awaitItem()
        while (state.bandalartData == null) {
            state = awaitItem()
        }
        return state
    }

    private suspend fun ReceiveTurbine<HomeScreen.State>.awaitState(predicate: (HomeScreen.State) -> Boolean): HomeScreen.State {
        while (true) {
            val state = awaitItem()
            if (predicate(state)) return state
        }
    }

    private class FakeInAppReviewRepository(
        initialHistory: InAppReviewHistory = InAppReviewHistory(),
    ) : InAppReviewRepository {
        var history: InAppReviewHistory = initialHistory
            private set

        override suspend fun getInAppReviewHistory(): InAppReviewHistory = history

        override suspend fun recordInAppReviewRequested(
            requestedAtEpochMillis: Long,
            appVersion: String,
        ) {
            history =
                InAppReviewHistory(
                    lastRequestedAtEpochMillis = requestedAtEpochMillis,
                    lastRequestedAppVersion = appVersion,
                )
        }
    }

    private companion object {
        const val CURRENT_APP_VERSION = "2.10.3"
        const val NOW_EPOCH_MILLIS = 1_800_000_000_000L
    }
}
