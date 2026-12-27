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

import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.feature.home.HomeScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class HomePresenterInitialCreationFlowTest {
    @Test
    fun emptyListCreatesInitialBandalartAndOpensCreationSheet() =
        runTest {
            val initial = emptyBandalart(10L)
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = emptyList(),
                    createdBandalart = initial,
                )
            val presenter = createPresenter(repository)

            presenter.test {
                var state = awaitItem()
                while (state.bottomSheet !is HomeScreen.BottomSheetState.BandalartList) {
                    state = awaitItem()
                }

                assertEquals(1, repository.createCalls)
                assertEquals(10L, state.bandalartData?.id)
                assertEquals(
                    HomeScreen.BottomSheetState.BandalartList(
                        currentBandalartId = 10L,
                        isCreationOptionsVisible = true,
                        replaceTargetBandalartId = 10L,
                    ),
                    state.bottomSheet,
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun directCreateFromInitialSheetClosesSheetAndShowsGuideWithoutCreatingAnother() =
        runTest {
            val initial = emptyBandalart(10L)
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = emptyList(),
                    createdBandalart = initial,
                )
            val presenter = createPresenter(repository)

            presenter.test {
                var state = awaitItem()
                while (state.bottomSheet !is HomeScreen.BottomSheetState.BandalartList) {
                    state = awaitItem()
                }

                state.eventSink(HomeScreen.Event.AddBandalart)

                while (state.effect != HomeScreen.Effect.ShowDirectCreateGuideSnackbar) {
                    state = awaitItem()
                }

                assertEquals(1, repository.createCalls)
                assertEquals(emptyList<Pair<Long, BandalartTemplateId>>(), repository.appliedTemplates)
                assertNull(state.bottomSheet)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun templateFromInitialSheetReplacesInitialBandalartWithoutCreatingAnother() =
        runTest {
            val initial = emptyBandalart(10L)
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = emptyList(),
                    createdBandalart = initial,
                )
            val presenter = createPresenter(repository)

            presenter.test {
                var state = awaitItem()
                while (state.bottomSheet !is HomeScreen.BottomSheetState.BandalartList) {
                    state = awaitItem()
                }

                state.eventSink(HomeScreen.Event.CreateBandalartFromTemplate(BandalartTemplateId.WORKOUT_HABIT_V1))

                while (state.effect != HomeScreen.Effect.ShowCreateSnackbar) {
                    state = awaitItem()
                }

                assertEquals(1, repository.createCalls)
                assertEquals(
                    listOf(10L to BandalartTemplateId.WORKOUT_HABIT_V1),
                    repository.appliedTemplates,
                )
                assertNull(state.bottomSheet)
                assertEquals(10L, state.templateRevealBandalartId)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun existingBandalartsDoNotAutoOpenCreationSheet() =
        runTest {
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = listOf(emptyBandalart(1L)),
                    recentBandalartId = 1L,
                )
            val presenter = createPresenter(repository)

            presenter.test {
                var state = awaitItem()
                while (state.bandalartData?.id != 1L) {
                    state = awaitItem()
                }

                assertNull(state.bottomSheet)
                assertEquals(0, repository.createCalls)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun createPresenter(repository: FakeBandalartRepository): HomePresenter =
        HomePresenter(
            navigator = FakeNavigator(HomeScreen),
            bandalartRepository = repository,
            bandalartSlotRepository = FakeBandalartSlotRepository(),
            inAppUpdateRepository = FakeInAppUpdateRepository(),
            settingsRepository = FakeSettingsRepository(),
        )

    private fun emptyBandalart(id: Long): BandalartEntity =
        BandalartEntity(
            id = id,
            mainColor = "#3FFFBA",
            subColor = "#111827",
            profileEmoji = null,
            title = "",
            description = null,
            dueDate = null,
            isCompleted = false,
            completionRatio = 0,
        )
}
