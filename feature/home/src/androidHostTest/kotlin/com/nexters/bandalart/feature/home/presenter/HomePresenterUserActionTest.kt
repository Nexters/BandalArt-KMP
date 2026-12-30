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
import com.nexters.bandalart.core.common.RewardedAdResult
import com.nexters.bandalart.core.domain.analytics.UserAction
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorizationStatus
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.model.ShareRatio
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomePresenterUserActionTest {
    private val actions = mutableListOf<UserAction>()

    @Test
    fun creatingInFreeSlotRecordsTemplate() =
        recordsAfter(
            maxSlots = 4,
            expected = listOf(UserAction.CreateBandalart(BandalartTemplateId.STUDY_PLAN_V1, isRewarded = false)),
        ) { state ->
            state.eventSink(HomeScreen.Event.CreateBandalartFromTemplate(BandalartTemplateId.STUDY_PLAN_V1))
        }

    @Test
    fun creatingBlankInFreeSlotRecordsNoTemplate() =
        recordsAfter(
            maxSlots = 4,
            expected = listOf(UserAction.CreateBandalart(templateId = null, isRewarded = false)),
        ) { state ->
            state.eventSink(HomeScreen.Event.AddBandalart)
        }

    @Test
    fun rewardedCreationRecordsEachStepOnce() =
        recordsRewardedFlow(
            result = RewardedAdResult.REWARDED,
            expected =
                listOf(
                    UserAction.ShowRewardedCreatePrompt,
                    UserAction.StartRewardedCreateAd,
                    UserAction.FinishRewardedCreateAd(UserAction.AdResult.REWARDED),
                    UserAction.CreateBandalart(BandalartTemplateId.STUDY_PLAN_V1, isRewarded = true),
                ),
        )

    @Test
    fun failedAdRecordsFailureAndCreation() =
        recordsRewardedFlow(
            result = RewardedAdResult.FAILED,
            expected =
                listOf(
                    UserAction.ShowRewardedCreatePrompt,
                    UserAction.StartRewardedCreateAd,
                    UserAction.FinishRewardedCreateAd(UserAction.AdResult.FAILED),
                    UserAction.CreateBandalart(BandalartTemplateId.STUDY_PLAN_V1, isRewarded = true),
                ),
        )

    @Test
    fun dismissedAdDoesNotRecordCreation() =
        recordsRewardedFlow(
            result = RewardedAdResult.DISMISSED,
            expected =
                listOf(
                    UserAction.ShowRewardedCreatePrompt,
                    UserAction.StartRewardedCreateAd,
                    UserAction.FinishRewardedCreateAd(UserAction.AdResult.DISMISSED),
                ),
        )

    @Test
    fun automaticFirstBandalartIsNotRecorded() =
        runTest {
            val repository = FakeBandalartRepository(initialBandalarts = emptyList(), createdBandalart = bandalart(1L))

            presenter(repository).test {
                advanceUntilIdle()

                assertEquals(1, repository.createCalls)
                assertEquals(emptyList<UserAction>(), actions)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun completingFromTableIsRecorded() =
        recordsAfter(
            expected = listOf(UserAction.CompleteTask(UserAction.TaskSource.TABLE)),
        ) { state ->
            state.eventSink(HomeScreen.Event.ToggleTaskCompletion(task()))
        }

    @Test
    fun uncompletingFromTableIsNotRecorded() =
        recordsAfter(
            task = task(isCompleted = true),
            expected = emptyList(),
        ) { state ->
            state.eventSink(HomeScreen.Event.ToggleTaskCompletion(task(isCompleted = true)))
        }

    @Test
    fun completingFromCellSheetIsRecordedOnSave() =
        recordsAfter(
            expected = listOf(UserAction.CompleteTask(UserAction.TaskSource.CELL_SHEET)),
        ) { loaded ->
            var state = loaded
            state.eventSink(HomeScreen.Event.OpenCell(CellType.TASK, false, task()))
            while (state.bottomSheet !is HomeScreen.BottomSheetState.Cell) state = awaitItem()
            state.eventSink(HomeScreen.Event.UpdateCompletion(true))
            while ((state.bottomSheet as? HomeScreen.BottomSheetState.Cell)?.cellData?.isCompleted != true) {
                state = awaitItem()
            }
            assertEquals(emptyList<UserAction>(), actions)
            state.eventSink(HomeScreen.Event.SaveCell)
        }

    @Test
    fun sharingAndSavingFromHomeAreRecorded() =
        recordsAfter(
            expected =
                listOf(
                    UserAction.ShareImage(UserAction.ImageSource.HOME, UserAction.ImageRatio.SQUARE),
                    UserAction.SaveImage(UserAction.ImageSource.HOME),
                ),
        ) { state ->
            state.eventSink(HomeScreen.Event.RequestShare(ShareRatio.SQUARE))
            state.eventSink(HomeScreen.Event.RequestSave)
        }

    @Test
    fun closingShareSheetWithoutSharingRecordsOnlyOpening() =
        recordsAfter(expected = listOf(UserAction.OpenShareSheet)) { state ->
            state.eventSink(HomeScreen.Event.OpenShareSheet)
            state.eventSink(HomeScreen.Event.DismissBottomSheet)
        }

    @Test
    fun enablingRemindersIsRecordedButDisablingIsNot() =
        recordsAfter(
            expected =
                listOf(
                    UserAction.EnableReminder(UserAction.Reminder.DEADLINE),
                    UserAction.EnableReminder(UserAction.Reminder.WEEKLY_REVIEW),
                ),
        ) { state ->
            state.eventSink(HomeScreen.Event.ConfirmDeadlineReminderPermission)
            advanceUntilIdle()
            state.eventSink(HomeScreen.Event.ConfirmWeeklyReviewReminderPermission)
            advanceUntilIdle()
            state.eventSink(HomeScreen.Event.SetWeeklyReviewReminderEnabled(false))
        }

    @Test
    fun enablingReminderAfterSystemSettingsIsRecordedOnce() {
        val authorization = FakeAuthorization(DeadlineNotificationAuthorizationStatus.BLOCKED)
        recordsAfter(
            authorization = authorization,
            expected = listOf(UserAction.EnableReminder(UserAction.Reminder.WEEKLY_REVIEW)),
        ) { state ->
            state.eventSink(HomeScreen.Event.ConfirmWeeklyReviewReminderPermission)
            advanceUntilIdle()
            assertEquals(emptyList<UserAction>(), actions)

            authorization.status = DeadlineNotificationAuthorizationStatus.GRANTED
            state.eventSink(HomeScreen.Event.DeadlineReminderForegrounded)
            advanceUntilIdle()
            state.eventSink(HomeScreen.Event.DeadlineReminderForegrounded)
        }
    }

    private fun recordsRewardedFlow(
        result: RewardedAdResult,
        expected: List<UserAction>,
    ) = recordsAfter(expected = expected) { loaded ->
        var state = loaded
        state.eventSink(HomeScreen.Event.CreateBandalartFromTemplate(BandalartTemplateId.STUDY_PLAN_V1))
        while (state.dialog != HomeScreen.DialogState.RewardedCreate) state = awaitItem()
        state.eventSink(HomeScreen.Event.ConfirmRewardedCreate)
        while (state.rewardedAdRequestId == null) state = awaitItem()
        val finished = HomeScreen.Event.RewardedAdFinished(requireNotNull(state.rewardedAdRequestId), result)
        state.eventSink(finished)
        state.eventSink(finished)
    }

    private fun recordsAfter(
        expected: List<UserAction>,
        maxSlots: Int = 3,
        task: BandalartCellEntity = task(),
        authorization: DeadlineNotificationAuthorization =
            FakeAuthorization(DeadlineNotificationAuthorizationStatus.GRANTED),
        act: suspend ActScope.(HomeScreen.State) -> Unit,
    ) = runTest {
        presenter(repository(task), maxSlots, authorization).test {
            var state = awaitItem()
            while (state.bandalartList.size != 3 || state.bandalartData?.id != 1L) state = awaitItem()

            ActScope(this@runTest, this).act(state)
            advanceUntilIdle()

            assertEquals(expected, actions)
            val sentValues = actions.flatMap { action -> action.params.values }
            assertFalse(sentValues.any { value -> USER_TEXT in value })
            cancelAndIgnoreRemainingEvents()
        }
    }

    private class ActScope(
        private val testScope: TestScope,
        private val turbine: ReceiveTurbine<HomeScreen.State>,
    ) {
        suspend fun awaitItem(): HomeScreen.State = turbine.awaitItem()

        fun advanceUntilIdle() = testScope.advanceUntilIdle()
    }

    private fun presenter(
        repository: FakeBandalartRepository,
        maxSlots: Int = 3,
        authorization: DeadlineNotificationAuthorization =
            FakeAuthorization(DeadlineNotificationAuthorizationStatus.GRANTED),
    ) = HomePresenter(
        navigator = FakeNavigator(HomeScreen),
        bandalartRepository = repository,
        bandalartSlotRepository = FakeBandalartSlotRepository(maxSlots = maxSlots),
        inAppUpdateRepository = FakeInAppUpdateRepository(),
        settingsRepository = FakeSettingsRepository(initialTaskCompletionTooltipDismissed = true),
        deadlineNotificationAuthorization = authorization,
        weeklyReviewNotificationAuthorization = WeeklyReviewNotificationAuthorization(authorization),
        userActionTracker = { action -> actions += action },
    )

    private fun repository(task: BandalartCellEntity): FakeBandalartRepository {
        val mainCell = BandalartCellEntity(id = 10L, title = USER_TEXT, parentId = null)
        val subCell = BandalartCellEntity(id = 11L, title = USER_TEXT, parentId = mainCell.id)
        return FakeBandalartRepository(
            initialBandalarts = List(3) { index -> bandalart(index + 1L) },
            recentBandalartId = 1L,
            createdBandalart = bandalart(4L),
            mainCells = mapOf(1L to mainCell),
            childCells = mapOf(mainCell.id to listOf(subCell), subCell.id to listOf(task)),
        )
    }

    private fun task(isCompleted: Boolean = false) =
        BandalartCellEntity(
            id = 12L,
            title = USER_TEXT,
            description = USER_TEXT,
            isCompleted = isCompleted,
            parentId = 11L,
        )

    private fun bandalart(id: Long) =
        BandalartEntity(
            id = id,
            mainColor = "#3FFFBA",
            subColor = "#111827",
            profileEmoji = "🎯",
            title = USER_TEXT,
            description = null,
            dueDate = null,
            isCompleted = false,
            completionRatio = 0,
        )

    private class FakeAuthorization(
        var status: DeadlineNotificationAuthorizationStatus,
    ) : DeadlineNotificationAuthorization {
        override suspend fun getStatus() = status

        override suspend fun requestAuthorization() = status

        override suspend fun openSettings() = Unit
    }

    private companion object {
        const val USER_TEXT = "내가 적은 목표"
    }
}
