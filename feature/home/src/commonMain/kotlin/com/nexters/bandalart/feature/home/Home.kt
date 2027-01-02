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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.bandalart_create_direct_guide
import bandalart.core.designsystem.generated.resources.create_bandalart
import bandalart.core.designsystem.generated.resources.delete_bandalart
import bandalart.core.designsystem.generated.resources.home_first_routine_completion_guide
import bandalart.core.designsystem.generated.resources.home_first_streak_guide
import bandalart.core.designsystem.generated.resources.premium_purchase_failed
import bandalart.core.designsystem.generated.resources.premium_purchase_pending
import bandalart.core.designsystem.generated.resources.premium_purchased
import bandalart.core.designsystem.generated.resources.premium_restore_failed
import bandalart.core.designsystem.generated.resources.premium_restore_not_found
import bandalart.core.designsystem.generated.resources.premium_restored
import bandalart.core.designsystem.generated.resources.rewarded_ad_unavailable
import bandalart.core.designsystem.generated.resources.rewarded_slot_error
import bandalart.core.designsystem.generated.resources.routine_settings_reset_complete
import bandalart.core.designsystem.generated.resources.routine_settings_reset_no_changes
import bandalart.core.designsystem.generated.resources.please_input_main_goal
import bandalart.core.designsystem.generated.resources.save_bandalart_image
import bandalart.core.designsystem.generated.resources.save_bandalart_image_failed
import bandalart.core.designsystem.generated.resources.settings_contact_body
import bandalart.core.designsystem.generated.resources.settings_contact_fallback
import bandalart.core.designsystem.generated.resources.settings_contact_subject
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_test_sent
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_test_failed
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.common.AdPrivacyOptionsHost
import com.nexters.bandalart.core.common.BannerAdHost
import com.nexters.bandalart.core.common.ImageHandlerProvider
import com.nexters.bandalart.core.common.ImageSaveResult
import com.nexters.bandalart.core.common.InAppReviewGateway
import com.nexters.bandalart.core.common.NoOpBannerAdHost
import com.nexters.bandalart.core.common.RewardedAdGateway
import com.nexters.bandalart.core.common.RewardedAdPurpose
import com.nexters.bandalart.core.common.RewardedAdResult
import com.nexters.bandalart.core.common.SupportMailDraft
import com.nexters.bandalart.core.common.SupportMailLauncher
import com.nexters.bandalart.core.common.SupportMailOpenResult
import com.nexters.bandalart.core.common.extension.captureToGraphicsLayer
import com.nexters.bandalart.core.common.openWithClipboardFallback
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.designsystem.theme.bandalartOverlayTextStyle
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.premium.showsPassiveAds
import com.nexters.bandalart.core.ui.LocalShowSnackbar
import com.nexters.bandalart.core.ui.PlatformTaskCompletionHaptic
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartList
import com.nexters.bandalart.feature.home.ui.HomeHeader
import com.nexters.bandalart.feature.home.ui.HomeShareButton
import com.nexters.bandalart.feature.home.ui.OffscreenShareCapture
import androidx.compose.runtime.CompositionLocalProvider
import com.nexters.bandalart.core.ui.LocalPlatformFeatures
import com.nexters.bandalart.core.ui.component.HOME_HAZE_SOURCE_Z_INDEX
import com.nexters.bandalart.core.ui.component.LocalHomeHazeState
import com.nexters.bandalart.feature.home.ui.HOME_TOP_BAR_HEIGHT
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme
import com.nexters.bandalart.feature.home.ui.HomeTopBar
import com.nexters.bandalart.feature.home.ui.bandalart.BandalartChart
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.getString

internal const val HOME_SCROLL_TAG = "home_scroll"

// 가용 너비가 높이의 0.9배 이상이면 정보 | 표 2단으로 배치한다.
// 펼친 Fold2 홈 영역(약 589 × 609dp)은 1단으로는 표가 잘리므로 2단에 들어가야 한다.
private const val WIDE_LAYOUT_ASPECT_RATIO = 0.9f
private const val WIDE_BOARD_MAX_WIDTH_FRACTION = 0.6f
private val BOARD_HORIZONTAL_PADDING = 30.dp

// 1단에서 높이에 맞춰 줄이더라도 세로 휴대폰 표 크기보다 작아지지 않게 한다.
private val MIN_SINGLE_COLUMN_BOARD_SIZE = 360.dp

// 휴대폰 가로(약 384dp)처럼 높이가 이보다 낮은 2단 화면은 상단 바와 광고를 정보 열로 옮긴다.
private val SHORT_WIDE_MAX_HEIGHT = 420.dp
private val SHORT_WIDE_INFO_MAX_WIDTH = 360.dp

@CircuitInject(HomeScreen::class, AppScope::class)
@Inject
@Composable
internal fun Home(
    state: HomeScreen.State,
    modifier: Modifier,
    appVersionProvider: AppVersionProvider,
    imageHandlerProvider: ImageHandlerProvider,
    supportMailLauncher: SupportMailLauncher,
    bannerAdHost: BannerAdHost,
    rewardedAdGateway: RewardedAdGateway,
    adPrivacyOptionsHost: AdPrivacyOptionsHost,
    inAppReviewGateway: InAppReviewGateway,
) {
    val isPrivacyOptionsRequired by adPrivacyOptionsHost.isRequired.collectAsState()
    val shareGraphicsLayer = rememberGraphicsLayer()
    val completeGraphicsLayer = rememberGraphicsLayer()
    // iOS 홈 콘텐츠와 시트를 함께 기록하는 Haze 2 상태. 유리 상단 바·공유 버튼·드롭다운·시트·다이얼로그가 이 기록을 비춘다.
    val homeHazeState = rememberHazeState()
    val updateSnackbarHostState = remember { SnackbarHostState() }
    val appVersion = remember(appVersionProvider) { appVersionProvider.getAppVersion() }
    var isAppForeground by remember { mutableStateOf(true) }
    val currentEventSink by rememberUpdatedState(state.eventSink)
    LaunchedEffect(state.rewardedAdRequestId) {
        val requestId = state.rewardedAdRequestId ?: return@LaunchedEffect
        val result =
            try {
                rewardedAdGateway.show(requestId, RewardedAdPurpose.BANDALART_CREATION)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                RewardedAdResult.FAILED
            }
        state.eventSink(
            HomeScreen.Event.RewardedAdFinished(
                requestId = requestId,
                result = result,
            ),
        )
        rewardedAdGateway.consume(requestId)
    }

    FlexibleUpdateEffect(
        updateVersionCode = state.updateVersionCode,
        snackbarHostState = updateSnackbarHostState,
        onUpdateAvailable = { versionCode ->
            state.eventSink(HomeScreen.Event.CheckForUpdate(versionCode))
        },
        onUpdateCanceled = {
            state.eventSink(HomeScreen.Event.CancelUpdate)
        },
    )

    DeadlineReminderPermissionEffect(
        requestId = state.deadlinePermissionRequestId,
        onResult = { state.eventSink(HomeScreen.Event.DeadlineReminderPermissionResult) },
    )
    DeadlineReminderForegroundEffect {
        state.eventSink(HomeScreen.Event.DeadlineReminderForegrounded)
    }
    DailyResetForegroundEffect(
        onForeground = { isAppForeground = true },
        onBackground = { isAppForeground = false },
    )
    LaunchedEffect(isAppForeground) {
        if (!isAppForeground) return@LaunchedEffect
        currentEventSink(HomeScreen.Event.CheckDueDailyResets)
        while (true) {
            delay(DAILY_RESET_CHECK_INTERVAL_MILLIS)
            currentEventSink(HomeScreen.Event.CheckDueDailyResets)
        }
    }

    HandleHomeEffects(
        state = state,
        shareGraphicsLayer = shareGraphicsLayer,
        completeGraphicsLayer = completeGraphicsLayer,
        imageHandlerProvider = imageHandlerProvider,
        appVersion = appVersion,
        supportMailLauncher = supportMailLauncher,
        inAppReviewGateway = inAppReviewGateway,
        isAppForeground = isAppForeground,
    )

    CompositionLocalProvider(LocalHomeHazeState provides homeHazeState) {
        HomeBottomSheets(
            bottomSheet = state.bottomSheet,
            recentEmojis = state.recentEmojis,
            bandalartList = state.bandalartList,
            bandalartData = state.bandalartData,
            bandalartCellData = state.bandalartCellData,
            completionStreak = state.completionStreak,
            themeMode = state.themeMode,
            deadlineReminderEnabled = state.deadlineReminderEnabled,
            deadlineReminderTime = state.deadlineReminderTime,
            deadlineNotificationAuthorizationStatus = state.deadlineNotificationAuthorizationStatus,
            deadlineReminderSchedulingHealth = state.deadlineReminderSchedulingHealth,
            weeklyReviewReminderEnabled = state.weeklyReviewReminderEnabled,
            liquidGlassEnabled = state.liquidGlassEnabled,
            premiumStatus = state.premiumStatus,
            premiumPrice = state.premiumPrice,
            weeklyReviewNotificationAuthorizationStatus = state.weeklyReviewNotificationAuthorizationStatus,
            eventSink = state.eventSink,
            appVersion = appVersion,
            isPrivacyOptionsVisible = isPrivacyOptionsRequired,
            onOpenPrivacyOptions = adPrivacyOptionsHost::show,
        )
        HomeDialogs(
            dialog = state.dialog,
            bandalartData = state.bandalartData,
            premiumPrice = state.premiumPrice,
            eventSink = state.eventSink,
        )

        val shareRequest = state.imageRequest as? HomeScreen.ImageRequest.Share
        if (shareRequest != null &&
            state.bandalartData != null &&
            state.bandalartCellData != null
        ) {
            OffscreenShareCapture(
                ratio = shareRequest.ratio,
                bandalartData = state.bandalartData,
                bandalartCellData = state.bandalartCellData,
                completionStreak = state.completionStreak,
                graphicsLayer = shareGraphicsLayer,
            )
        }

        HomeContent(
            bandalartListSize = state.bandalartList.size,
            bandalartData = state.bandalartData,
            bandalartCellData = state.bandalartCellData,
            isDropDownMenuOpened = state.isDropDownMenuOpened,
            showRoutineSettingsTooltip = state.showRoutineSettingsTooltip,
            completionStreak = state.completionStreak,
            showTaskCompletionTooltip = state.showTaskCompletionTooltip,
            templateRevealEnabled = state.templateRevealBandalartId == state.bandalartData?.id && state.imageRequest == null,
            isBannerCreativeVisible = state.isBannerCreativeVisible(),
            eventSink = state.eventSink,
            completeGraphicsLayer = completeGraphicsLayer,
            updateSnackbarHostState = updateSnackbarHostState,
            // 평생권 사용자는 배너 자리도 비우고 광고를 불러오지 않는다.
            bannerAdHost = if (state.premiumStatus.showsPassiveAds) bannerAdHost else NoOpBannerAdHost,
            homeHazeState = homeHazeState,
            modifier = modifier,
        )
    }
}

@Composable
private fun HandleHomeEffects(
    state: HomeScreen.State,
    shareGraphicsLayer: GraphicsLayer,
    completeGraphicsLayer: GraphicsLayer,
    imageHandlerProvider: ImageHandlerProvider,
    appVersion: String,
    supportMailLauncher: SupportMailLauncher,
    inAppReviewGateway: InAppReviewGateway,
    isAppForeground: Boolean,
) {
    val showSnackbar = LocalShowSnackbar.current
    val currentEventSink by rememberUpdatedState(state.eventSink)
    val hapticEffect = state.effect as? HomeScreen.Effect.PlayTaskCompletionHaptic

    if (hapticEffect != null) {
        PlatformTaskCompletionHaptic(
            key = hapticEffect.taskCellId,
            durationMillis = TASK_COMPLETION_HAPTIC_MILLIS,
        )
    }

    LaunchedEffect(state.effect) {
        when (state.effect) {
            HomeScreen.Effect.ShowCreateSnackbar -> {
                showSnackbar(getString(Res.string.create_bandalart))
            }

            HomeScreen.Effect.ShowDirectCreateGuideSnackbar -> {
                showSnackbar(getString(Res.string.bandalart_create_direct_guide))
            }

            HomeScreen.Effect.ShowDeleteSnackbar -> {
                showSnackbar(getString(Res.string.delete_bandalart))
            }

            HomeScreen.Effect.ShowAdUnavailableSnackbar -> {
                showSnackbar(getString(Res.string.rewarded_ad_unavailable))
            }

            HomeScreen.Effect.ShowSlotErrorSnackbar -> {
                showSnackbar(getString(Res.string.rewarded_slot_error))
            }

            HomeScreen.Effect.ShowPremiumPurchasedSnackbar -> {
                showSnackbar(getString(Res.string.premium_purchased))
            }

            HomeScreen.Effect.ShowPremiumPendingSnackbar -> {
                showSnackbar(getString(Res.string.premium_purchase_pending))
            }

            HomeScreen.Effect.ShowPremiumFailedSnackbar -> {
                showSnackbar(getString(Res.string.premium_purchase_failed))
            }

            HomeScreen.Effect.ShowPremiumRestoredSnackbar -> {
                showSnackbar(getString(Res.string.premium_restored))
            }

            HomeScreen.Effect.ShowPremiumNotFoundSnackbar -> {
                showSnackbar(getString(Res.string.premium_restore_not_found))
            }

            HomeScreen.Effect.ShowPremiumRestoreFailedSnackbar -> {
                showSnackbar(getString(Res.string.premium_restore_failed))
            }

            HomeScreen.Effect.ShowDeadlineReminderTestSentSnackbar -> {
                showSnackbar(getString(Res.string.settings_deadline_reminder_test_sent))
            }

            HomeScreen.Effect.ShowDeadlineReminderTestFailedSnackbar -> {
                showSnackbar(getString(Res.string.settings_deadline_reminder_test_failed))
            }

            HomeScreen.Effect.ShowCompletionResetSnackbar -> {
                showSnackbar(getString(Res.string.routine_settings_reset_complete))
            }

            HomeScreen.Effect.ShowCompletionResetNoChangesSnackbar -> {
                showSnackbar(getString(Res.string.routine_settings_reset_no_changes))
            }

            HomeScreen.Effect.ShowFirstStreakGuideSnackbar -> {
                showSnackbar(getString(Res.string.home_first_streak_guide))
            }

            HomeScreen.Effect.ShowFirstRoutineCompletionGuideSnackbar -> {
                showSnackbar(getString(Res.string.home_first_routine_completion_guide))
            }

            HomeScreen.Effect.ShowMainGoalToast -> {
                showSnackbar(getString(Res.string.please_input_main_goal))
            }

            HomeScreen.Effect.OpenSupportMail -> {
                val result =
                    supportMailLauncher.openWithClipboardFallback(
                        SupportMailDraft(
                            subject = getString(Res.string.settings_contact_subject),
                            body =
                                getString(
                                    Res.string.settings_contact_body,
                                    appVersion,
                                    supportMailLauncher.platformName,
                                ),
                        ),
                    )
                if (result != SupportMailOpenResult.OPENED) {
                    showSnackbar(getString(Res.string.settings_contact_fallback))
                }
            }

            HomeScreen.Effect.RequestInAppReview -> {
                val canPresent =
                    isAppForeground &&
                        state.bottomSheet == null &&
                        state.dialog == null &&
                        state.imageRequest == null &&
                        state.rewardedAdRequestId == null &&
                        state.deadlinePermissionRequestId == null
                val launched = canPresent && inAppReviewGateway.requestReview()
                state.eventSink(HomeScreen.Event.InAppReviewAttempted(launched))
            }

            is HomeScreen.Effect.PlayTaskCompletionHaptic -> Unit

            null -> Unit
        }

        if (state.effect != null) {
            state.eventSink(HomeScreen.Event.ConsumeEffect)
        }
    }

    LaunchedEffect(state.imageRequest) {
        val request = state.imageRequest ?: return@LaunchedEffect
        withFrameNanos { }

        when (request) {
            is HomeScreen.ImageRequest.Share -> {
                if (state.bandalartData != null && state.bandalartCellData != null) {
                    // 오프스크린 공유 카드의 컴포지션과 draw 기록이 완료된 뒤 비트맵을 추출한다.
                    withFrameNanos { }
                    imageHandlerProvider.externalShareForBitmap(
                        bitmap = shareGraphicsLayer.toImageBitmap(),
                        onShareCompleted = { completed ->
                            currentEventSink(HomeScreen.Event.ShareSheetCompleted(completed))
                        },
                    )
                } else {
                    currentEventSink(HomeScreen.Event.ShareSheetCompleted(completed = false))
                }
                state.eventSink(HomeScreen.Event.ImageRequestHandled)
            }

            HomeScreen.ImageRequest.Save -> {
                val result = imageHandlerProvider.saveImageToGallery(completeGraphicsLayer.toImageBitmap())
                when (result) {
                    ImageSaveResult.SAVED -> showSnackbar(getString(Res.string.save_bandalart_image))
                    ImageSaveResult.FAILED -> showSnackbar(getString(Res.string.save_bandalart_image_failed))
                    ImageSaveResult.UNCONFIRMED -> Unit
                }
                currentEventSink(HomeScreen.Event.ImageSaveCompleted(result == ImageSaveResult.SAVED))
            }

            is HomeScreen.ImageRequest.Complete -> {
                val imageUri = imageHandlerProvider.bitmapToFileUri(completeGraphicsLayer.toImageBitmap())
                if (imageUri != null) {
                    state.eventSink(HomeScreen.Event.CaptureFinished(imageUri.toString()))
                } else {
                    state.eventSink(HomeScreen.Event.ImageRequestHandled)
                }
            }
        }
    }
}

private const val TASK_COMPLETION_HAPTIC_MILLIS = 50
private const val DAILY_RESET_CHECK_INTERVAL_MILLIS = 60_000L
private const val HOME_HAZE_KEY = "home"

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
internal fun HomeContent(
    bandalartListSize: Int,
    bandalartData: BandalartUiModel?,
    bandalartCellData: BandalartCellEntity?,
    isDropDownMenuOpened: Boolean,
    showRoutineSettingsTooltip: Boolean,
    completionStreak: Int,
    showTaskCompletionTooltip: Boolean,
    templateRevealEnabled: Boolean = false,
    isBannerCreativeVisible: Boolean,
    eventSink: (HomeScreen.Event) -> Unit,
    completeGraphicsLayer: GraphicsLayer,
    updateSnackbarHostState: SnackbarHostState,
    bannerAdHost: BannerAdHost,
    homeHazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val isContentReady = bandalartCellData != null && bandalartData != null
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // 휴대폰 가로처럼 높이가 낮은 2단 화면은 상단 바와 광고를 정보 열로 옮겨 표가 홈 전체 높이를 쓰게 한다.
            val isShortWide = maxWidth >= maxHeight * WIDE_LAYOUT_ASPECT_RATIO && maxHeight < SHORT_WIDE_MAX_HEIGHT
            if (isShortWide) {
                ShortWideHomeContent(
                    viewportWidth = maxWidth,
                    viewportHeight = maxHeight,
                    bandalartListSize = bandalartListSize,
                    bandalartData = bandalartData,
                    bandalartCellData = bandalartCellData,
                    isDropDownMenuOpened = isDropDownMenuOpened,
                    showRoutineSettingsTooltip = showRoutineSettingsTooltip,
                    completionStreak = completionStreak,
                    showTaskCompletionTooltip = showTaskCompletionTooltip,
                    templateRevealEnabled = templateRevealEnabled,
                    isBannerCreativeVisible = isBannerCreativeVisible,
                    eventSink = eventSink,
                    completeGraphicsLayer = completeGraphicsLayer,
                    updateSnackbarHostState = updateSnackbarHostState,
                    bannerAdHost = bannerAdHost,
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val density = LocalDensity.current
                        var topBarHeight by remember { mutableStateOf(0.dp) }
                        var headerHeight by remember { mutableStateOf(0.dp) }
                        var shareButtonHeight by remember { mutableStateOf(0.dp) }
                        val viewportWidth = maxWidth
                        val viewportHeight = maxHeight
                        val isWide = viewportWidth >= viewportHeight * WIDE_LAYOUT_ASPECT_RATIO
                        val header: @Composable (Modifier) -> Unit = { headerModifier ->
                            if (isContentReady) {
                                HomeHeader(
                                    bandalartData = bandalartData,
                                    cellData = bandalartCellData,
                                    isDropDownMenuOpened = isDropDownMenuOpened,
                                    showRoutineSettingsTooltip = showRoutineSettingsTooltip,
                                    completionStreak = completionStreak,
                                    onRoutineSettingsTooltipDismissed = {
                                        eventSink(HomeScreen.Event.DismissRoutineSettingsTooltip)
                                    },
                                    onHomeUiAction = eventSink,
                                    modifier = headerModifier.onSizeChanged { headerHeight = with(density) { it.height.toDp() } },
                                )
                            }
                        }
                        val chart: @Composable (Dp) -> Unit = { maxBoardSize ->
                            if (isContentReady) {
                                BandalartChart(
                                    bandalartData = bandalartData,
                                    bandalartCellData = bandalartCellData,
                                    showTaskCompletionTooltip = showTaskCompletionTooltip,
                                    onTaskCompletionTooltipDismissed = {
                                        eventSink(HomeScreen.Event.DismissTaskCompletionTooltip)
                                    },
                                    templateRevealEnabled = templateRevealEnabled,
                                    onHomeUiAction = eventSink,
                                    modifier =
                                        Modifier
                                            .captureBandalartToGraphicsLayer(completeGraphicsLayer),
                                    maxBoardSize = maxBoardSize,
                                )
                            }
                        }
                        val shareButton: @Composable (Modifier) -> Unit = { shareModifier ->
                            if (LocalPlatformFeatures.current.isImageShareVisible && isContentReady) {
                                HomeShareButton(
                                    onShareButtonClick = {
                                        eventSink(HomeScreen.Event.OpenShareSheet)
                                    },
                                    modifier = shareModifier.onSizeChanged { shareButtonHeight = with(density) { it.height.toDp() } },
                                )
                            }
                        }

                        val isCupertino = currentTheme == Theme.Cupertino

                        // iOS는 콘텐츠를 유리 컨트롤이 굴절시킬 배경으로 기록한다. 컨트롤은 기록 레이어 밖에 둔다.
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (isCupertino) {
                                            Modifier.hazeSource(homeHazeState, zIndex = HOME_HAZE_SOURCE_Z_INDEX, key = HOME_HAZE_KEY)
                                        } else {
                                            Modifier
                                        },
                                    ),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .testTag(HOME_SCROLL_TAG)
                                        .padding(bottom = if (isWide) 0.dp else 32.dp),
                            ) {
                                Column(modifier = Modifier.onSizeChanged { topBarHeight = with(density) { it.height.toDp() } }) {
                                    if (isCupertino) {
                                        // 유리 상단 바는 콘텐츠 위에 따로 띄우므로 같은 높이만 비워 둔다.
                                        Spacer(modifier = Modifier.height(HOME_TOP_BAR_HEIGHT))
                                    } else {
                                        HomeTopBar(
                                            bandalartCount = bandalartListSize,
                                            onHomeUiAction = eventSink,
                                        )
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                    }
                                }
                                if (isWide) {
                                    // 정보 | 표 2단. 공유 이미지에 공유 버튼이 들어가지 않도록 버튼은 캡처 영역 밖에 겹쳐 둔다.
                                    val boardSize =
                                        min(
                                            viewportHeight - topBarHeight - 32.dp,
                                            viewportWidth * WIDE_BOARD_MAX_WIDTH_FRACTION - BOARD_HORIZONTAL_PADDING,
                                        )
                                    val infoWidth = viewportWidth - boardSize - BOARD_HORIZONTAL_PADDING
                                    // 정보 영역은 표 높이 기준 세로 가운데에 두고, 공유 버튼은 정보 영역의 헤더 바로 아래에 겹친다.
                                    val infoHeight = headerHeight + 16.dp + shareButtonHeight
                                    val infoTop = max((boardSize - infoHeight) / 2, 0.dp)
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = viewportHeight - topBarHeight)
                                                .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                // 표 상자 안쪽 좌측 여백만큼 정보 열 시작에도 여백을 줘 좌우 여백을 맞춘다.
                                                Column(
                                                    modifier =
                                                        Modifier
                                                            .width(infoWidth)
                                                            .padding(start = BOARD_HORIZONTAL_PADDING / 2),
                                                ) {
                                                    header(Modifier)
                                                    Spacer(modifier = Modifier.height(16.dp + shareButtonHeight))
                                                }
                                                Box(modifier = Modifier.width(boardSize + BOARD_HORIZONTAL_PADDING)) {
                                                    chart(boardSize)
                                                }
                                            }
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .width(infoWidth)
                                                        .padding(start = BOARD_HORIZONTAL_PADDING / 2, top = infoTop + headerHeight + 16.dp),
                                                contentAlignment = Alignment.TopCenter,
                                            ) {
                                                shareButton(Modifier)
                                            }
                                        }
                                    }
                                } else {
                                    // 세로 휴대폰 크기는 유지하고, 넓은 화면에서만 남은 높이에 맞춰 표를 줄인다.
                                    val boardSize =
                                        max(
                                            viewportHeight - topBarHeight - headerHeight - shareButtonHeight - 16.dp - 32.dp,
                                            MIN_SINGLE_COLUMN_BOARD_SIZE,
                                        )
                                    Column {
                                        header(Modifier)
                                        chart(boardSize)
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (!isCupertino) {
                                        shareButton(Modifier.align(Alignment.CenterHorizontally))
                                    }
                                }
                            }
                        }
                        if (isCupertino) {
                            HomeTopBar(
                                bandalartCount = bandalartListSize,
                                onHomeUiAction = eventSink,
                                hazeState = homeHazeState,
                                modifier = Modifier.align(Alignment.TopCenter),
                            )
                            if (LocalPlatformFeatures.current.isImageShareVisible && isContentReady && !isWide) {
                                HomeShareButton(
                                    onShareButtonClick = { eventSink(HomeScreen.Event.OpenShareSheet) },
                                    hazeState = homeHazeState,
                                    // 표 크기 계산이 떠 있는 버튼 높이만큼 비워 두도록 측정한다. 넓은 세로 화면(iPad)에서 표와 겹치지 않게 한다.
                                    modifier =
                                        Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 16.dp)
                                            .onSizeChanged { shareButtonHeight = with(density) { it.height.toDp() } },
                                )
                            }
                        }

                        UpdateSnackbarHost(
                            hostState = updateSnackbarHostState,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }

                    bannerAdHost.Content(
                        visible = isBannerCreativeVisible,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortWideHomeContent(
    viewportWidth: Dp,
    viewportHeight: Dp,
    bandalartListSize: Int,
    bandalartData: BandalartUiModel?,
    bandalartCellData: BandalartCellEntity?,
    isDropDownMenuOpened: Boolean,
    showRoutineSettingsTooltip: Boolean,
    completionStreak: Int,
    showTaskCompletionTooltip: Boolean,
    templateRevealEnabled: Boolean = false,
    isBannerCreativeVisible: Boolean,
    eventSink: (HomeScreen.Event) -> Unit,
    completeGraphicsLayer: GraphicsLayer,
    updateSnackbarHostState: SnackbarHostState,
    bannerAdHost: BannerAdHost,
) {
    val boardSize =
        min(
            viewportHeight - 24.dp,
            viewportWidth * WIDE_BOARD_MAX_WIDTH_FRACTION - BOARD_HORIZONTAL_PADDING,
        )
    val infoWidth = viewportWidth - boardSize - BOARD_HORIZONTAL_PADDING
    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .width(infoWidth)
                        .padding(start = BOARD_HORIZONTAL_PADDING / 2),
                contentAlignment = Alignment.Center,
            ) {
                if (bandalartData != null && bandalartCellData != null) {
                    HomeHeader(
                        bandalartData = bandalartData,
                        cellData = bandalartCellData,
                        isDropDownMenuOpened = isDropDownMenuOpened,
                        showRoutineSettingsTooltip = showRoutineSettingsTooltip,
                        completionStreak = completionStreak,
                        onRoutineSettingsTooltipDismissed = {
                            eventSink(HomeScreen.Event.DismissRoutineSettingsTooltip)
                        },
                        onHomeUiAction = eventSink,
                        modifier = Modifier.widthIn(max = SHORT_WIDE_INFO_MAX_WIDTH),
                        compact = true,
                    )
                }
            }
            Box(modifier = Modifier.width(boardSize + BOARD_HORIZONTAL_PADDING)) {
                if (bandalartData != null && bandalartCellData != null) {
                    BandalartChart(
                        bandalartData = bandalartData,
                        bandalartCellData = bandalartCellData,
                        showTaskCompletionTooltip = showTaskCompletionTooltip,
                        onTaskCompletionTooltipDismissed = {
                            eventSink(HomeScreen.Event.DismissTaskCompletionTooltip)
                        },
                        templateRevealEnabled = templateRevealEnabled,
                        onHomeUiAction = eventSink,
                        modifier =
                            Modifier
                                .captureBandalartToGraphicsLayer(completeGraphicsLayer),
                        maxBoardSize = boardSize,
                    )
                }
            }
        }
        Column(
            modifier =
                Modifier
                    .width(infoWidth)
                    .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HomeTopBar(
                bandalartCount = bandalartListSize,
                onHomeUiAction = eventSink,
            )
            Spacer(modifier = Modifier.weight(1f))
            if (LocalPlatformFeatures.current.isImageShareVisible && bandalartData != null && bandalartCellData != null) {
                HomeShareButton(
                    onShareButtonClick = {
                        eventSink(HomeScreen.Event.OpenShareSheet)
                    },
                )
            }
            // 광고를 공유 버튼과 붙이지 않아 잘못 누르는 일을 줄인다.
            Spacer(modifier = Modifier.height(16.dp))
            bannerAdHost.Content(
                visible = isBannerCreativeVisible,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        UpdateSnackbarHost(
            hostState = updateSnackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun UpdateSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        snackbar = { data -> UpdateSnackbar(data = data) },
    )
}

@Composable
private fun UpdateSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val overlayStyle = bandalartOverlayTextStyle()
    val reduceMotion = isReduceMotionEnabled()
    val entranceProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(data, reduceMotion) {
        if (reduceMotion) {
            entranceProgress.snapTo(1f)
        } else {
            entranceProgress.snapTo(0f)
            entranceProgress.animateTo(1f, tween(UPDATE_SNACKBAR_ENTRANCE_MILLIS, easing = EaseOutBack))
        }
    }

    Surface(
        modifier =
            modifier
                .widthIn(min = 120.dp, max = 360.dp)
                .graphicsLayer {
                    val progress = if (reduceMotion) 1f else entranceProgress.value
                    val scale = UPDATE_SNACKBAR_START_SCALE + (1f - UPDATE_SNACKBAR_START_SCALE) * progress
                    scaleX = scale
                    scaleY = scale
                    translationY = UPDATE_SNACKBAR_SLIDE_DISTANCE.toPx() * (1f - progress)
                    alpha = progress.coerceIn(0f, 1f)
                },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 8.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, top = 8.dp, end = if (data.visuals.actionLabel != null) 8.dp else 20.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = data.visuals.message,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = overlayStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false).padding(vertical = 4.dp),
            )
            data.visuals.actionLabel?.let { actionLabel ->
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { data.performAction() }) {
                    Text(
                        text = actionLabel,
                        color = MaterialTheme.colorScheme.inversePrimary,
                        style = overlayStyle.copy(fontWeight = FontWeight.W700),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private const val UPDATE_SNACKBAR_ENTRANCE_MILLIS = 320
private const val UPDATE_SNACKBAR_START_SCALE = 0.90f
private val UPDATE_SNACKBAR_SLIDE_DISTANCE = 18.dp

@Composable
internal fun Modifier.captureBandalartToGraphicsLayer(graphicsLayer: GraphicsLayer): Modifier =
    captureToGraphicsLayer(
        graphicsLayer = graphicsLayer,
        captureBackgroundColor = MaterialTheme.colorScheme.background,
    )

internal fun HomeScreen.State.isBannerCreativeVisible(): Boolean =
    bandalartData != null &&
        bandalartCellData != null &&
        bottomSheet == null &&
        dialog == null &&
        imageRequest == null &&
        rewardedAdRequestId == null

@Preview
@Composable
private fun HomeScreenPreview() {
    BandalartTheme {
        HomeContent(
            bandalartListSize = dummyBandalartList.size,
            bandalartData = dummyBandalartData,
            bandalartCellData = dummyBandalartChartData,
            isDropDownMenuOpened = false,
            showRoutineSettingsTooltip = false,
            completionStreak = 3,
            showTaskCompletionTooltip = false,
            isBannerCreativeVisible = true,
            eventSink = {},
            completeGraphicsLayer = rememberGraphicsLayer(),
            updateSnackbarHostState = remember { SnackbarHostState() },
            bannerAdHost = com.nexters.bandalart.core.common.NoOpBannerAdHost,
            homeHazeState = rememberHazeState(),
        )
    }
}
