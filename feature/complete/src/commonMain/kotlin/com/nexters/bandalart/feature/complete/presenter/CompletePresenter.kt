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

package com.nexters.bandalart.feature.complete.presenter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.domain.analytics.NoOpUserActionTracker
import com.nexters.bandalart.core.domain.analytics.UserAction
import com.nexters.bandalart.core.domain.analytics.UserActionTracker
import com.nexters.bandalart.core.domain.policy.shouldRequestInAppReview
import com.nexters.bandalart.core.domain.repository.BandalartRepository
import com.nexters.bandalart.core.domain.repository.InAppReviewRepository
import com.nexters.bandalart.core.domain.repository.NoOpInAppReviewRepository
import com.nexters.bandalart.feature.complete.CompleteScreen
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val COMPLETE_IN_APP_REVIEW_DELAY_MILLIS = 1_800L

class CompletePresenter internal constructor(
    private val navigator: Navigator,
    private val screen: CompleteScreen,
    private val bandalartRepository: BandalartRepository,
    private val inAppReviewRepository: InAppReviewRepository = NoOpInAppReviewRepository,
    private val currentAppVersion: () -> String = { "" },
    private val nowEpochMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val inAppReviewDelayMillis: Long = COMPLETE_IN_APP_REVIEW_DELAY_MILLIS,
    private val userActionTracker: UserActionTracker = NoOpUserActionTracker,
) : Presenter<CompleteScreen.State> {
    @AssistedInject
    constructor(
        @Assisted navigator: Navigator,
        @Assisted screen: CompleteScreen,
        bandalartRepository: BandalartRepository,
        inAppReviewRepository: InAppReviewRepository,
        appVersionProvider: AppVersionProvider,
        userActionTracker: UserActionTracker,
    ) : this(
        navigator = navigator,
        screen = screen,
        bandalartRepository = bandalartRepository,
        inAppReviewRepository = inAppReviewRepository,
        currentAppVersion = appVersionProvider::getAppVersion,
        userActionTracker = userActionTracker,
    )

    @Composable
    override fun present(): CompleteScreen.State {
        var sideEffect by remember { mutableStateOf<CompleteScreen.SideEffect?>(null) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(screen.bandalartId) {
            bandalartRepository.upsertBandalartId(
                bandalartId = screen.bandalartId,
                isCompleted = true,
            )
            delay(inAppReviewDelayMillis)
            if (sideEffect != null) return@LaunchedEffect
            val appVersion = currentAppVersion()
            val history = inAppReviewRepository.getInAppReviewHistory()
            if (shouldRequestInAppReview(history, appVersion, nowEpochMillis())) {
                sideEffect = CompleteScreen.SideEffect.RequestInAppReview
            }
        }

        return CompleteScreen.State(
            id = screen.bandalartId,
            title = screen.bandalartTitle,
            profileEmoji = screen.bandalartProfileEmoji,
            bandalartChartImageUri = screen.bandalartChartImageUri,
            sideEffect = sideEffect,
        ) { event ->
            when (event) {
                CompleteScreen.Event.NavigateBack -> navigator.pop()
                is CompleteScreen.Event.SaveBandalart -> {
                    userActionTracker.track(UserAction.SaveImage(UserAction.ImageSource.COMPLETE))
                    sideEffect = CompleteScreen.SideEffect.SaveImage(event.imageUri)
                }

                is CompleteScreen.Event.ShareBandalart -> {
                    userActionTracker.track(UserAction.ShareImage(UserAction.ImageSource.COMPLETE))
                    sideEffect = CompleteScreen.SideEffect.ShareImage(event.imageUri)
                }

                is CompleteScreen.Event.InAppReviewAttempted -> {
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

                CompleteScreen.Event.ClearSideEffect -> sideEffect = null
            }
        }
    }

    @CircuitInject(CompleteScreen::class, AppScope::class)
    @AssistedFactory
    fun interface Factory {
        fun create(
            @Assisted navigator: Navigator,
            @Assisted screen: CompleteScreen,
        ): CompletePresenter
    }
}
