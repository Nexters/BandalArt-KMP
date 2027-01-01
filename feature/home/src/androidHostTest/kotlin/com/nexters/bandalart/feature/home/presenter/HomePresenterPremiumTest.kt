/*
 * Copyright 2027 easyhooon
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
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseResult
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.domain.repository.PremiumRepository
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.feature.home.HomeScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class HomePresenterPremiumTest {
    @Test
    fun premiumCreatesBeyondSlotsWithoutRewardedDialog() =
        runTest {
            val repository = repository()
            val slotRepository = FakeBandalartSlotRepository(maxSlots = 3)
            val premiumRepository = FakePremiumRepository(PremiumStatus.PREMIUM)

            presenter(repository, slotRepository, premiumRepository).test {
                awaitLoaded().eventSink(HomeScreen.Event.AddBandalart)
                val state = awaitCreated()

                assertNull(state.dialog)
                assertEquals(1, repository.createCalls)
                assertEquals(0, slotRepository.getCalls)
                assertEquals(0, slotRepository.expandCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun purchaseFromRewardedDialogCreatesSelectedTemplate() =
        runTest {
            val repository = repository()
            val slotRepository = FakeBandalartSlotRepository(maxSlots = 3)
            val premiumRepository = FakePremiumRepository(PremiumStatus.FREE)

            presenter(repository, slotRepository, premiumRepository).test {
                var state = awaitLoaded()
                state.eventSink(HomeScreen.Event.CreateBandalartFromTemplate(BandalartTemplateId.STUDY_PLAN_V1))
                state = awaitDialog()
                state.eventSink(HomeScreen.Event.PurchasePremium)
                awaitCreated()

                assertEquals(1, premiumRepository.purchaseCalls)
                assertEquals(listOf(BandalartTemplateId.STUDY_PLAN_V1), repository.createdTemplateIds)
                assertEquals(0, slotRepository.expandCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun cancelledPurchaseClosesDialogWithoutCreating() =
        runTest {
            val repository = repository()
            val slotRepository = FakeBandalartSlotRepository(maxSlots = 3)
            val premiumRepository =
                FakePremiumRepository(PremiumStatus.FREE, purchaseResult = PremiumPurchaseResult.CANCELLED)

            presenter(repository, slotRepository, premiumRepository).test {
                var state = awaitLoaded()
                state.eventSink(HomeScreen.Event.AddBandalart)
                state = awaitDialog()
                state.eventSink(HomeScreen.Event.PurchasePremium)
                do {
                    state = awaitItem()
                } while (state.dialog != null)
                yield()

                assertEquals(1, premiumRepository.purchaseCalls)
                assertEquals(0, repository.createCalls)
                assertNull(state.effect)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun productPriceIsExposedForPurchaseButtons() =
        runTest {
            val premiumRepository = FakePremiumRepository(PremiumStatus.FREE, price = "₩5,900")

            presenter(repository(), FakeBandalartSlotRepository(maxSlots = 3), premiumRepository).test {
                var state = awaitItem()
                while (state.premiumPrice == null) {
                    state = awaitItem()
                }

                assertEquals("₩5,900", state.premiumPrice)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun purchaseFromSettingsClosesSheetAndShowsPurchasedSnackbar() =
        runTest {
            val premiumRepository = FakePremiumRepository(PremiumStatus.FREE)

            presenter(repository(), FakeBandalartSlotRepository(maxSlots = 3), premiumRepository).test {
                val loaded = awaitLoaded()
                loaded.eventSink(HomeScreen.Event.OpenSettings)
                var state = awaitItem()
                while (state.bottomSheet != HomeScreen.BottomSheetState.Settings) {
                    state = awaitItem()
                }

                state.eventSink(HomeScreen.Event.PurchasePremium)
                while (state.effect != HomeScreen.Effect.ShowPremiumPurchasedSnackbar) {
                    state = awaitItem()
                }

                assertNull(state.bottomSheet)
                assertEquals(1, premiumRepository.purchaseCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun restoreResultsCloseSheetAndEmitMatchingSnackbar() =
        runTest {
            val cases =
                listOf(
                    PremiumStatus.PREMIUM to HomeScreen.Effect.ShowPremiumRestoredSnackbar,
                    PremiumStatus.FREE to HomeScreen.Effect.ShowPremiumNotFoundSnackbar,
                    PremiumStatus.UNKNOWN to HomeScreen.Effect.ShowPremiumRestoreFailedSnackbar,
                )

            for ((restoreResult, expectedEffect) in cases) {
                val premiumRepository =
                    FakePremiumRepository(
                        initialStatus = PremiumStatus.FREE,
                        restoreResult = restoreResult,
                    )

                presenter(repository(), FakeBandalartSlotRepository(maxSlots = 3), premiumRepository).test {
                    val loaded = awaitLoaded()
                    loaded.eventSink(HomeScreen.Event.OpenSettings)
                    var state = awaitItem()
                    while (state.bottomSheet != HomeScreen.BottomSheetState.Settings) {
                        state = awaitItem()
                    }

                    state.eventSink(HomeScreen.Event.RestorePremium)
                    while (state.effect != expectedEffect) {
                        state = awaitItem()
                    }

                    assertNull(state.bottomSheet)
                    cancelAndIgnoreRemainingEvents()
                }
            }
        }

    private class FakePremiumRepository(
        initialStatus: PremiumStatus,
        private val price: String? = "₩5,900",
        private val purchaseResult: PremiumPurchaseResult = PremiumPurchaseResult.PURCHASED,
        private val restoreResult: PremiumStatus = initialStatus,
    ) : PremiumRepository {
        private val statusFlow = MutableStateFlow(initialStatus)
        override val status: Flow<PremiumStatus> = statusFlow
        var purchaseCalls = 0
            private set

        override suspend fun isPremium(): Boolean = statusFlow.value == PremiumStatus.PREMIUM

        override suspend fun productPrice(): String? = price

        override suspend fun purchase(): PremiumPurchaseResult {
            purchaseCalls++
            if (purchaseResult == PremiumPurchaseResult.PURCHASED) statusFlow.value = PremiumStatus.PREMIUM
            return purchaseResult
        }

        override suspend fun restore(): PremiumStatus {
            if (restoreResult != PremiumStatus.UNKNOWN) statusFlow.value = restoreResult
            return restoreResult
        }
    }

    private fun presenter(
        repository: FakeBandalartRepository,
        slotRepository: FakeBandalartSlotRepository,
        premiumRepository: PremiumRepository,
    ) = HomePresenter(
        navigator = FakeNavigator(HomeScreen),
        bandalartRepository = repository,
        bandalartSlotRepository = slotRepository,
        inAppUpdateRepository = FakeInAppUpdateRepository(),
        settingsRepository = FakeSettingsRepository(),
        premiumRepository = premiumRepository,
    )

    private fun repository() =
        FakeBandalartRepository(
            initialBandalarts = List(3) { index -> bandalart(index + 1L) },
            recentBandalartId = 1L,
            createdBandalart = bandalart(4L),
        )

    private suspend fun ReceiveTurbine<HomeScreen.State>.awaitLoaded(): HomeScreen.State {
        var state = awaitItem()
        while (state.bandalartList.size != 3 || state.bandalartData?.id != 1L) {
            state = awaitItem()
        }
        return state
    }

    private suspend fun ReceiveTurbine<HomeScreen.State>.awaitDialog(): HomeScreen.State {
        var state = awaitItem()
        while (state.dialog != HomeScreen.DialogState.RewardedCreate) {
            state = awaitItem()
        }
        return state
    }

    private suspend fun ReceiveTurbine<HomeScreen.State>.awaitCreated(): HomeScreen.State {
        var state = awaitItem()
        while (state.bandalartData?.id != 4L || state.effect != HomeScreen.Effect.ShowCreateSnackbar) {
            state = awaitItem()
        }
        return state
    }

    private fun bandalart(id: Long) =
        BandalartEntity(
            id = id,
            mainColor = "#3FFFBA",
            subColor = "#111827",
            profileEmoji = "🎯",
            title = "반다라트 $id",
            description = null,
            dueDate = null,
            isCompleted = false,
            completionRatio = 0,
        )
}
