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

package com.nexters.bandalart.feature.home

import com.nexters.bandalart.core.common.Language
import com.nexters.bandalart.core.common.RewardedAdResult
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.CompletionHeatmap
import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.entity.WeeklyReviewSummary
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorizationStatus
import com.nexters.bandalart.core.domain.notification.DeadlineReminderSchedulingHealth
import com.nexters.bandalart.core.domain.notification.DeadlineReminderTime
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import kotlinx.datetime.LocalTime
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.core.domain.widget.HomeWidgetPlatform
import com.nexters.bandalart.core.navigation.CommonParcelize
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.ShareRatio
import com.nexters.bandalart.feature.home.model.CellType
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.runtime.screen.ParcelableScreen
import com.slack.circuit.runtime.screen.StaticScreen
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@CommonParcelize
data object HomeScreen : ParcelableScreen, StaticScreen {
    data class State(
        val bandalartList: ImmutableList<BandalartUiModel> = persistentListOf(),
        val bandalartData: BandalartUiModel? = null,
        val bandalartCellData: BandalartCellEntity? = null,
        val isBandalartCompleted: Boolean = false,
        val bottomSheet: BottomSheetState? = null,
        val dialog: DialogState? = null,
        val isDropDownMenuOpened: Boolean = false,
        val imageRequest: ImageRequest? = null,
        val updateVersionCode: Int? = null,
        val themeMode: ThemeMode = ThemeMode.SYSTEM,
        val recentEmojis: ImmutableList<String> = persistentListOf(),
        val rewardedAdRequestId: Long? = null,
        val deadlineReminderEnabled: Boolean = false,
        val deadlineReminderTime: LocalTime = DeadlineReminderTime.Default,
        val deadlineNotificationAuthorizationStatus: DeadlineNotificationAuthorizationStatus =
            DeadlineNotificationAuthorizationStatus.UNSUPPORTED,
        val deadlineReminderSchedulingHealth: DeadlineReminderSchedulingHealth = DeadlineReminderSchedulingHealth(),
        val deadlinePermissionRequestId: Long? = null,
        val weeklyReviewReminderEnabled: Boolean = false,
        val liquidGlassEnabled: Boolean = true,
        val premiumStatus: PremiumStatus = PremiumStatus.UNKNOWN,
        /** 스토어가 평생권 가격을 알려 주지 않으면 null이고, 구매 버튼을 숨긴다. */
        val premiumPrice: String? = null,
        val weeklyReviewNotificationAuthorizationStatus: DeadlineNotificationAuthorizationStatus =
            DeadlineNotificationAuthorizationStatus.UNSUPPORTED,
        val showRoutineSettingsTooltip: Boolean = false,
        val showTaskCompletionTooltip: Boolean = false,
        val completionStreak: Int = 0,
        val templateRevealBandalartId: Long? = null,
        val effect: Effect? = null,
        val eventSink: (Event) -> Unit,
    ) : CircuitUiState

    sealed interface BottomSheetState {
        data class Cell(
            val cellType: CellType,
            val initialCellData: BandalartCellEntity,
            val cellData: BandalartCellEntity,
            val initialBandalartData: BandalartUiModel,
            val bandalartData: BandalartUiModel,
            val isDatePickerOpened: Boolean = false,
            val isEmojiPickerOpened: Boolean = false,
        ) : BottomSheetState

        data class BandalartList(
            val currentBandalartId: Long,
            val isCreationOptionsVisible: Boolean = false,
            val replaceTargetBandalartId: Long? = null,
        ) : BottomSheetState

        data class Emoji(
            val bandalartId: Long,
            val cellId: Long,
            val currentEmoji: String?,
        ) : BottomSheetState

        data object Settings : BottomSheetState

        data object Share : BottomSheetState

        data class WeeklyReview(
            val summary: WeeklyReviewSummary,
            val heatmap: CompletionHeatmap,
        ) : BottomSheetState

        data class RoutineSettings(
            val bandalartId: Long,
            val bandalartTitle: String,
            val dailyResetEnabled: Boolean,
            val hasCompletedCells: Boolean,
        ) : BottomSheetState
    }

    sealed interface DialogState {
        data object BandalartDelete : DialogState

        data object RewardedCreate : DialogState

        data class ResetCompletions(
            val bandalartId: Long,
            val bandalartTitle: String,
        ) : DialogState

        data class CellDelete(
            val cellId: Long,
            val cellType: CellType,
            val cellTitle: String?,
        ) : DialogState

        data class WidgetGuide(
            val platform: HomeWidgetPlatform,
        ) : DialogState

        data class WidgetGuideSteps(
            val platform: HomeWidgetPlatform,
        ) : DialogState

        /** iOS 광고 추적 권한(ATT) 시스템 팝업 직전에 이유를 설명한다. */
        data object AdTrackingGuide : DialogState
    }

    sealed interface Effect {
        data object ShowCreateSnackbar : Effect

        data object ShowDirectCreateGuideSnackbar : Effect

        data object ShowDeleteSnackbar : Effect

        data object ShowAdUnavailableSnackbar : Effect

        data object ShowSlotErrorSnackbar : Effect

        data object ShowPremiumPurchasedSnackbar : Effect

        data object ShowPremiumPendingSnackbar : Effect

        data object ShowPremiumFailedSnackbar : Effect

        data object ShowPremiumRestoredSnackbar : Effect

        data object ShowPremiumNotFoundSnackbar : Effect

        data object ShowPremiumRestoreFailedSnackbar : Effect

        data object ShowDeadlineReminderTestSentSnackbar : Effect

        data object ShowDeadlineReminderTestFailedSnackbar : Effect

        data object ShowCompletionResetSnackbar : Effect

        data object ShowCompletionResetNoChangesSnackbar : Effect

        data object ShowFirstStreakGuideSnackbar : Effect

        data object ShowFirstRoutineCompletionGuideSnackbar : Effect

        data object ShowMainGoalToast : Effect

        data object OpenSupportMail : Effect

        data object RequestInAppReview : Effect

        data class PlayTaskCompletionHaptic(
            val taskCellId: Long,
        ) : Effect
    }

    sealed interface ImageRequest {
        data class Share(
            val ratio: ShareRatio,
        ) : ImageRequest

        data object Save : ImageRequest

        data class Complete(
            val bandalartId: Long,
            val bandalartTitle: String,
            val bandalartProfileEmoji: String,
        ) : ImageRequest
    }

    sealed interface Event : CircuitUiEvent {
        data class SelectBandalart(
            val bandalartId: Long,
        ) : Event

        data object AddBandalart : Event

        data object OpenBandalartCreationOptions : Event

        data object CloseBandalartCreationOptions : Event

        data class CreateBandalartFromTemplate(
            val templateId: BandalartTemplateId,
        ) : Event

        data object ConfirmRewardedCreate : Event

        data object PurchasePremium : Event

        data object RestorePremium : Event

        data object ConfirmAdTrackingGuide : Event

        data class RewardedAdFinished(
            val requestId: Long,
            val result: RewardedAdResult,
        ) : Event

        data object OpenBandalartList : Event

        data object OpenEmoji : Event

        data class OpenCell(
            val cellType: CellType,
            val isMainCellTitleEmpty: Boolean,
            val cellData: BandalartCellEntity,
        ) : Event

        data class ToggleTaskCompletion(
            val cellData: BandalartCellEntity,
        ) : Event

        data object OpenBandalartDeleteDialog : Event

        data object OpenCellDeleteDialog : Event

        data object OpenDropDownMenu : Event

        data object DismissDropDownMenu : Event

        data object DismissBottomSheet : Event

        data object DismissDialog : Event

        data class UpdateCellTitle(
            val title: String,
            val language: Language,
        ) : Event

        data class UpdateDescription(
            val description: String,
        ) : Event

        data class UpdateDueDate(
            val dueDate: String,
        ) : Event

        data class UpdateCompletion(
            val isCompleted: Boolean,
        ) : Event

        data class UpdateEmojiDraft(
            val emoji: String,
        ) : Event

        data class UpdateThemeColor(
            val mainColor: String,
            val subColor: String,
        ) : Event

        data class UpdateDailyResetDraft(
            val enabled: Boolean,
        ) : Event

        data object OpenDatePicker : Event

        data object OpenEmojiPicker : Event

        data object CloseEmojiPicker : Event

        data object SaveCell : Event

        data class UpdateBandalartEmoji(
            val bandalartId: Long,
            val cellId: Long,
            val emoji: String?,
        ) : Event

        data class DeleteBandalart(
            val bandalartId: Long,
        ) : Event

        data class DeleteCell(
            val cellId: Long,
        ) : Event

        data object ConsumeEffect : Event

        data object DismissTaskCompletionTooltip : Event

        data object DismissRoutineSettingsTooltip : Event

        data object OpenRoutineSettings : Event

        data class SetDailyResetEnabled(
            val bandalartId: Long,
            val enabled: Boolean,
        ) : Event

        data object OpenResetCompletionsDialog : Event

        data object ShowWidgetGuideSteps : Event

        data class ConfirmResetCompletions(
            val bandalartId: Long,
        ) : Event

        data object CheckDueDailyResets : Event

        data object OpenSettings : Event

        data object OpenCloudBackup : Event

        data object OpenOnboardingReplay : Event

        data class SelectThemeMode(
            val themeMode: ThemeMode,
        ) : Event

        data class SetLiquidGlassEnabled(
            val enabled: Boolean,
        ) : Event

        data class SetDeadlineReminderEnabled(
            val enabled: Boolean,
        ) : Event

        data class SetDeadlineReminderTime(
            val time: LocalTime,
        ) : Event

        data object ConfirmDeadlineReminderPermission : Event

        data object DeadlineReminderPermissionResult : Event

        data object DeadlineReminderForegrounded : Event

        data object SendDeadlineReminderTestNotification : Event

        data class SetWeeklyReviewReminderEnabled(
            val enabled: Boolean,
        ) : Event

        data object ConfirmWeeklyReviewReminderPermission : Event

        data object OpenWeeklyReview : Event

        data class SelectWeeklyReviewBandalart(
            val bandalartId: Long,
        ) : Event

        data object ContactSupport : Event

        data object OpenShareSheet : Event

        data class RequestShare(
            val ratio: ShareRatio,
        ) : Event

        data object RequestSave : Event

        data object ImageRequestHandled : Event

        data class ImageSaveCompleted(
            val saved: Boolean
        ) : Event

        data class ShareSheetCompleted(
            val completed: Boolean,
        ) : Event

        data class InAppReviewAttempted(
            val launched: Boolean,
        ) : Event

        data class CaptureFinished(
            val imageUri: String,
        ) : Event

        data class CheckForUpdate(
            val versionCode: Int,
        ) : Event

        data object CancelUpdate : Event
    }
}
