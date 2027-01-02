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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.common.Language
import com.nexters.bandalart.core.common.PlatformFeatures
import com.nexters.bandalart.core.common.RewardedAdResult
import com.nexters.bandalart.core.domain.ads.AdTrackingPermission
import com.nexters.bandalart.core.domain.ads.NoOpAdTrackingPermission
import com.nexters.bandalart.core.domain.analytics.NoOpUserActionTracker
import com.nexters.bandalart.core.domain.analytics.UserAction
import com.nexters.bandalart.core.domain.analytics.UserActionTracker
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartEmojiEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartMainCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartSubCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartTaskCellEntity
import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorizationStatus
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationLaunchTarget
import com.nexters.bandalart.core.domain.notification.DeadlineReminderReconciler
import com.nexters.bandalart.core.domain.notification.BufferedDeadlineNotificationLaunchTarget
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineReminderReconciler
import com.nexters.bandalart.core.domain.notification.DeadlineReminderScheduler
import com.nexters.bandalart.core.domain.notification.DeadlineReminderTime
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineReminderScheduler
import com.nexters.bandalart.core.domain.notification.BufferedWeeklyReviewLaunchTarget
import com.nexters.bandalart.core.domain.notification.NoOpWeeklyReviewReminderReconciler
import com.nexters.bandalart.core.domain.notification.WeeklyReviewLaunchTarget
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.WeeklyReviewReminderReconciler
import com.nexters.bandalart.core.domain.policy.shouldRequestInAppReview
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.domain.premium.showsPassiveAds
import com.nexters.bandalart.core.domain.repository.BandalartRepository
import com.nexters.bandalart.core.domain.repository.BandalartSlotRepository
import com.nexters.bandalart.core.domain.repository.InAppReviewRepository
import com.nexters.bandalart.core.domain.repository.InAppUpdateRepository
import com.nexters.bandalart.core.domain.repository.NoOpInAppReviewRepository
import com.nexters.bandalart.core.domain.repository.NoOpPremiumRepository
import com.nexters.bandalart.core.domain.repository.PremiumRepository
import com.nexters.bandalart.core.domain.repository.SettingsRepository
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.core.domain.widget.BandalartWidgetLaunchTarget
import com.nexters.bandalart.core.domain.widget.BufferedBandalartWidgetLaunchTarget
import com.nexters.bandalart.core.domain.widget.HomeWidgetSupport
import com.nexters.bandalart.core.domain.widget.UnsupportedHomeWidgetSupport
import com.nexters.bandalart.core.navigation.CloudBackupScreen
import com.nexters.bandalart.core.navigation.OnboardingReplayScreen
import com.nexters.bandalart.feature.complete.CompleteScreen
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.mapper.toUiModel
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.ShareRatio
import com.nexters.bandalart.feature.home.model.CellType
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.github.aakira.napier.Napier
import kotlin.time.Clock
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal const val HOME_SAVE_IN_APP_REVIEW_DELAY_MILLIS = 1_200L
internal const val HOME_SHARE_IN_APP_REVIEW_DELAY_MILLIS = 600L

@Suppress("LargeClass")
class HomePresenter internal constructor(
    private val navigator: Navigator,
    private val bandalartRepository: BandalartRepository,
    private val bandalartSlotRepository: BandalartSlotRepository,
    private val inAppUpdateRepository: InAppUpdateRepository,
    private val settingsRepository: SettingsRepository,
    private val deadlineNotificationAuthorization: DeadlineNotificationAuthorization =
        NoOpDeadlineNotificationAuthorization,
    private val deadlineReminderReconciler: DeadlineReminderReconciler = NoOpDeadlineReminderReconciler,
    private val deadlineReminderScheduler: DeadlineReminderScheduler = NoOpDeadlineReminderScheduler,
    private val deadlineNotificationLaunchTarget: DeadlineNotificationLaunchTarget =
        BufferedDeadlineNotificationLaunchTarget(),
    private val bandalartWidgetLaunchTarget: BandalartWidgetLaunchTarget =
        BufferedBandalartWidgetLaunchTarget(),
    private val weeklyReviewNotificationAuthorization: WeeklyReviewNotificationAuthorization =
        WeeklyReviewNotificationAuthorization(NoOpDeadlineNotificationAuthorization),
    private val weeklyReviewReminderReconciler: WeeklyReviewReminderReconciler = NoOpWeeklyReviewReminderReconciler,
    private val weeklyReviewLaunchTarget: WeeklyReviewLaunchTarget = BufferedWeeklyReviewLaunchTarget(),
    private val homeWidgetSupport: HomeWidgetSupport = UnsupportedHomeWidgetSupport,
    private val adTrackingPermission: AdTrackingPermission = NoOpAdTrackingPermission,
    private val userActionTracker: UserActionTracker = NoOpUserActionTracker,
    private val platformFeatures: PlatformFeatures = PlatformFeatures(),
    private val inAppReviewRepository: InAppReviewRepository = NoOpInAppReviewRepository,
    private val premiumRepository: PremiumRepository = NoOpPremiumRepository,
    private val currentAppVersion: () -> String = { "" },
    private val nowEpochMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val saveInAppReviewDelayMillis: Long = HOME_SAVE_IN_APP_REVIEW_DELAY_MILLIS,
    private val shareInAppReviewDelayMillis: Long = HOME_SHARE_IN_APP_REVIEW_DELAY_MILLIS,
) : Presenter<HomeScreen.State> {
    @AssistedInject
    constructor(
        @Assisted navigator: Navigator,
        bandalartRepository: BandalartRepository,
        bandalartSlotRepository: BandalartSlotRepository,
        inAppUpdateRepository: InAppUpdateRepository,
        settingsRepository: SettingsRepository,
        deadlineNotificationAuthorization: DeadlineNotificationAuthorization,
        deadlineReminderReconciler: DeadlineReminderReconciler,
        deadlineReminderScheduler: DeadlineReminderScheduler,
        deadlineNotificationLaunchTarget: DeadlineNotificationLaunchTarget,
        bandalartWidgetLaunchTarget: BandalartWidgetLaunchTarget,
        weeklyReviewNotificationAuthorization: WeeklyReviewNotificationAuthorization,
        weeklyReviewReminderReconciler: WeeklyReviewReminderReconciler,
        weeklyReviewLaunchTarget: WeeklyReviewLaunchTarget,
        homeWidgetSupport: HomeWidgetSupport,
        adTrackingPermission: AdTrackingPermission,
        userActionTracker: UserActionTracker,
        platformFeatures: PlatformFeatures,
        inAppReviewRepository: InAppReviewRepository,
        premiumRepository: PremiumRepository,
        appVersionProvider: AppVersionProvider,
    ) : this(
        navigator = navigator,
        bandalartRepository = bandalartRepository,
        bandalartSlotRepository = bandalartSlotRepository,
        inAppUpdateRepository = inAppUpdateRepository,
        settingsRepository = settingsRepository,
        deadlineNotificationAuthorization = deadlineNotificationAuthorization,
        deadlineReminderReconciler = deadlineReminderReconciler,
        deadlineReminderScheduler = deadlineReminderScheduler,
        deadlineNotificationLaunchTarget = deadlineNotificationLaunchTarget,
        bandalartWidgetLaunchTarget = bandalartWidgetLaunchTarget,
        weeklyReviewNotificationAuthorization = weeklyReviewNotificationAuthorization,
        weeklyReviewReminderReconciler = weeklyReviewReminderReconciler,
        weeklyReviewLaunchTarget = weeklyReviewLaunchTarget,
        homeWidgetSupport = homeWidgetSupport,
        adTrackingPermission = adTrackingPermission,
        userActionTracker = userActionTracker,
        platformFeatures = platformFeatures,
        inAppReviewRepository = inAppReviewRepository,
        premiumRepository = premiumRepository,
        currentAppVersion = appVersionProvider::getAppVersion,
    )

    @Composable
    override fun present(): HomeScreen.State {
        var bandalartList by remember { mutableStateOf(persistentListOf<BandalartUiModel>()) }
        var loadedBandalart by remember { mutableStateOf<LoadedBandalart?>(null) }
        val bandalartData = loadedBandalart?.bandalartData
        val bandalartCellData = loadedBandalart?.bandalartCellData
        val isBandalartCompleted = loadedBandalart?.isCompleted ?: false
        var newlyCompletedTargetId by remember { mutableStateOf<Long?>(null) }
        var explicitSelectionTargetId by remember { mutableStateOf<Long?>(null) }
        var isExplicitSelectionTargetPending by remember { mutableStateOf(false) }
        var bandalartListRevision by remember { mutableStateOf(0L) }
        var isCreatingEmptyBandalart by remember { mutableStateOf(false) }
        var pendingInitialCreationPromptBandalartId by remember { mutableStateOf<Long?>(null) }
        val rewardedCreateCoordinator = rememberRetained { RewardedCreateCoordinator() }
        var isUpdatingBandalartEmoji by remember { mutableStateOf(false) }
        var bottomSheet by rememberRetained { mutableStateOf<HomeScreen.BottomSheetState?>(null) }
        var dialog by rememberRetained { mutableStateOf<HomeScreen.DialogState?>(null) }
        var isDropDownMenuOpened by remember { mutableStateOf(false) }
        var imageRequest by remember { mutableStateOf<HomeScreen.ImageRequest?>(null) }
        var updateVersionCode by remember { mutableStateOf<Int?>(null) }
        var rewardedAdRequestId by rememberRetained { mutableStateOf<Long?>(null) }
        var rewardedRecoveryChecked by rememberRetained { mutableStateOf(false) }
        var pendingCreationTemplateId by rememberRetained { mutableStateOf<BandalartTemplateId?>(null) }
        var premiumPrice by rememberRetained { mutableStateOf<String?>(null) }
        var isPremiumRequestInProgress by remember { mutableStateOf(false) }
        var templateRevealBandalartId by remember { mutableStateOf<Long?>(null) }
        var effect by remember { mutableStateOf<HomeScreen.Effect?>(null) }
        var requestedCompletionId by remember { mutableStateOf<Long?>(null) }
        val togglingTaskCellIds = remember { mutableSetOf<Long>() }
        val pendingEffects = remember { ArrayDeque<HomeScreen.Effect>() }
        val themeMode by settingsRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
        val recentEmojis by settingsRepository.recentEmojis.collectAsState(initial = emptyList())
        val deadlineReminderEnabled by settingsRepository.deadlineReminderEnabled.collectAsState(initial = false)
        val deadlineReminderTime by settingsRepository.deadlineReminderTime.collectAsState(
            initial = DeadlineReminderTime.Default,
        )
        val weeklyReviewReminderEnabled by settingsRepository.weeklyReviewReminderEnabled.collectAsState(initial = false)
        val liquidGlassEnabled by settingsRepository.liquidGlassEnabled.collectAsState(initial = true)
        val premiumStatus by premiumRepository.status.collectAsState(initial = PremiumStatus.UNKNOWN)
        val taskCompletionTooltipDismissed by
            settingsRepository.taskCompletionTooltipDismissed.collectAsState(initial = true)
        val routineSettingsTooltipDismissed by
            settingsRepository.routineSettingsTooltipDismissed.collectAsState(initial = true)
        val widgetGuideShown by settingsRepository.widgetGuideShown.collectAsState(initial = true)
        val firstStreakGuideShown by
            settingsRepository.firstStreakGuideShown.collectAsState(initial = true)
        val firstRoutineCompletionGuideShown by
            settingsRepository.firstRoutineCompletionGuideShown.collectAsState(initial = true)
        // 완료 축하 화면에 다녀와도 첫 완료 기록이 남도록 retained로 둔다.
        var isWidgetGuidePending by rememberRetained { mutableStateOf(false) }
        // 공유 요청의 명시적인 성공 callback만 받을 때 사용. foreground 복귀는 성공 증거가 아니다.
        var pendingInAppReviewAfterShare by rememberRetained { mutableStateOf(false) }
        var pendingInAppReviewJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
        // 홈에 처음 들어왔을 때 한 번만 광고 추적 권한과 광고 동의 확인을 시작한다.
        var isAdConsentHandled by rememberRetained { mutableStateOf(false) }
        val deadlineReminderSchedulingHealth by deadlineReminderReconciler.schedulingHealth.collectAsState()
        val pendingDeadlineLaunchId by deadlineNotificationLaunchTarget.pendingBandalartId.collectAsState()
        val pendingWidgetLaunchId by bandalartWidgetLaunchTarget.pendingBandalartId.collectAsState()
        val pendingWeeklyReviewLaunch by weeklyReviewLaunchTarget.pending.collectAsState()
        val completionStreakFlow = remember { bandalartRepository.observeCompletionStreak() }
        val completionStreak by completionStreakFlow.collectAsState(initial = 0)
        var deadlineNotificationAuthorizationStatus by remember {
            mutableStateOf(DeadlineNotificationAuthorizationStatus.UNSUPPORTED)
        }
        var weeklyReviewNotificationAuthorizationStatus by remember {
            mutableStateOf(DeadlineNotificationAuthorizationStatus.UNSUPPORTED)
        }
        var deadlinePermissionRequestId by remember { mutableStateOf<Long?>(null) }
        var nextDeadlinePermissionRequestId by remember { mutableStateOf(0L) }
        // 권한 요청·시스템 설정 이동은 마감일/주간 알림이 함께 쓰므로, 결과를 반영할 대상을 기억한다.
        var permissionRequestReminder by rememberRetained { mutableStateOf(NotificationReminder.DEADLINE) }
        var reminderToEnableAfterSettings by rememberRetained { mutableStateOf<NotificationReminder?>(null) }
        var isTaskCompletionTooltipDismissalRequested by remember { mutableStateOf(false) }
        var isRoutineSettingsTooltipDismissalRequested by remember { mutableStateOf(false) }
        var isFirstStreakGuideRequested by remember { mutableStateOf(false) }
        var isFirstRoutineCompletionGuideRequested by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val recentEmojiSaveJobs = remember { mutableListOf<kotlinx.coroutines.Job>() }
        val selectionLoadGeneration = remember { longArrayOf(0L) }
        val handledCompletionRevision = remember { longArrayOf(-1L) }
        val dailyResetCheckMutex = remember { Mutex() }

        fun recordRecentEmoji(emoji: String) {
            val previousJob = recentEmojiSaveJobs.lastOrNull()
            recentEmojiSaveJobs.clear()
            recentEmojiSaveJobs +=
                scope.launch {
                    previousJob?.join()
                    settingsRepository.addRecentEmoji(emoji)
                }
        }

        fun dismissTaskCompletionTooltip() {
            if (taskCompletionTooltipDismissed || isTaskCompletionTooltipDismissalRequested) return
            isTaskCompletionTooltipDismissalRequested = true
            scope.launch { settingsRepository.dismissTaskCompletionTooltip() }
        }

        fun dismissRoutineSettingsTooltip() {
            if (routineSettingsTooltipDismissed || isRoutineSettingsTooltipDismissalRequested) return
            isRoutineSettingsTooltipDismissalRequested = true
            scope.launch { settingsRepository.dismissRoutineSettingsTooltip() }
        }

        fun requestWidgetGuide() {
            if (widgetGuideShown || isWidgetGuidePending) return
            if (homeWidgetSupport.supportedPlatform() == null) return
            isWidgetGuidePending = true
        }

        fun emitEffect(newEffect: HomeScreen.Effect) {
            if (effect == newEffect || pendingEffects.lastOrNull() == newEffect) return

            if (effect == null) {
                effect = newEffect
            } else {
                pendingEffects.addLast(newEffect)
            }
        }

        fun scheduleInAppReview(delayMillis: Long) {
            pendingInAppReviewJob?.cancel()
            pendingInAppReviewJob =
                scope.launch {
                    if (delayMillis > 0L) delay(delayMillis)
                    if (
                        bottomSheet != null ||
                        dialog != null ||
                        imageRequest != null ||
                        rewardedAdRequestId != null ||
                        deadlinePermissionRequestId != null ||
                        isPremiumRequestInProgress
                    )
                        return@launch
                    if (bandalartData?.hasTitleText != true) return@launch
                    val appVersion = currentAppVersion()
                    val history = inAppReviewRepository.getInAppReviewHistory()
                    if (shouldRequestInAppReview(history, appVersion, nowEpochMillis())) {
                        emitEffect(HomeScreen.Effect.RequestInAppReview)
                    }
                }
        }

        fun handleTaskCompletionGuides(
            isDailyResetEnabled: Boolean,
            previousStreak: Int,
        ) {
            if (previousStreak == 0 && !firstStreakGuideShown && !isFirstStreakGuideRequested) {
                isFirstStreakGuideRequested = true
                emitEffect(HomeScreen.Effect.ShowFirstStreakGuideSnackbar)
                scope.launch { settingsRepository.markFirstStreakGuideShown() }
                return
            }
            if (
                isDailyResetEnabled &&
                !firstRoutineCompletionGuideShown &&
                !isFirstRoutineCompletionGuideRequested
            ) {
                isFirstRoutineCompletionGuideRequested = true
                emitEffect(HomeScreen.Effect.ShowFirstRoutineCompletionGuideSnackbar)
                scope.launch { settingsRepository.markFirstRoutineCompletionGuideShown() }
            }
        }

        fun consumeEffect() {
            effect = pendingEffects.removeFirstOrNull()
        }

        suspend fun readBandalart(
            bandalartId: Long,
            isCompleted: Boolean = false,
        ): LoadedBandalart {
            val loadedBandalartData = bandalartRepository.getBandalart(bandalartId).toUiModel()

            val mainCell = bandalartRepository.getBandalartMainCell(bandalartId)
            val subCells = bandalartRepository.getChildCells(mainCell?.id ?: 0L)
            val children =
                subCells.map { subCell ->
                    val taskCells = bandalartRepository.getChildCells(subCell.id)
                    BandalartCellEntity(
                        id = subCell.id,
                        title = subCell.title,
                        description = subCell.description,
                        dueDate = subCell.dueDate,
                        isCompleted = subCell.isCompleted,
                        parentId = subCell.parentId,
                        children =
                            taskCells.map { taskCell ->
                                BandalartCellEntity(
                                    id = taskCell.id,
                                    title = taskCell.title,
                                    description = taskCell.description,
                                    dueDate = taskCell.dueDate,
                                    isCompleted = taskCell.isCompleted,
                                    parentId = taskCell.parentId,
                                    children = emptyList(),
                                )
                            },
                    )
                }

            val loadedBandalartCellData =
                BandalartCellEntity(
                    id = mainCell?.id ?: 0L,
                    title = mainCell?.title,
                    description = mainCell?.description,
                    dueDate = mainCell?.dueDate,
                    isCompleted = mainCell?.isCompleted ?: false,
                    parentId = mainCell?.parentId,
                    children = children,
                )
            return LoadedBandalart(
                bandalartData = loadedBandalartData,
                bandalartCellData = loadedBandalartCellData,
                isCompleted = isCompleted,
            )
        }

        suspend fun loadBandalart(
            bandalartId: Long,
            isCompleted: Boolean = false,
            canCommit: () -> Boolean = { true },
        ) {
            val refreshedBandalart = readBandalart(bandalartId, isCompleted)
            if (!canCommit()) return
            loadedBandalart = refreshedBandalart
        }

        fun beginSelectionRequest(): Long = ++selectionLoadGeneration[0]

        suspend fun setReminderEnabled(
            reminder: NotificationReminder,
            enabled: Boolean,
        ) {
            when (reminder) {
                NotificationReminder.DEADLINE -> {
                    settingsRepository.setDeadlineReminderEnabled(enabled)
                    deadlineReminderReconciler.reconcileAll()
                }

                NotificationReminder.WEEKLY_REVIEW -> {
                    settingsRepository.setWeeklyReviewReminderEnabled(enabled)
                    weeklyReviewReminderReconciler.reconcile()
                }
            }
            if (enabled) userActionTracker.track(UserAction.EnableReminder(reminder.toUserActionReminder()))
        }

        fun authorizationOf(reminder: NotificationReminder): DeadlineNotificationAuthorization =
            when (reminder) {
                NotificationReminder.DEADLINE -> deadlineNotificationAuthorization
                NotificationReminder.WEEKLY_REVIEW -> weeklyReviewNotificationAuthorization
            }

        // Android는 알림 채널별로 꺼질 수 있어 마감일/주간 회고 권한 상태를 따로 기록한다.
        fun recordAuthorizationStatus(
            reminder: NotificationReminder,
            status: DeadlineNotificationAuthorizationStatus,
        ): DeadlineNotificationAuthorizationStatus {
            when (reminder) {
                NotificationReminder.DEADLINE -> deadlineNotificationAuthorizationStatus = status
                NotificationReminder.WEEKLY_REVIEW -> weeklyReviewNotificationAuthorizationStatus = status
            }
            return status
        }

        suspend fun refreshAuthorizationStatus(reminder: NotificationReminder): DeadlineNotificationAuthorizationStatus =
            recordAuthorizationStatus(reminder, authorizationOf(reminder).getStatus())

        fun DeadlineNotificationAuthorizationStatus.isGranted(): Boolean =
            this == DeadlineNotificationAuthorizationStatus.GRANTED ||
                this == DeadlineNotificationAuthorizationStatus.QUIET

        fun confirmReminderPermission(reminder: NotificationReminder) {
            scope.launch {
                when (refreshAuthorizationStatus(reminder)) {
                    DeadlineNotificationAuthorizationStatus.GRANTED,
                    DeadlineNotificationAuthorizationStatus.QUIET,
                    -> setReminderEnabled(reminder, true)

                    DeadlineNotificationAuthorizationStatus.REQUESTABLE -> {
                        val requestedStatus =
                            recordAuthorizationStatus(reminder, authorizationOf(reminder).requestAuthorization())
                        when (requestedStatus) {
                            DeadlineNotificationAuthorizationStatus.GRANTED,
                            DeadlineNotificationAuthorizationStatus.QUIET,
                            -> setReminderEnabled(reminder, true)

                            DeadlineNotificationAuthorizationStatus.REQUESTABLE -> {
                                permissionRequestReminder = reminder
                                nextDeadlinePermissionRequestId += 1
                                deadlinePermissionRequestId = nextDeadlinePermissionRequestId
                            }

                            DeadlineNotificationAuthorizationStatus.BLOCKED -> setReminderEnabled(reminder, false)

                            DeadlineNotificationAuthorizationStatus.UNSUPPORTED -> Unit
                        }
                    }

                    DeadlineNotificationAuthorizationStatus.BLOCKED -> {
                        reminderToEnableAfterSettings = reminder
                        authorizationOf(reminder).openSettings()
                    }

                    DeadlineNotificationAuthorizationStatus.UNSUPPORTED -> Unit
                }
            }
        }

        suspend fun openWeeklyReview() {
            bottomSheet =
                HomeScreen.BottomSheetState.WeeklyReview(
                    summary = bandalartRepository.getWeeklyReviewSummary(),
                    heatmap = bandalartRepository.getCompletionHeatmap(),
                )
        }

        suspend fun selectBandalart(
            requestGeneration: Long,
            bandalartId: Long,
            isCompleted: Boolean = false,
            persistRecent: Boolean = true,
        ): Boolean {
            if (selectionLoadGeneration[0] != requestGeneration) return false
            if (persistRecent) {
                bandalartRepository.setRecentBandalartId(bandalartId)
            }
            if (selectionLoadGeneration[0] != requestGeneration) return false
            loadBandalart(
                bandalartId = bandalartId,
                isCompleted = isCompleted,
                canCommit = { selectionLoadGeneration[0] == requestGeneration },
            )
            return selectionLoadGeneration[0] == requestGeneration
        }

        suspend fun createInitialBandalart() {
            if (isCreatingEmptyBandalart) return

            isCreatingEmptyBandalart = true
            val selectionRequest = beginSelectionRequest()
            isExplicitSelectionTargetPending = true
            val bandalart = bandalartRepository.createBandalart()
            Snapshot.withMutableSnapshot {
                if (bandalart != null && selectionLoadGeneration[0] == selectionRequest) {
                    explicitSelectionTargetId = bandalart.id
                    pendingInitialCreationPromptBandalartId = bandalart.id
                }
                isExplicitSelectionTargetPending = false
            }
            bandalart?.let {
                bandalartRepository.upsertBandalartId(bandalart.id, bandalart.isCompleted)
            }
        }

        suspend fun applyTemplateToInitialBandalart(
            bandalartId: Long,
            templateId: BandalartTemplateId,
        ) {
            val selectionRequest = beginSelectionRequest()
            isExplicitSelectionTargetPending = true
            val updated = bandalartRepository.applyTemplateToBandalart(bandalartId, templateId)
            Snapshot.withMutableSnapshot {
                if (updated != null && selectionLoadGeneration[0] == selectionRequest) {
                    explicitSelectionTargetId = updated.id
                }
                isExplicitSelectionTargetPending = false
            }
            updated ?: return
            templateRevealBandalartId = updated.id
            userActionTracker.track(UserAction.CreateBandalart(templateId, isRewarded = false))
            bottomSheet = null
            bandalartRepository.upsertBandalartId(updated.id, updated.isCompleted)
            emitEffect(HomeScreen.Effect.ShowCreateSnackbar)
        }

        suspend fun createBandalart(
            templateId: BandalartTemplateId?,
            isRewarded: Boolean,
        ): Boolean {
            val selectionRequest = beginSelectionRequest()
            isExplicitSelectionTargetPending = true
            val bandalart = bandalartRepository.createBandalart(templateId)
            Snapshot.withMutableSnapshot {
                if (bandalart != null && selectionLoadGeneration[0] == selectionRequest) {
                    explicitSelectionTargetId = bandalart.id
                }
                isExplicitSelectionTargetPending = false
            }
            bandalart ?: return false
            templateRevealBandalartId = if (templateId != null) bandalart.id else null
            userActionTracker.track(UserAction.CreateBandalart(templateId, isRewarded))
            bottomSheet = null
            bandalartRepository.upsertBandalartId(bandalart.id, bandalart.isCompleted)
            emitEffect(HomeScreen.Effect.ShowCreateSnackbar)
            return true
        }

        suspend fun requestCreateBandalart(templateId: BandalartTemplateId? = null) {
            if (!rewardedRecoveryChecked) return
            if (!rewardedCreateCoordinator.beginSlotCheck()) return
            pendingCreationTemplateId = templateId
            // 평생권 사용자나 광고 없는 플랫폼은 슬롯 조회를 건너뛰어 maxBandalartSlots가 늘어나지 않게 한다.
            val canCreate =
                if (!platformFeatures.isAdRequiredForExtraSlot || premiumRepository.isPremium()) {
                    true
                } else {
                    val maxSlots =
                        runRewardedOperation {
                            bandalartSlotRepository.getMaxBandalartSlots(bandalartList.size)
                        }.getOrElse { exception ->
                            Napier.e("Failed to resolve bandalart slots", exception, tag = "RewardedAd")
                            rewardedCreateCoordinator.slotCheckFailed()
                            pendingCreationTemplateId = null
                            emitEffect(HomeScreen.Effect.ShowSlotErrorSnackbar)
                            return
                        }
                    bandalartList.size < maxSlots
                }
            if (
                rewardedCreateCoordinator.slotsResolved(
                    canCreate = canCreate,
                    currentCount = bandalartList.size,
                )
            ) {
                var created = false
                try {
                    created = createBandalart(templateId, isRewarded = false)
                } finally {
                    rewardedCreateCoordinator.creationFinished(created, bandalartList.size)
                    pendingCreationTemplateId = null
                }
            } else {
                dialog = HomeScreen.DialogState.RewardedCreate
                userActionTracker.track(UserAction.ShowRewardedCreatePrompt)
            }
        }

        fun confirmRewardedCreate() {
            val requestId = rewardedCreateCoordinator.confirm() ?: return

            userActionTracker.track(UserAction.StartRewardedCreateAd)
            dialog = null
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                withContext(NonCancellable) {
                    runRewardedOperation {
                        bandalartSlotRepository.prepareRewardedCreation(
                            requestId = requestId,
                            currentBandalartCount = bandalartList.size,
                            templateId = pendingCreationTemplateId,
                        )
                    }.onSuccess {
                        rewardedAdRequestId = requestId
                    }.onFailure { exception ->
                        Napier.e("Failed to persist rewarded request", exception, tag = "RewardedAd")
                        rewardedCreateCoordinator.adPreparationFailed(requestId)
                        pendingCreationTemplateId = null
                        emitEffect(HomeScreen.Effect.ShowSlotErrorSnackbar)
                    }
                }
            }
        }

        fun purchasePremium() {
            if (isPremiumRequestInProgress) return
            isPremiumRequestInProgress = true
            // 생성 다이얼로그에서 샀으면 구매가 끝난 뒤 같은 템플릿으로 생성을 이어 간다.
            val isFromRewardedCreate = dialog == HomeScreen.DialogState.RewardedCreate
            val templateId = pendingCreationTemplateId
            if (isFromRewardedCreate) {
                rewardedCreateCoordinator.dismissDialog()
                pendingCreationTemplateId = null
                dialog = null
            }
            scope.launch {
                try {
                    when (premiumRepository.purchase()) {
                        PremiumPurchaseResult.PURCHASED -> {
                            if (isFromRewardedCreate) {
                                requestCreateBandalart(templateId)
                            } else {
                                bottomSheet = null
                                emitEffect(HomeScreen.Effect.ShowPremiumPurchasedSnackbar)
                            }
                        }
                        PremiumPurchaseResult.PENDING -> {
                            bottomSheet = null
                            emitEffect(HomeScreen.Effect.ShowPremiumPendingSnackbar)
                        }
                        PremiumPurchaseResult.CANCELLED -> Unit
                        PremiumPurchaseResult.FAILED -> {
                            bottomSheet = null
                            emitEffect(HomeScreen.Effect.ShowPremiumFailedSnackbar)
                        }
                    }
                } finally {
                    isPremiumRequestInProgress = false
                }
            }
        }

        fun restorePremium() {
            if (isPremiumRequestInProgress) return
            isPremiumRequestInProgress = true
            scope.launch {
                try {
                    when (premiumRepository.restore()) {
                        PremiumStatus.PREMIUM -> {
                            bottomSheet = null
                            emitEffect(HomeScreen.Effect.ShowPremiumRestoredSnackbar)
                        }
                        PremiumStatus.FREE -> {
                            bottomSheet = null
                            emitEffect(HomeScreen.Effect.ShowPremiumNotFoundSnackbar)
                        }
                        PremiumStatus.UNKNOWN -> {
                            bottomSheet = null
                            emitEffect(HomeScreen.Effect.ShowPremiumRestoreFailedSnackbar)
                        }
                    }
                } finally {
                    isPremiumRequestInProgress = false
                }
            }
        }

        fun finishRewardedAd(
            requestId: Long,
            result: RewardedAdResult,
        ) {
            val completion = rewardedCreateCoordinator.adFinished(requestId, result)
            if (completion != RewardedCompletion.IGNORED) {
                userActionTracker.track(UserAction.FinishRewardedCreateAd(result.toUserActionAdResult()))
            }
            when (completion) {
                RewardedCompletion.IGNORED -> Unit
                RewardedCompletion.DISMISSED -> {
                    rewardedAdRequestId = null
                    pendingCreationTemplateId = null
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        withContext(NonCancellable) {
                            bandalartSlotRepository.clearPendingRewardedCreation(requestId)
                        }
                    }
                }
                RewardedCompletion.GRANTED -> {
                    rewardedAdRequestId = null
                    if (result == RewardedAdResult.FAILED) {
                        emitEffect(HomeScreen.Effect.ShowAdUnavailableSnackbar)
                    }
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        var created = false
                        var expectedCount = bandalartList.size + 1
                        try {
                            withContext(NonCancellable) {
                                val pending =
                                    runRewardedOperation {
                                        bandalartSlotRepository.grantRewardedCreation(requestId)
                                    }.onFailure { exception ->
                                        Napier.e("Failed to persist rewarded bandalart slot", exception, tag = "RewardedAd")
                                        emitEffect(HomeScreen.Effect.ShowSlotErrorSnackbar)
                                    }.getOrNull()
                                if (pending != null) {
                                    expectedCount = pending.targetSlots
                                    created =
                                        runRewardedOperation { createBandalart(pending.templateId, isRewarded = true) }
                                            .onFailure { exception ->
                                                Napier.e("Failed to create rewarded bandalart", exception, tag = "RewardedAd")
                                            }.getOrDefault(false)
                                }
                            }
                        } finally {
                            pendingCreationTemplateId = null
                            rewardedCreateCoordinator.grantFinished(
                                wasCreated = created,
                                expectedCount = expectedCount,
                                currentCount = bandalartList.size,
                            )
                        }
                    }
                }
            }
        }

        fun openBandalartList() {
            val currentBandalartId = bandalartData?.id ?: return
            bottomSheet =
                HomeScreen.BottomSheetState.BandalartList(
                    currentBandalartId = currentBandalartId,
                    isCreationOptionsVisible = bandalartList.size <= 1,
                )
        }

        fun openEmoji() {
            val currentBandalart = bandalartData ?: return
            val mainCellId = bandalartCellData?.id ?: return
            bottomSheet =
                HomeScreen.BottomSheetState.Emoji(
                    bandalartId = currentBandalart.id,
                    cellId = mainCellId,
                    currentEmoji = currentBandalart.profileEmoji,
                )
        }

        fun openCell(
            cellType: CellType,
            isMainCellTitleEmpty: Boolean,
            cellData: BandalartCellEntity,
        ) {
            if (cellType != CellType.MAIN && isMainCellTitleEmpty) {
                emitEffect(HomeScreen.Effect.ShowMainGoalToast)
                return
            }

            val currentBandalart = bandalartData ?: return
            bottomSheet =
                HomeScreen.BottomSheetState.Cell(
                    cellType = cellType,
                    initialCellData = cellData,
                    cellData = cellData,
                    initialBandalartData = currentBandalart,
                    bandalartData = currentBandalart,
                )
            val subGoalId =
                when (cellType) {
                    CellType.SUB -> cellData.id
                    CellType.TASK -> cellData.parentId
                    CellType.MAIN -> null
                }
            subGoalId?.takeIf { it > 0L }?.let { recentSubGoalId ->
                scope.launch {
                    bandalartRepository.setRecentSubGoalId(
                        bandalartId = currentBandalart.id,
                        subGoalId = recentSubGoalId,
                    )
                }
            }
        }

        fun updateCellTitle(
            title: String,
            language: Language,
        ) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            val maxLength =
                when (language) {
                    Language.KOREAN,
                    Language.JAPANESE,
                    Language.CHINESE_TRADITIONAL,
                    Language.CHINESE_SIMPLIFIED,
                    -> 15
                    Language.ENGLISH,
                    Language.SPANISH,
                    Language.GERMAN,
                    Language.FRENCH,
                    -> 24
                }
            val validatedTitle =
                title.takeIf { it.length <= maxLength } ?: currentSheet.cellData.title.orEmpty()
            bottomSheet =
                currentSheet.copy(
                    cellData = currentSheet.cellData.copy(title = validatedTitle),
                )
        }

        fun updateDescription(description: String) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            val validatedDescription =
                description.takeIf { it.length <= MAX_DESCRIPTION_LENGTH }
                    ?: currentSheet.cellData.description
            bottomSheet =
                currentSheet.copy(
                    cellData = currentSheet.cellData.copy(description = validatedDescription),
                )
        }

        fun updateDueDate(dueDate: String) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            bottomSheet =
                currentSheet.copy(
                    cellData = currentSheet.cellData.copy(dueDate = dueDate),
                    isDatePickerOpened = false,
                )
        }

        fun updateCompletion(isCompleted: Boolean) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            bottomSheet =
                currentSheet.copy(
                    cellData = currentSheet.cellData.copy(isCompleted = isCompleted),
                )
        }

        fun updateEmojiDraft(emoji: String): Boolean {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return false
            bottomSheet =
                currentSheet.copy(
                    bandalartData = currentSheet.bandalartData.copy(profileEmoji = emoji),
                    isEmojiPickerOpened = false,
                )
            return true
        }

        fun updateThemeColor(
            mainColor: String,
            subColor: String,
        ) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            bottomSheet =
                currentSheet.copy(
                    bandalartData =
                        currentSheet.bandalartData.copy(
                            mainColor = mainColor,
                            subColor = subColor,
                        ),
                )
        }

        fun updateDailyResetDraft(enabled: Boolean) {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            bottomSheet =
                currentSheet.copy(
                    bandalartData = currentSheet.bandalartData.copy(dailyResetEnabled = enabled),
                )
        }

        suspend fun saveCell() {
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell ?: return
            val currentBandalart = currentSheet.bandalartData
            val currentCell = currentSheet.cellData
            val title = currentCell.title?.trim()
            val dueDate = currentCell.dueDate?.ifEmpty { null }
            val previousStreak = completionStreak

            when (currentSheet.cellType) {
                CellType.MAIN -> {
                    bandalartRepository.updateBandalartMainCell(
                        bandalartId = currentBandalart.id,
                        cellId = currentCell.id,
                        updateBandalartMainCellEntity =
                            UpdateBandalartMainCellEntity(
                                title = title,
                                description = currentCell.description,
                                dueDate = dueDate,
                                profileEmoji = currentBandalart.profileEmoji,
                                mainColor = currentBandalart.mainColor,
                                subColor = currentBandalart.subColor,
                            ),
                    )
                    if (currentBandalart.dailyResetEnabled != currentSheet.initialBandalartData.dailyResetEnabled) {
                        bandalartRepository.setDailyResetEnabled(
                            bandalartId = currentBandalart.id,
                            enabled = currentBandalart.dailyResetEnabled,
                        )
                    }
                }

                CellType.SUB ->
                    bandalartRepository.updateBandalartSubCell(
                        bandalartId = currentBandalart.id,
                        cellId = currentCell.id,
                        updateBandalartSubCellEntity =
                            UpdateBandalartSubCellEntity(
                                title = title,
                                description = currentCell.description,
                                dueDate = dueDate,
                            ),
                    )

                CellType.TASK ->
                    bandalartRepository.updateBandalartTaskCell(
                        bandalartId = currentBandalart.id,
                        cellId = currentCell.id,
                        updateBandalartTaskCellEntity =
                            UpdateBandalartTaskCellEntity(
                                title = title,
                                description = currentCell.description,
                                dueDate = dueDate,
                                isCompleted = currentCell.isCompleted,
                            ),
                    )
            }
            if (
                currentSheet.cellType == CellType.TASK &&
                !currentSheet.initialCellData.isCompleted &&
                currentCell.isCompleted
            ) {
                userActionTracker.track(UserAction.CompleteTask(UserAction.TaskSource.CELL_SHEET))
                requestWidgetGuide()
                handleTaskCompletionGuides(
                    isDailyResetEnabled = currentBandalart.dailyResetEnabled,
                    previousStreak = previousStreak,
                )
            }
            bottomSheet = null
        }

        suspend fun toggleTaskCompletion(requestedCell: BandalartCellEntity) {
            val currentBandalart = bandalartData ?: return
            val currentCell = bandalartCellData?.findTaskCell(requestedCell.id) ?: return
            if (currentCell.title.isNullOrBlank()) return
            dismissTaskCompletionTooltip()
            if (!togglingTaskCellIds.add(currentCell.id)) return
            val updatedCompletion = !currentCell.isCompleted
            val previousStreak = completionStreak

            try {
                runCatching {
                    bandalartRepository.updateBandalartTaskCell(
                        bandalartId = currentBandalart.id,
                        cellId = currentCell.id,
                        updateBandalartTaskCellEntity =
                            UpdateBandalartTaskCellEntity(
                                title = currentCell.title,
                                description = currentCell.description,
                                dueDate = currentCell.dueDate,
                                isCompleted = updatedCompletion,
                            ),
                    )
                    if (updatedCompletion) {
                        userActionTracker.track(UserAction.CompleteTask(UserAction.TaskSource.TABLE))
                    }
                    val activeBandalart = loadedBandalart
                    if (activeBandalart?.bandalartData?.id != currentBandalart.id) {
                        return@runCatching null
                    }
                    readBandalart(
                        bandalartId = currentBandalart.id,
                        isCompleted = activeBandalart.isCompleted,
                    )
                }.onSuccess { refreshedBandalart ->
                    if (
                        refreshedBandalart != null &&
                        loadedBandalart?.bandalartData?.id == currentBandalart.id
                    ) {
                        val refreshedCell = refreshedBandalart.bandalartCellData.findTaskCell(currentCell.id)
                        loadedBandalart = refreshedBandalart
                        if (
                            refreshedCell != null &&
                            !refreshedCell.title.isNullOrBlank() &&
                            refreshedCell.isCompleted == updatedCompletion
                        ) {
                            emitEffect(HomeScreen.Effect.PlayTaskCompletionHaptic(currentCell.id))
                            if (updatedCompletion) {
                                requestWidgetGuide()
                                handleTaskCompletionGuides(
                                    isDailyResetEnabled = refreshedBandalart.bandalartData.dailyResetEnabled,
                                    previousStreak = previousStreak,
                                )
                            }
                        }
                    }
                }.onFailure { exception ->
                    if (exception is CancellationException) throw exception
                    Napier.e("Failed to toggle task cell completion", exception, tag = "HomePresenter")
                }
            } finally {
                togglingTaskCellIds.remove(currentCell.id)
            }
        }

        suspend fun updateBandalartEmoji(
            bandalartId: Long,
            cellId: Long,
            emoji: String?,
        ) {
            bandalartRepository.updateBandalartEmoji(
                bandalartId = bandalartId,
                cellId = cellId,
                updateBandalartEmojiEntity = UpdateBandalartEmojiEntity(profileEmoji = emoji),
            )
        }

        suspend fun setDailyResetEnabled(
            bandalartId: Long,
            enabled: Boolean,
        ) {
            bandalartRepository.setDailyResetEnabled(bandalartId, enabled)
            loadedBandalart =
                loadedBandalart?.let { current ->
                    if (current.bandalartData.id == bandalartId) {
                        current.copy(
                            bandalartData = current.bandalartData.copy(dailyResetEnabled = enabled),
                        )
                    } else {
                        current
                    }
                }
            val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.RoutineSettings
            if (currentSheet?.bandalartId == bandalartId) {
                bottomSheet = currentSheet.copy(dailyResetEnabled = enabled)
            }
        }

        suspend fun resetCompletionsNow(bandalartId: Long) {
            val changed =
                runCatching { bandalartRepository.resetCompletionsNow(bandalartId) }
                    .onFailure { exception ->
                        if (exception is CancellationException) throw exception
                        Napier.e("Failed to reset Bandalart completions", exception, tag = "HomePresenter")
                    }.getOrNull() ?: return

            if (changed && loadedBandalart?.bandalartData?.id == bandalartId) {
                val selectionGeneration = selectionLoadGeneration[0]
                loadBandalart(
                    bandalartId = bandalartId,
                    canCommit = {
                        selectionLoadGeneration[0] == selectionGeneration &&
                            loadedBandalart?.bandalartData?.id == bandalartId
                    },
                )
            }
            dialog = null
            bottomSheet = null
            emitEffect(
                if (changed) {
                    HomeScreen.Effect.ShowCompletionResetSnackbar
                } else {
                    HomeScreen.Effect.ShowCompletionResetNoChangesSnackbar
                },
            )
        }

        suspend fun checkDueDailyResets() {
            dailyResetCheckMutex.withLock {
                val resetIds =
                    runCatching { bandalartRepository.applyDueDailyResets() }
                        .onFailure { exception ->
                            if (exception is CancellationException) throw exception
                            Napier.e("Failed to apply due daily resets", exception, tag = "HomePresenter")
                        }.getOrNull() ?: return@withLock
                val currentBandalartId = loadedBandalart?.bandalartData?.id
                if (currentBandalartId != null && currentBandalartId in resetIds) {
                    val selectionGeneration = selectionLoadGeneration[0]
                    loadBandalart(
                        bandalartId = currentBandalartId,
                        canCommit = {
                            selectionLoadGeneration[0] == selectionGeneration &&
                                loadedBandalart?.bandalartData?.id == currentBandalartId
                        },
                    )
                }
            }
        }

        suspend fun deleteBandalart(bandalartId: Long) {
            bandalartRepository.deleteBandalart(bandalartId)
            bandalartRepository.deleteCompletedBandalartId(bandalartId)
            dialog = null
            bottomSheet = null
            isDropDownMenuOpened = false
            emitEffect(HomeScreen.Effect.ShowDeleteSnackbar)
        }

        suspend fun deleteCell(cellId: Long) {
            bandalartRepository.deleteBandalartCell(cellId)
            dialog = null
            bottomSheet = null
        }

        LaunchedEffect(Unit) {
            premiumPrice = premiumRepository.productPrice()
        }

        LaunchedEffect(Unit) {
            bandalartRepository.getBandalartList().collect { entities ->
                val currentList = entities.map { it.toUiModel() }
                val previousList = bandalartRepository.getPrevBandalartList()
                val completedTargetId =
                    currentList
                        .filter { bandalart ->
                            val previous = previousList.find { it.first == bandalart.id }
                            previous != null && !previous.second && bandalart.isCompleted
                        }.firstOrNull()
                        ?.id
                val pendingRewardedCreation =
                    runRewardedOperation { bandalartSlotRepository.getPendingRewardedCreation() }
                        .onFailure { exception ->
                            Napier.e("Failed to recover rewarded creation", exception, tag = "RewardedAd")
                        }.getOrNull()
                if (pendingRewardedCreation?.isGranted == true) {
                    if (currentList.size >= pendingRewardedCreation.targetSlots) {
                        runRewardedOperation {
                            bandalartSlotRepository.clearPendingRewardedCreation(
                                pendingRewardedCreation.requestId,
                            )
                        }.onFailure { exception ->
                            Napier.e("Failed to clear rewarded recovery", exception, tag = "RewardedAd")
                        }
                        rewardedCreateCoordinator.creationObserved(currentList.size)
                    } else if (
                        rewardedCreateCoordinator.beginPendingRecovery(
                            pendingRewardedCreation.targetSlots,
                        )
                    ) {
                        var created = false
                        try {
                            created =
                                runRewardedOperation {
                                    createBandalart(pendingRewardedCreation.templateId, isRewarded = true)
                                }.onFailure { exception ->
                                    Napier.e("Failed to recover rewarded bandalart", exception, tag = "RewardedAd")
                                }.getOrDefault(false)
                        } finally {
                            rewardedCreateCoordinator.grantFinished(
                                wasCreated = created,
                                expectedCount = pendingRewardedCreation.targetSlots,
                                currentCount = currentList.size,
                            )
                        }
                    }
                } else {
                    rewardedCreateCoordinator.creationObserved(currentList.size)
                }
                rewardedRecoveryChecked = true

                if (completedTargetId == null) {
                    currentList.forEach { bandalart ->
                        bandalartRepository.upsertBandalartId(
                            bandalartId = bandalart.id,
                            isCompleted = bandalart.isCompleted,
                        )
                    }
                }

                if (currentList.isEmpty()) {
                    createInitialBandalart()
                    return@collect
                }

                isCreatingEmptyBandalart = false
                Snapshot.withMutableSnapshot {
                    newlyCompletedTargetId = completedTargetId
                    bandalartList = currentList.toPersistentList()
                    bandalartListRevision += 1
                }
            }
        }

        LaunchedEffect(
            pendingDeadlineLaunchId,
            pendingWidgetLaunchId,
            isExplicitSelectionTargetPending,
            explicitSelectionTargetId,
            bandalartListRevision,
        ) {
            if (bandalartList.isEmpty()) return@LaunchedEffect
            val targetId = pendingDeadlineLaunchId
            if (targetId != null) {
                val selectionRequest = beginSelectionRequest()
                explicitSelectionTargetId = null
                isExplicitSelectionTargetPending = false
                pendingInitialCreationPromptBandalartId = null
                if (bandalartList.none { it.id == targetId }) {
                    deadlineNotificationLaunchTarget.acknowledge(targetId)
                    return@LaunchedEffect
                }
                val committed = selectBandalart(selectionRequest, targetId)
                if (!committed) return@LaunchedEffect
                handledCompletionRevision[0] = bandalartListRevision
                bottomSheet = null
                deadlineNotificationLaunchTarget.acknowledge(targetId)
                return@LaunchedEffect
            }
            val widgetTargetId = pendingWidgetLaunchId
            if (widgetTargetId != null) {
                val selectionRequest = beginSelectionRequest()
                explicitSelectionTargetId = null
                isExplicitSelectionTargetPending = false
                pendingInitialCreationPromptBandalartId = null
                if (bandalartList.none { it.id == widgetTargetId }) {
                    bandalartWidgetLaunchTarget.acknowledge(widgetTargetId)
                    return@LaunchedEffect
                }
                val committed = selectBandalart(selectionRequest, widgetTargetId)
                if (!committed) return@LaunchedEffect
                handledCompletionRevision[0] = bandalartListRevision
                bottomSheet = null
                bandalartWidgetLaunchTarget.acknowledge(widgetTargetId)
                return@LaunchedEffect
            }
            if (isExplicitSelectionTargetPending) return@LaunchedEffect
            val explicitTargetId = explicitSelectionTargetId
            if (explicitTargetId != null) {
                val selectionRequest = beginSelectionRequest()
                val committed = selectBandalart(selectionRequest, explicitTargetId)
                if (committed) {
                    explicitSelectionTargetId = null
                    if (pendingInitialCreationPromptBandalartId == explicitTargetId) {
                        pendingInitialCreationPromptBandalartId = null
                        bottomSheet =
                            HomeScreen.BottomSheetState.BandalartList(
                                currentBandalartId = explicitTargetId,
                                isCreationOptionsVisible = true,
                                replaceTargetBandalartId = explicitTargetId,
                            )
                    } else {
                        bottomSheet = null
                    }
                }
                return@LaunchedEffect
            }
            val selectionRequest = beginSelectionRequest()
            val completedTargetId =
                newlyCompletedTargetId?.takeIf { completedId ->
                    handledCompletionRevision[0] != bandalartListRevision &&
                        bandalartList.any { it.id == completedId }
                }
            val currentBandalartId = bandalartData?.id
            val currentSelectionId =
                currentBandalartId?.takeIf { currentId -> bandalartList.any { it.id == currentId } }
            val recentBandalartId = bandalartRepository.getRecentBandalartId()
            val selectedId =
                completedTargetId ?: currentSelectionId ?: recentBandalartId.takeIf { recentId ->
                    bandalartList.any { it.id == recentId }
                } ?: bandalartList.first().id
            selectBandalart(
                requestGeneration = selectionRequest,
                bandalartId = selectedId,
                isCompleted = selectedId == completedTargetId,
                persistRecent = selectedId != currentSelectionId,
            )
            if (selectedId == completedTargetId) {
                handledCompletionRevision[0] = bandalartListRevision
            }
        }

        LaunchedEffect(pendingWeeklyReviewLaunch) {
            if (!pendingWeeklyReviewLaunch) return@LaunchedEffect
            openWeeklyReview()
            weeklyReviewLaunchTarget.acknowledge()
        }

        // ATT를 아직 묻지 않았으면 시스템 팝업 전에 반다라트 설명 다이얼로그를 띄우고,
        // 이미 답했으면 바로 광고 동의 확인을 시작한다. 다른 시트나 다이얼로그가 떠 있으면 기다린다.
        val canStartAdConsent =
            !isAdConsentHandled &&
                premiumStatus.showsPassiveAds &&
                bottomSheet == null &&
                dialog == null &&
                imageRequest == null &&
                rewardedAdRequestId == null
        LaunchedEffect(canStartAdConsent) {
            if (!canStartAdConsent) return@LaunchedEffect
            isAdConsentHandled = true
            if (adTrackingPermission.isRequestNeeded()) {
                dialog = HomeScreen.DialogState.AdTrackingGuide
            } else {
                adTrackingPermission.startAdConsent()
            }
        }

        LaunchedEffect(premiumStatus) {
            if (!premiumStatus.showsPassiveAds && dialog == HomeScreen.DialogState.AdTrackingGuide) {
                dialog = null
                isAdConsentHandled = false
            }
        }

        // 첫 할 일 완료 뒤 홈에 아무것도 떠 있지 않을 때 한 번만 위젯 안내를 띄운다.
        // 반다라트 완료 축하(isBandalartCompleted, imageRequest)와 완료된 표 위에서는 기다린다.
        val canShowWidgetGuide =
            isWidgetGuidePending &&
                !widgetGuideShown &&
                bottomSheet == null &&
                dialog == null &&
                imageRequest == null &&
                rewardedAdRequestId == null &&
                !isBandalartCompleted &&
                bandalartData?.isCompleted != true
        LaunchedEffect(canShowWidgetGuide) {
            if (!canShowWidgetGuide) return@LaunchedEffect
            isWidgetGuidePending = false
            val platform = homeWidgetSupport.supportedPlatform() ?: return@LaunchedEffect
            dialog = HomeScreen.DialogState.WidgetGuide(platform)
            // dialog가 바뀌면 이 effect가 취소되므로 저장은 presenter scope에서 끝까지 진행한다.
            scope.launch { settingsRepository.markWidgetGuideShown() }
        }

        LaunchedEffect(isBandalartCompleted, bandalartData?.id) {
            val completedBandalart = bandalartData
            if (
                isBandalartCompleted &&
                completedBandalart != null &&
                completedBandalart.titleText.isNotEmpty() &&
                requestedCompletionId != completedBandalart.id
            ) {
                requestedCompletionId = completedBandalart.id
                imageRequest =
                    HomeScreen.ImageRequest.Complete(
                        bandalartId = completedBandalart.id,
                        bandalartTitle = completedBandalart.titleText,
                        bandalartProfileEmoji = completedBandalart.profileEmoji.orEmpty(),
                    )
            }
        }

        return HomeScreen.State(
            bandalartList = bandalartList,
            bandalartData = bandalartData,
            bandalartCellData = bandalartCellData,
            isBandalartCompleted = isBandalartCompleted,
            bottomSheet = bottomSheet,
            dialog = dialog,
            isDropDownMenuOpened = isDropDownMenuOpened,
            imageRequest = imageRequest,
            updateVersionCode = updateVersionCode,
            themeMode = themeMode,
            recentEmojis = recentEmojis.toPersistentList(),
            rewardedAdRequestId = rewardedAdRequestId,
            deadlineReminderEnabled = deadlineReminderEnabled,
            deadlineReminderTime = deadlineReminderTime,
            deadlineNotificationAuthorizationStatus = deadlineNotificationAuthorizationStatus,
            deadlineReminderSchedulingHealth = deadlineReminderSchedulingHealth,
            deadlinePermissionRequestId = deadlinePermissionRequestId,
            weeklyReviewReminderEnabled = weeklyReviewReminderEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            premiumStatus = premiumStatus,
            premiumPrice = premiumPrice,
            weeklyReviewNotificationAuthorizationStatus = weeklyReviewNotificationAuthorizationStatus,
            showRoutineSettingsTooltip =
                !routineSettingsTooltipDismissed &&
                    !isRoutineSettingsTooltipDismissalRequested &&
                    bandalartData != null &&
                    bandalartCellData != null &&
                    bottomSheet == null &&
                    dialog == null &&
                    !isDropDownMenuOpened &&
                    imageRequest == null &&
                    rewardedAdRequestId == null,
            showTaskCompletionTooltip =
                (routineSettingsTooltipDismissed || isRoutineSettingsTooltipDismissalRequested) &&
                    !taskCompletionTooltipDismissed &&
                    !isTaskCompletionTooltipDismissalRequested &&
                    bandalartData != null &&
                    bandalartCellData != null &&
                    bottomSheet == null &&
                    dialog == null &&
                    !isDropDownMenuOpened &&
                    imageRequest == null &&
                    rewardedAdRequestId == null,
            completionStreak = completionStreak,
            templateRevealBandalartId = templateRevealBandalartId,
            effect = effect,
        ) { event ->
            when (event) {
                is HomeScreen.Event.SelectBandalart -> {
                    beginSelectionRequest()
                    explicitSelectionTargetId = event.bandalartId
                }

                HomeScreen.Event.AddBandalart -> {
                    val replaceTargetId =
                        (bottomSheet as? HomeScreen.BottomSheetState.BandalartList)?.replaceTargetBandalartId
                    if (replaceTargetId != null) {
                        bottomSheet = null
                        userActionTracker.track(UserAction.CreateBandalart(templateId = null, isRewarded = false))
                        emitEffect(HomeScreen.Effect.ShowDirectCreateGuideSnackbar)
                    } else {
                        scope.launch { requestCreateBandalart() }
                    }
                }
                HomeScreen.Event.OpenBandalartCreationOptions -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.BandalartList
                    currentSheet?.let { bottomSheet = it.copy(isCreationOptionsVisible = true) }
                }
                HomeScreen.Event.CloseBandalartCreationOptions -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.BandalartList
                    currentSheet?.let { bottomSheet = it.copy(isCreationOptionsVisible = false) }
                }
                is HomeScreen.Event.CreateBandalartFromTemplate -> {
                    val replaceTargetId =
                        (bottomSheet as? HomeScreen.BottomSheetState.BandalartList)?.replaceTargetBandalartId
                    if (replaceTargetId != null) {
                        scope.launch { applyTemplateToInitialBandalart(replaceTargetId, event.templateId) }
                    } else {
                        scope.launch { requestCreateBandalart(event.templateId) }
                    }
                }
                HomeScreen.Event.ConfirmRewardedCreate -> confirmRewardedCreate()
                HomeScreen.Event.PurchasePremium -> purchasePremium()
                HomeScreen.Event.RestorePremium -> restorePremium()
                is HomeScreen.Event.RewardedAdFinished -> {
                    finishRewardedAd(event.requestId, event.result)
                }
                HomeScreen.Event.OpenBandalartList -> openBandalartList()
                HomeScreen.Event.OpenSettings -> {
                    bottomSheet = HomeScreen.BottomSheetState.Settings
                    scope.launch {
                        refreshAuthorizationStatus(NotificationReminder.DEADLINE)
                        refreshAuthorizationStatus(NotificationReminder.WEEKLY_REVIEW)
                        if (premiumPrice == null) {
                            premiumPrice = premiumRepository.productPrice()
                        }
                    }
                }
                HomeScreen.Event.OpenCloudBackup -> {
                    bottomSheet = null
                    navigator.goTo(CloudBackupScreen(entryPoint = CloudBackupScreen.EntryPoint.SETTINGS))
                }
                HomeScreen.Event.OpenOnboardingReplay -> {
                    bottomSheet = null
                    navigator.goTo(OnboardingReplayScreen)
                }
                HomeScreen.Event.OpenEmoji -> {
                    if (!isUpdatingBandalartEmoji) openEmoji()
                }
                is HomeScreen.Event.OpenCell ->
                    openCell(
                        cellType = event.cellType,
                        isMainCellTitleEmpty = event.isMainCellTitleEmpty,
                        cellData = event.cellData,
                    )

                HomeScreen.Event.ShowWidgetGuideSteps -> {
                    val currentDialog = dialog as? HomeScreen.DialogState.WidgetGuide
                    if (currentDialog != null) {
                        dialog = HomeScreen.DialogState.WidgetGuideSteps(currentDialog.platform)
                    }
                }

                is HomeScreen.Event.ToggleTaskCompletion -> {
                    scope.launch { toggleTaskCompletion(event.cellData) }
                }

                HomeScreen.Event.OpenBandalartDeleteDialog -> {
                    dialog = HomeScreen.DialogState.BandalartDelete
                }

                HomeScreen.Event.OpenCellDeleteDialog -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell
                    currentSheet?.let { sheet ->
                        dialog =
                            HomeScreen.DialogState.CellDelete(
                                cellId = sheet.cellData.id,
                                cellType = sheet.cellType,
                                cellTitle = sheet.cellData.title,
                            )
                    }
                }

                HomeScreen.Event.OpenDropDownMenu -> {
                    isDropDownMenuOpened = true
                    dismissRoutineSettingsTooltip()
                }
                HomeScreen.Event.DismissDropDownMenu -> isDropDownMenuOpened = false
                HomeScreen.Event.DismissBottomSheet -> bottomSheet = null
                HomeScreen.Event.ConfirmAdTrackingGuide -> {
                    dialog = null
                    if (premiumStatus.showsPassiveAds) {
                        scope.launch {
                            adTrackingPermission.request()
                            adTrackingPermission.startAdConsent()
                        }
                    } else {
                        isAdConsentHandled = false
                    }
                }
                HomeScreen.Event.DismissDialog -> {
                    if (dialog == HomeScreen.DialogState.RewardedCreate) {
                        rewardedCreateCoordinator.dismissDialog()
                        pendingCreationTemplateId = null
                    }
                    dialog = null
                }
                is HomeScreen.Event.UpdateCellTitle ->
                    updateCellTitle(
                        title = event.title,
                        language = event.language,
                    )

                is HomeScreen.Event.UpdateDescription -> updateDescription(event.description)
                is HomeScreen.Event.UpdateDueDate -> updateDueDate(event.dueDate)
                is HomeScreen.Event.UpdateCompletion -> updateCompletion(event.isCompleted)
                is HomeScreen.Event.UpdateEmojiDraft -> {
                    if (updateEmojiDraft(event.emoji)) {
                        recordRecentEmoji(event.emoji)
                    }
                }
                is HomeScreen.Event.UpdateThemeColor ->
                    updateThemeColor(
                        mainColor = event.mainColor,
                        subColor = event.subColor,
                    )

                is HomeScreen.Event.UpdateDailyResetDraft ->
                    updateDailyResetDraft(event.enabled)

                HomeScreen.Event.OpenDatePicker -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell
                    currentSheet?.let { bottomSheet = it.copy(isDatePickerOpened = true) }
                }

                HomeScreen.Event.OpenEmojiPicker -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell
                    currentSheet?.let { bottomSheet = it.copy(isEmojiPickerOpened = true) }
                }

                HomeScreen.Event.CloseEmojiPicker -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.Cell
                    currentSheet?.let { bottomSheet = it.copy(isEmojiPickerOpened = false) }
                }

                HomeScreen.Event.SaveCell -> scope.launch { saveCell() }
                is HomeScreen.Event.UpdateBandalartEmoji -> {
                    if (
                        !isUpdatingBandalartEmoji &&
                        bottomSheet is HomeScreen.BottomSheetState.Emoji
                    ) {
                        isUpdatingBandalartEmoji = true
                        bottomSheet = null
                        event.emoji?.let(::recordRecentEmoji)
                        scope.launch {
                            try {
                                updateBandalartEmoji(
                                    bandalartId = event.bandalartId,
                                    cellId = event.cellId,
                                    emoji = event.emoji,
                                )
                            } finally {
                                isUpdatingBandalartEmoji = false
                            }
                        }
                    }
                }

                is HomeScreen.Event.DeleteBandalart -> {
                    scope.launch { deleteBandalart(event.bandalartId) }
                }

                is HomeScreen.Event.DeleteCell -> scope.launch { deleteCell(event.cellId) }
                HomeScreen.Event.ConsumeEffect -> consumeEffect()
                HomeScreen.Event.DismissTaskCompletionTooltip -> {
                    dismissTaskCompletionTooltip()
                }
                HomeScreen.Event.DismissRoutineSettingsTooltip -> {
                    dismissRoutineSettingsTooltip()
                }
                HomeScreen.Event.OpenRoutineSettings -> {
                    dismissRoutineSettingsTooltip()
                    val currentBandalart = bandalartData
                    if (currentBandalart != null) {
                        isDropDownMenuOpened = false
                        bottomSheet =
                            HomeScreen.BottomSheetState.RoutineSettings(
                                bandalartId = currentBandalart.id,
                                bandalartTitle = currentBandalart.titleText,
                                dailyResetEnabled = currentBandalart.dailyResetEnabled,
                                hasCompletedCells = currentBandalart.completionRatio > 0,
                            )
                    }
                }
                is HomeScreen.Event.SetDailyResetEnabled -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.RoutineSettings
                    if (currentSheet?.bandalartId == event.bandalartId) {
                        scope.launch {
                            setDailyResetEnabled(
                                bandalartId = event.bandalartId,
                                enabled = event.enabled,
                            )
                        }
                    }
                }
                HomeScreen.Event.OpenResetCompletionsDialog -> {
                    val currentSheet = bottomSheet as? HomeScreen.BottomSheetState.RoutineSettings
                    if (currentSheet?.hasCompletedCells == true) {
                        dialog =
                            HomeScreen.DialogState.ResetCompletions(
                                bandalartId = currentSheet.bandalartId,
                                bandalartTitle = currentSheet.bandalartTitle,
                            )
                    }
                }
                is HomeScreen.Event.ConfirmResetCompletions -> {
                    val currentDialog = dialog as? HomeScreen.DialogState.ResetCompletions
                    if (currentDialog?.bandalartId == event.bandalartId) {
                        scope.launch { resetCompletionsNow(event.bandalartId) }
                    }
                }
                HomeScreen.Event.CheckDueDailyResets -> {
                    scope.launch { checkDueDailyResets() }
                }
                is HomeScreen.Event.SelectThemeMode -> {
                    scope.launch { settingsRepository.setThemeMode(event.themeMode) }
                }
                is HomeScreen.Event.SetLiquidGlassEnabled -> {
                    scope.launch { settingsRepository.setLiquidGlassEnabled(event.enabled) }
                }

                is HomeScreen.Event.SetDeadlineReminderEnabled -> {
                    if (!event.enabled) {
                        scope.launch {
                            settingsRepository.setDeadlineReminderEnabled(false)
                            deadlineReminderReconciler.reconcileAll()
                        }
                    }
                }

                is HomeScreen.Event.SetDeadlineReminderTime -> {
                    scope.launch {
                        settingsRepository.setDeadlineReminderTime(event.time)
                        deadlineReminderReconciler.reconcileAll()
                    }
                }

                HomeScreen.Event.ConfirmDeadlineReminderPermission ->
                    confirmReminderPermission(NotificationReminder.DEADLINE)

                HomeScreen.Event.DeadlineReminderPermissionResult -> {
                    deadlinePermissionRequestId = null
                    scope.launch {
                        val reminder = permissionRequestReminder
                        setReminderEnabled(reminder, refreshAuthorizationStatus(reminder).isGranted())
                    }
                }

                HomeScreen.Event.DeadlineReminderForegrounded -> {
                    scope.launch {
                        val isDeadlineGranted = refreshAuthorizationStatus(NotificationReminder.DEADLINE).isGranted()
                        val isWeeklyReviewGranted =
                            refreshAuthorizationStatus(NotificationReminder.WEEKLY_REVIEW).isGranted()
                        val reminderToEnable = reminderToEnableAfterSettings
                        reminderToEnableAfterSettings = null
                        when (reminderToEnable) {
                            NotificationReminder.DEADLINE ->
                                if (isDeadlineGranted) {
                                    settingsRepository.setDeadlineReminderEnabled(true)
                                    userActionTracker.track(UserAction.EnableReminder(UserAction.Reminder.DEADLINE))
                                }
                            NotificationReminder.WEEKLY_REVIEW ->
                                if (isWeeklyReviewGranted) {
                                    settingsRepository.setWeeklyReviewReminderEnabled(true)
                                    userActionTracker.track(UserAction.EnableReminder(UserAction.Reminder.WEEKLY_REVIEW))
                                }
                            null -> Unit
                        }
                        deadlineReminderReconciler.reconcileAll()
                        weeklyReviewReminderReconciler.reconcile()
                    }
                }

                HomeScreen.Event.SendDeadlineReminderTestNotification -> {
                    scope.launch {
                        val result = deadlineReminderScheduler.postTestNotification()
                        if (result.scheduledCount > 0 && result.lastErrorCategory == null) {
                            emitEffect(HomeScreen.Effect.ShowDeadlineReminderTestSentSnackbar)
                        } else {
                            emitEffect(HomeScreen.Effect.ShowDeadlineReminderTestFailedSnackbar)
                        }
                    }
                }

                is HomeScreen.Event.SetWeeklyReviewReminderEnabled -> {
                    if (!event.enabled) {
                        scope.launch { setReminderEnabled(NotificationReminder.WEEKLY_REVIEW, false) }
                    }
                }

                HomeScreen.Event.ConfirmWeeklyReviewReminderPermission ->
                    confirmReminderPermission(NotificationReminder.WEEKLY_REVIEW)

                HomeScreen.Event.OpenWeeklyReview -> scope.launch { openWeeklyReview() }

                is HomeScreen.Event.SelectWeeklyReviewBandalart -> {
                    bottomSheet = null
                    beginSelectionRequest()
                    explicitSelectionTargetId = event.bandalartId
                }

                HomeScreen.Event.ContactSupport -> emitEffect(HomeScreen.Effect.OpenSupportMail)
                HomeScreen.Event.OpenShareSheet -> {
                    userActionTracker.track(UserAction.OpenShareSheet)
                    bottomSheet = HomeScreen.BottomSheetState.Share
                }
                is HomeScreen.Event.RequestShare -> {
                    pendingInAppReviewAfterShare = true
                    // iOS는 루트 화면 위에 시스템 공유 시트를 띄우므로 비율 선택 시트를 먼저 닫는다.
                    bottomSheet = null
                    userActionTracker.track(UserAction.ShareImage(UserAction.ImageSource.HOME, event.ratio.toUserActionImageRatio()))
                    imageRequest = HomeScreen.ImageRequest.Share(event.ratio)
                }
                HomeScreen.Event.RequestSave -> {
                    pendingInAppReviewAfterShare = false
                    userActionTracker.track(UserAction.SaveImage(UserAction.ImageSource.HOME))
                    isDropDownMenuOpened = false
                    imageRequest = HomeScreen.ImageRequest.Save
                }

                HomeScreen.Event.ImageRequestHandled -> {
                    imageRequest = null
                }

                is HomeScreen.Event.ImageSaveCompleted -> {
                    if (imageRequest == HomeScreen.ImageRequest.Save) {
                        imageRequest = null
                        if (event.saved) scheduleInAppReview(saveInAppReviewDelayMillis)
                    }
                }

                is HomeScreen.Event.ShareSheetCompleted -> {
                    if (pendingInAppReviewAfterShare) {
                        pendingInAppReviewAfterShare = false
                        if (event.completed) scheduleInAppReview(shareInAppReviewDelayMillis)
                    }
                }

                is HomeScreen.Event.InAppReviewAttempted -> {
                    if (event.launched) {
                        val appVersion = currentAppVersion()
                        if (appVersion.isNotBlank()) {
                            scope.launch {
                                inAppReviewRepository.recordInAppReviewRequested(
                                    requestedAtEpochMillis = nowEpochMillis(),
                                    appVersion = appVersion,
                                )
                            }
                        }
                    }
                }
                is HomeScreen.Event.CaptureFinished -> {
                    val request = imageRequest as? HomeScreen.ImageRequest.Complete
                    if (request != null) {
                        imageRequest = null
                        loadedBandalart = loadedBandalart?.copy(isCompleted = false)
                        navigator.goTo(
                            CompleteScreen(
                                bandalartId = request.bandalartId,
                                bandalartTitle = request.bandalartTitle,
                                bandalartProfileEmoji = request.bandalartProfileEmoji,
                                bandalartChartImageUri = event.imageUri,
                            ),
                        )
                    }
                }

                is HomeScreen.Event.CheckForUpdate -> {
                    scope.launch {
                        if (!inAppUpdateRepository.isUpdateAlreadyRejected(event.versionCode)) {
                            updateVersionCode = event.versionCode
                        }
                    }
                }

                HomeScreen.Event.CancelUpdate -> {
                    scope.launch {
                        updateVersionCode?.let { versionCode ->
                            inAppUpdateRepository.setLastRejectedUpdateVersion(versionCode)
                        }
                        updateVersionCode = null
                    }
                }
            }
        }
    }

    @CircuitInject(HomeScreen::class, AppScope::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            @Assisted navigator: Navigator,
        ): HomePresenter
    }

    private companion object {
        const val MAX_DESCRIPTION_LENGTH = 1000
    }
}

private enum class NotificationReminder {
    DEADLINE,
    WEEKLY_REVIEW,
}

private fun NotificationReminder.toUserActionReminder(): UserAction.Reminder =
    when (this) {
        NotificationReminder.DEADLINE -> UserAction.Reminder.DEADLINE
        NotificationReminder.WEEKLY_REVIEW -> UserAction.Reminder.WEEKLY_REVIEW
    }

private fun ShareRatio.toUserActionImageRatio(): UserAction.ImageRatio =
    when (this) {
        ShareRatio.STORY -> UserAction.ImageRatio.STORY
        ShareRatio.PORTRAIT -> UserAction.ImageRatio.PORTRAIT
        ShareRatio.SQUARE -> UserAction.ImageRatio.SQUARE
        ShareRatio.WIDE -> UserAction.ImageRatio.WIDE
    }

private fun RewardedAdResult.toUserActionAdResult(): UserAction.AdResult =
    when (this) {
        RewardedAdResult.REWARDED -> UserAction.AdResult.REWARDED
        RewardedAdResult.DISMISSED -> UserAction.AdResult.DISMISSED
        RewardedAdResult.FAILED -> UserAction.AdResult.FAILED
    }

private data class LoadedBandalart(
    val bandalartData: BandalartUiModel,
    val bandalartCellData: BandalartCellEntity,
    val isCompleted: Boolean,
)

@Suppress("TooGenericExceptionCaught")
private inline fun <T> runRewardedOperation(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }

private fun BandalartCellEntity.findTaskCell(cellId: Long): BandalartCellEntity? =
    children
        .asSequence()
        .flatMap { subCell -> subCell.children.asSequence() }
        .firstOrNull { taskCell -> taskCell.id == cellId }
