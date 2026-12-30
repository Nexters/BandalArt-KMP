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

import com.nexters.bandalart.core.common.Language
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.model.CellType
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HomePresenterStreakRoutineDiscoverabilityTest {
    @Test
    fun mainCellBottomSheetSavesDailyResetOnlyWhenChanged() =
        runTest {
            val mainCell = cell(id = 10L, parentId = null)
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = listOf(bandalart(1L, dailyResetEnabled = false)),
                    mainCells = mapOf(1L to mainCell),
                )

            presenter(repository).test {
                var state = awaitItem()
                while (state.bandalartData?.id != 1L) state = awaitItem()

                state.eventSink(HomeScreen.Event.OpenCell(CellType.MAIN, false, mainCell))
                do {
                    state = awaitItem()
                } while (state.bottomSheet !is HomeScreen.BottomSheetState.Cell)

                // 켰다가 다시 끄면 변경 없음으로 간주해 setDailyResetEnabled를 호출하지 않는다.
                state.eventSink(HomeScreen.Event.UpdateDailyResetDraft(true))
                state.eventSink(HomeScreen.Event.UpdateDailyResetDraft(false))
                state.eventSink(HomeScreen.Event.UpdateCellTitle("새 목표", Language.KOREAN))
                state.eventSink(HomeScreen.Event.SaveCell)
                do {
                    state = awaitItem()
                } while (state.bottomSheet != null)

                assertEquals(emptyList<Pair<Long, Boolean>>(), repository.dailyResetUpdates)

                // 켜고 저장하면 setDailyResetEnabled(1L, true)가 호출된다.
                state.eventSink(HomeScreen.Event.OpenCell(CellType.MAIN, false, mainCell))
                do {
                    state = awaitItem()
                } while (state.bottomSheet !is HomeScreen.BottomSheetState.Cell)

                state.eventSink(HomeScreen.Event.UpdateDailyResetDraft(true))
                state.eventSink(HomeScreen.Event.SaveCell)
                do {
                    state = awaitItem()
                } while (state.bottomSheet != null)

                assertEquals(listOf(1L to true), repository.dailyResetUpdates)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun firstTaskCompletionShowsStreakGuideFirstThenRoutineGuideOnNextCompletion() =
        runTest {
            val task1 = cell(id = 101L, parentId = 20L)
            val task2 = cell(id = 102L, parentId = 20L)
            val subCell = cell(id = 20L, parentId = 10L)
            val mainCell = cell(id = 10L, parentId = null)
            val repository =
                FakeBandalartRepository(
                    initialBandalarts = listOf(bandalart(1L, dailyResetEnabled = true)),
                    mainCells = mapOf(1L to mainCell),
                    childCells =
                        mapOf(
                            10L to listOf(subCell),
                            20L to listOf(task1, task2),
                        ),
                )
            val settingsRepository =
                FakeSettingsRepository(
                    initialFirstStreakGuideShown = false,
                    initialFirstRoutineCompletionGuideShown = false,
                )

            presenter(repository, settingsRepository = settingsRepository).test {
                var state = awaitItem()
                while (state.bandalartData?.id != 1L) state = awaitItem()

                // 첫 번째 완료: 스트릭 0 -> 1 안내가 우선 노출되고 루틴 안내는 다음 완료로 유보된다.
                state.eventSink(HomeScreen.Event.ToggleTaskCompletion(task1))
                val firstEffects = mutableListOf<HomeScreen.Effect>()
                while (!firstEffects.contains(HomeScreen.Effect.ShowFirstStreakGuideSnackbar)) {
                    state = awaitItem()
                    state.effect?.let { currentEffect ->
                        firstEffects += currentEffect
                        state.eventSink(HomeScreen.Event.ConsumeEffect)
                    }
                }
                assertEquals(1, settingsRepository.firstStreakGuideShownMarks)
                assertEquals(0, settingsRepository.firstRoutineCompletionGuideShownMarks)

                // 두 번째 완료: 루틴 표 최초 완료 안내가 1회 노출된다.
                state.eventSink(HomeScreen.Event.ToggleTaskCompletion(task2))
                val secondEffects = mutableListOf<HomeScreen.Effect>()
                while (!secondEffects.contains(HomeScreen.Effect.ShowFirstRoutineCompletionGuideSnackbar)) {
                    state = awaitItem()
                    state.effect?.let { currentEffect ->
                        secondEffects += currentEffect
                        state.eventSink(HomeScreen.Event.ConsumeEffect)
                    }
                }
                assertEquals(1, settingsRepository.firstRoutineCompletionGuideShownMarks)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun presenter(
        repository: FakeBandalartRepository,
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
    ) = HomePresenter(
        navigator = FakeNavigator(HomeScreen),
        bandalartRepository = repository,
        bandalartSlotRepository = FakeBandalartSlotRepository(),
        inAppUpdateRepository = FakeInAppUpdateRepository(),
        settingsRepository = settingsRepository,
    )

    private fun bandalart(
        id: Long,
        dailyResetEnabled: Boolean = false,
    ) = BandalartEntity(
        id = id,
        mainColor = "#3FFFBA",
        subColor = "#111827",
        profileEmoji = "🎯",
        title = "반다라트 $id",
        description = "설명 $id",
        dueDate = null,
        isCompleted = false,
        completionRatio = 0,
        dailyResetEnabled = dailyResetEnabled,
    )

    private fun cell(
        id: Long,
        parentId: Long?,
    ) = BandalartCellEntity(
        id = id,
        title = "셀 $id",
        description = "설명 $id",
        dueDate = null,
        isCompleted = false,
        parentId = parentId,
    )
}
