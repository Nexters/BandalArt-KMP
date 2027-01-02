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

package com.nexters.bandalart.feature.backup.presenter

import com.nexters.bandalart.core.common.RewardedAdResult
import com.nexters.bandalart.core.domain.backup.BackupMetadata
import com.nexters.bandalart.core.domain.backup.CloudBackupRepository
import com.nexters.bandalart.core.domain.notification.DeadlineReminderReconciler
import com.nexters.bandalart.core.domain.notification.DeadlineReminderSchedulingHealth
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.domain.repository.NoOpPremiumRepository
import com.nexters.bandalart.core.domain.repository.PremiumRepository
import com.nexters.bandalart.core.navigation.CloudBackupScreen
import com.nexters.bandalart.feature.backup.CloudBackupUiState
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.onboarding.OnboardingScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CloudBackupPresenterTest {
    @Test
    fun settingsLoadsExistingBackup() =
        runTest {
            val metadata = BackupMetadata(2, "2026-08-18T01:00:00Z")
            val repository = FakeCloudBackupRepository(existing = metadata)
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                assertEquals(metadata, state.metadata)
            }
        }

    @Test
    fun settingsRestoreRequiresConfirmation() =
        runTest {
            val repository = FakeCloudBackupRepository(existing = BackupMetadata(1, "now"))
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.RestoreBackup)
                val confirmation = awaitItem()

                assertTrue(confirmation.showRestoreConfirmation)
                assertEquals(0, repository.restoreCalls)

                confirmation.eventSink(CloudBackupUiState.Event.ConfirmRestore)
                var restored = awaitItem()
                while (restored.result != CloudBackupUiState.Result.RESTORED) restored = awaitItem()
                assertFalse(restored.showRestoreConfirmation)
                assertEquals(CloudBackupUiState.Result.RESTORED, restored.result)
                assertEquals(1, repository.restoreCalls)
            }
        }

    @Test
    fun settingsCreateBackupRequiresRewardedAdConfirmation() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()

                assertTrue(confirmation.showCreateBackupConfirmation)
                assertEquals(0, repository.createCalls)
            }
        }

    @Test
    fun rewardedAdCreatesBackupExactlyOnce() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                confirmation.eventSink(confirmCreate(confirmation))
                var awaitingAd = awaitItem()
                while (awaitingAd.rewardedAdRequestId == null) awaitingAd = awaitItem()
                val requestId = requireNotNull(awaitingAd.rewardedAdRequestId)

                awaitingAd.eventSink(
                    CloudBackupUiState.Event.RewardedAdFinished(requestId, RewardedAdResult.REWARDED),
                )
                var completed = awaitItem()
                while (completed.result != CloudBackupUiState.Result.BACKUP_CREATED) completed = awaitItem()

                completed.eventSink(
                    CloudBackupUiState.Event.RewardedAdFinished(requestId, RewardedAdResult.REWARDED),
                )
                yield()
                assertEquals(1, repository.createCalls)
            }
        }

    @Test
    fun premiumCreatesBackupWithoutRewardedAd() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val screen = CloudBackupScreen(entryPoint = CloudBackupScreen.EntryPoint.SETTINGS)
            val presenter =
                CloudBackupPresenter(
                    screen,
                    FakeNavigator(screen),
                    repository,
                    premiumRepository = PremiumUserRepository,
                )

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || !state.isPremium) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                state = awaitItem()
                state.eventSink(confirmCreate(state))
                while (state.result != CloudBackupUiState.Result.BACKUP_CREATED) {
                    state = awaitItem()
                    assertEquals(null, state.rewardedAdRequestId)
                }

                assertEquals(1, repository.createCalls)
            }
        }

    @Test
    fun dismissedRewardedAdDoesNotCreateBackup() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                confirmation.eventSink(confirmCreate(confirmation))
                var awaitingAd = awaitItem()
                while (awaitingAd.rewardedAdRequestId == null) awaitingAd = awaitItem()
                val requestId = requireNotNull(awaitingAd.rewardedAdRequestId)

                awaitingAd.eventSink(
                    CloudBackupUiState.Event.RewardedAdFinished(requestId, RewardedAdResult.DISMISSED),
                )
                val dismissed = awaitItem()

                assertEquals(null, dismissed.rewardedAdRequestId)
                assertEquals(0, repository.createCalls)
            }
        }

    @Test
    fun restoreIsIgnoredWhileRewardedAdIsActive() =
        runTest {
            val repository = FakeCloudBackupRepository(existing = BackupMetadata(1, "now"))
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                confirmation.eventSink(confirmCreate(confirmation))
                var awaitingAd = awaitItem()
                while (awaitingAd.rewardedAdRequestId == null) awaitingAd = awaitItem()

                awaitingAd.eventSink(CloudBackupUiState.Event.RestoreBackup)
                yield()

                expectNoEvents()
                assertFalse(awaitingAd.showRestoreConfirmation)
                assertEquals(0, repository.restoreCalls)
            }
        }

    @Test
    fun failedRewardedAdShowsUnavailableMessageAndCreatesBackup() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus == PremiumStatus.UNKNOWN) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                confirmation.eventSink(confirmCreate(confirmation))
                var awaitingAd = awaitItem()
                while (awaitingAd.rewardedAdRequestId == null) awaitingAd = awaitItem()
                val requestId = requireNotNull(awaitingAd.rewardedAdRequestId)

                awaitingAd.eventSink(
                    CloudBackupUiState.Event.RewardedAdFinished(requestId, RewardedAdResult.FAILED),
                )
                var completed = awaitItem()
                while (completed.result != CloudBackupUiState.Result.BACKUP_CREATED) completed = awaitItem()

                assertEquals(CloudBackupUiState.Effect.ShowAdUnavailableSnackbar, completed.effect)
                assertEquals(1, repository.createCalls)
            }
        }

    @Test
    fun startupRestoreRestoresImmediatelyAndOpensHome() =
        runTest {
            val repository = FakeCloudBackupRepository(existing = BackupMetadata(1, "now"))
            val screen =
                CloudBackupScreen(
                    entryPoint = CloudBackupScreen.EntryPoint.STARTUP,
                    backupCount = 1,
                    backupUpdatedAt = "now",
                )
            val navigator = FakeNavigator(screen)
            val reconciler = RecordingReconciler()
            val presenter = CloudBackupPresenter(screen, navigator, repository, reconciler)

            presenter.test {
                awaitItem().eventSink(CloudBackupUiState.Event.RestoreBackup)

                assertEquals(HomeScreen, navigator.awaitResetRoot().newRoot)
                assertEquals(1, repository.restoreCalls)
                assertEquals(1, reconciler.reconcileCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun startupCanContinueToConfiguredFallback() =
        runTest {
            val screen =
                CloudBackupScreen(
                    entryPoint = CloudBackupScreen.EntryPoint.STARTUP,
                    fallback = CloudBackupScreen.Fallback.ONBOARDING,
                )
            val navigator = FakeNavigator(screen)
            val presenter = CloudBackupPresenter(screen, navigator, FakeCloudBackupRepository())

            presenter.test {
                awaitItem().eventSink(CloudBackupUiState.Event.StartFresh)

                assertEquals(OnboardingScreen, navigator.awaitResetRoot().newRoot)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun unknownConfirmedBackupWaitsThenPremiumCreatesExactlyOnceWithoutAd() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val premiumRepository = ChangingPremiumRepository(PremiumStatus.UNKNOWN)
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository, premiumRepository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading) state = awaitItem()
                assertEquals(PremiumStatus.UNKNOWN, state.premiumStatus)
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                val confirm = confirmCreate(confirmation, adConsent = false)
                confirmation.eventSink(confirm)
                confirmation.eventSink(confirm)

                state = awaitItem()
                assertTrue(state.awaitingPremiumForCreateBackup)
                assertEquals(null, state.rewardedAdRequestId)
                assertEquals(0, repository.createCalls)
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                state.eventSink(confirm)

                premiumRepository.currentStatus.value = PremiumStatus.PREMIUM
                while (state.result != CloudBackupUiState.Result.BACKUP_CREATED) {
                    state = awaitItem()
                    assertEquals(null, state.rewardedAdRequestId)
                }
                assertFalse(state.showCreateBackupConfirmation)
                assertFalse(state.awaitingPremiumForCreateBackup)
                state.eventSink(confirm)
                yield()
                expectNoEvents()
                assertEquals(1, repository.createCalls)
            }
        }

    @Test
    fun unknownToFreeRequiresFreshExplicitAdConsent() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val premiumRepository = ChangingPremiumRepository(PremiumStatus.UNKNOWN)
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository, premiumRepository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                val neutralConfirm = confirmCreate(confirmation, adConsent = false)
                confirmation.eventSink(neutralConfirm)

                state = awaitItem()
                assertTrue(state.awaitingPremiumForCreateBackup)
                premiumRepository.currentStatus.value = PremiumStatus.FREE
                while (state.premiumStatus != PremiumStatus.FREE || state.awaitingPremiumForCreateBackup) {
                    state = awaitItem()
                    assertEquals(null, state.rewardedAdRequestId)
                }
                assertTrue(state.showCreateBackupConfirmation)
                assertEquals(0, repository.createCalls)

                // A late/double tap from the neutral confirmation cannot consent to an ad.
                state.eventSink(neutralConfirm)
                yield()
                expectNoEvents()
                assertEquals(0, repository.createCalls)

                val adConfirm = confirmCreate(state, adConsent = true)
                state.eventSink(adConfirm)
                state.eventSink(adConfirm)
                while (state.rewardedAdRequestId == null) state = awaitItem()
                val requestId = requireNotNull(state.rewardedAdRequestId)
                assertFalse(state.showCreateBackupConfirmation)
                assertEquals(0, repository.createCalls)

                state.eventSink(CloudBackupUiState.Event.RewardedAdFinished(requestId, RewardedAdResult.REWARDED))
                while (state.result != CloudBackupUiState.Result.BACKUP_CREATED) state = awaitItem()
                assertEquals(1, repository.createCalls)
                assertEquals(null, state.rewardedAdRequestId)
            }
        }

    @Test
    fun cancelWaitingForEntitlementPreventsLaterPremiumBackup() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val premiumRepository = ChangingPremiumRepository(PremiumStatus.UNKNOWN)
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository, premiumRepository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val confirmation = awaitItem()
                val confirm = confirmCreate(confirmation, adConsent = false)
                confirmation.eventSink(confirm)
                state = awaitItem()
                assertTrue(state.awaitingPremiumForCreateBackup)
                state.eventSink(CloudBackupUiState.Event.DismissCreateBackupConfirmation(confirm.confirmationId))

                state = awaitItem()
                while (state.showCreateBackupConfirmation || state.awaitingPremiumForCreateBackup) {
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                    state = awaitItem()
                }
                assertEquals(null, state.rewardedAdRequestId)
                assertEquals(0, repository.createCalls)
                premiumRepository.currentStatus.value = PremiumStatus.PREMIUM
                while (state.premiumStatus != PremiumStatus.PREMIUM) {
                    state = awaitItem()
                    assertFalse(state.showCreateBackupConfirmation)
                    assertFalse(state.awaitingPremiumForCreateBackup)
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                }
                state.eventSink(confirm)
                // A new dialog is the observable barrier after the stale event.
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                do {
                    state = awaitItem()
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                    assertFalse(state.awaitingPremiumForCreateBackup)
                } while (!state.showCreateBackupConfirmation)
                assertTrue(state.createBackupConfirmationId != confirm.confirmationId)
            }
        }

    @Test
    fun staleFreeConfirmationCannotApplyToNewDialog() =
        runTest {
            val repository = FakeCloudBackupRepository()
            val premiumRepository = ChangingPremiumRepository(PremiumStatus.FREE)
            val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository, premiumRepository)

            presenter.test {
                var state = awaitItem()
                while (state.isLoading || state.premiumStatus != PremiumStatus.FREE) state = awaitItem()
                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                val first = awaitItem()
                val stale = confirmCreate(first)
                first.eventSink(CloudBackupUiState.Event.DismissCreateBackupConfirmation(stale.confirmationId))
                state = awaitItem()
                while (state.showCreateBackupConfirmation) {
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                    state = awaitItem()
                }
                assertEquals(null, state.rewardedAdRequestId)
                assertEquals(0, repository.createCalls)

                state.eventSink(CloudBackupUiState.Event.CreateBackup)
                do {
                    state = awaitItem()
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                } while (!state.showCreateBackupConfirmation)
                val secondId = requireNotNull(state.createBackupConfirmationId)
                assertTrue(secondId != stale.confirmationId)
                state.eventSink(stale)
                state.eventSink(CloudBackupUiState.Event.DismissCreateBackupConfirmation(stale.confirmationId))
                // Observe every state until a deliberate entitlement change, not an emission count.
                premiumRepository.currentStatus.value = PremiumStatus.UNKNOWN
                do {
                    state = awaitItem()
                    assertEquals(secondId, state.createBackupConfirmationId)
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                } while (state.premiumStatus != PremiumStatus.UNKNOWN)

                premiumRepository.currentStatus.value = PremiumStatus.FREE
                do {
                    state = awaitItem()
                    assertEquals(secondId, state.createBackupConfirmationId)
                    assertEquals(null, state.rewardedAdRequestId)
                    assertEquals(0, repository.createCalls)
                } while (state.premiumStatus != PremiumStatus.FREE)

                state.eventSink(confirmCreate(state))
                while (state.rewardedAdRequestId == null) state = awaitItem()
                assertFalse(state.showCreateBackupConfirmation)
                assertEquals(0, repository.createCalls)
            }
        }

    @Test
    fun settingsRestoreNeedsNoAdOrPremiumEntitlement() =
        runTest {
            for (status in listOf(PremiumStatus.UNKNOWN, PremiumStatus.PREMIUM)) {
                val repository = FakeCloudBackupRepository(existing = BackupMetadata(1, "now"))
                val premiumRepository = ChangingPremiumRepository(status)
                val presenter = presenter(CloudBackupScreen.EntryPoint.SETTINGS, repository, premiumRepository)

                presenter.test {
                    var state = awaitItem()
                    while (state.isLoading || state.premiumStatus != status) state = awaitItem()
                    state.eventSink(CloudBackupUiState.Event.RestoreBackup)
                    val confirmation = awaitItem()
                    assertTrue(confirmation.showRestoreConfirmation)
                    confirmation.eventSink(CloudBackupUiState.Event.ConfirmRestore)
                    confirmation.eventSink(CloudBackupUiState.Event.ConfirmRestore)
                    while (state.result != CloudBackupUiState.Result.RESTORED) {
                        state = awaitItem()
                        assertEquals(null, state.rewardedAdRequestId)
                    }
                    assertEquals(1, repository.restoreCalls)
                }
            }
        }

    @Test
    fun startupRestoreIsAdFreeBeforeEntitlementResolves() =
        runTest {
            val repository = FakeCloudBackupRepository(existing = BackupMetadata(1, "now"))
            val screen = CloudBackupScreen(entryPoint = CloudBackupScreen.EntryPoint.STARTUP, backupCount = 1)
            val navigator = FakeNavigator(screen)
            val presenter =
                CloudBackupPresenter(
                    screen,
                    navigator,
                    repository,
                    premiumRepository = ChangingPremiumRepository(PremiumStatus.UNKNOWN),
                )

            presenter.test {
                val state = awaitItem()
                assertEquals(PremiumStatus.UNKNOWN, state.premiumStatus)
                assertEquals(null, state.rewardedAdRequestId)
                state.eventSink(CloudBackupUiState.Event.RestoreBackup)
                assertEquals(HomeScreen, navigator.awaitResetRoot().newRoot)
                assertEquals(1, repository.restoreCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun confirmCreate(
        state: CloudBackupUiState,
        adConsent: Boolean = state.premiumStatus == PremiumStatus.FREE,
    ) = CloudBackupUiState.Event.ConfirmCreateBackup(requireNotNull(state.createBackupConfirmationId), adConsent)

    private fun presenter(
        entryPoint: CloudBackupScreen.EntryPoint,
        repository: CloudBackupRepository,
        premiumRepository: PremiumRepository = NoOpPremiumRepository,
    ): CloudBackupPresenter {
        val screen = CloudBackupScreen(entryPoint = entryPoint)
        return CloudBackupPresenter(screen, FakeNavigator(screen), repository, premiumRepository = premiumRepository)
    }
}

private class RecordingReconciler : DeadlineReminderReconciler {
    override val schedulingHealth: StateFlow<DeadlineReminderSchedulingHealth> =
        MutableStateFlow(DeadlineReminderSchedulingHealth())
    var reconcileCalls = 0

    override suspend fun reconcileAll() {
        reconcileCalls += 1
    }
}

private object PremiumUserRepository : PremiumRepository {
    override val status: Flow<PremiumStatus> = MutableStateFlow(PremiumStatus.PREMIUM)

    override suspend fun isPremium(): Boolean = true

    override suspend fun productPrice(): String? = null

    override suspend fun purchase(): PremiumPurchaseResult = PremiumPurchaseResult.PURCHASED

    override suspend fun restore(): PremiumStatus = PremiumStatus.PREMIUM
}

private class ChangingPremiumRepository(
    initialStatus: PremiumStatus
) : PremiumRepository {
    val currentStatus = MutableStateFlow(initialStatus)
    override val status: Flow<PremiumStatus> = currentStatus

    override suspend fun isPremium(): Boolean = currentStatus.value == PremiumStatus.PREMIUM

    override suspend fun productPrice(): String? = null

    override suspend fun purchase(): PremiumPurchaseResult = PremiumPurchaseResult.FAILED

    override suspend fun restore(): PremiumStatus = currentStatus.value
}

private class FakeCloudBackupRepository(
    private var existing: BackupMetadata? = null,
) : CloudBackupRepository {
    override val isSupported = true
    var createCalls = 0
    var restoreCalls = 0

    override suspend fun hasLocalData(): Boolean = true

    override suspend fun findBackup(): BackupMetadata? = existing

    override suspend fun createBackup(): BackupMetadata =
        BackupMetadata(3, "created").also {
            createCalls += 1
            existing = it
        }

    override suspend fun restoreBackup(): BackupMetadata? {
        restoreCalls += 1
        return existing
    }
}
