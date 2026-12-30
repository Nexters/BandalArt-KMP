/*
 * Copyright 2025 easyhooon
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

package com.nexters.bandalart.core.data.repository

import com.nexters.bandalart.core.common.Language
import com.nexters.bandalart.core.common.Locale
import com.nexters.bandalart.core.data.mapper.toDto
import com.nexters.bandalart.core.data.mapper.toEntity
import com.nexters.bandalart.core.database.BandalartDao
import com.nexters.bandalart.core.database.entity.BandalartCellDBEntity
import com.nexters.bandalart.core.database.entity.BandalartCellWithChildrenDto
import com.nexters.bandalart.core.database.entity.BandalartDBEntity
import com.nexters.bandalart.core.database.entity.CreateBandalartDto
import com.nexters.bandalart.core.database.entity.CreateBandalartSubGoalDto
import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.domain.entity.UpdateBandalartEmojiEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartMainCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartSubCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartTaskCellEntity
import com.nexters.bandalart.core.domain.notification.DeadlineReminderReconciler
import com.nexters.bandalart.core.domain.policy.DailyResetDateProvider
import com.nexters.bandalart.core.domain.template.BandalartTemplateCatalog
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.core.domain.template.BandalartTemplateLanguage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("BandalartRepository 테스트")
class DefaultBandalartRepositoryTest {
    private lateinit var bandalartRepository: DefaultBandalartRepository
    private lateinit var mockBandalartDao: BandalartDao
    private lateinit var mockBandalartDataStore: BandalartDataStore

    @BeforeEach
    fun setUp() {
        mockBandalartDao = mockk()
        mockBandalartDataStore = mockk()
        coEvery { mockBandalartDao.applyDueDailyResets(any()) } returns emptyList()
        coEvery { mockBandalartDao.getPendingCompletionResetSyncIds() } returns emptyList()
        bandalartRepository =
            DefaultBandalartRepository(
                bandalartDataStore = mockBandalartDataStore,
                bandalartDao = mockBandalartDao,
                localeProvider = {
                    object : Locale {
                        override val language = Language.KOREAN
                    }
                },
            )
    }

    @Test
    fun dueDailyResetsSynchronizeCompletionHistoryAndReminders() =
        runTest {
            val reconciler = mockk<DeadlineReminderReconciler>()
            coEvery { mockBandalartDao.applyDueDailyResets("2026-09-15") } returns listOf(1L, 2L)
            coEvery { mockBandalartDao.getPendingCompletionResetSyncIds() } returns listOf(1L, 2L)
            coEvery { mockBandalartDao.clearCompletionResetSyncPending(listOf(1L, 2L)) } returns Unit
            coEvery { mockBandalartDataStore.markBandalartsIncomplete(setOf(1L, 2L)) } returns Unit
            coEvery { reconciler.reconcileAll() } returns Unit
            val repository =
                DefaultBandalartRepository(
                    bandalartDataStore = mockBandalartDataStore,
                    bandalartDao = mockBandalartDao,
                    deadlineReminderReconciler = reconciler,
                    dailyResetDateProvider = DailyResetDateProvider { LocalDate(2026, 9, 15) },
                )

            assertEquals(setOf(1L, 2L), repository.applyDueDailyResets())
            coVerify(exactly = 1) { mockBandalartDataStore.markBandalartsIncomplete(setOf(1L, 2L)) }
            coVerify(exactly = 1) { mockBandalartDao.clearCompletionResetSyncPending(listOf(1L, 2L)) }
            coVerify(exactly = 1) { reconciler.reconcileAll() }
        }

    @Test
    fun pendingCompletionHistorySyncIsRetriedAfterDataStoreFailure() =
        runTest {
            val reconciler = mockk<DeadlineReminderReconciler>()
            coEvery { mockBandalartDao.applyDueDailyResets(any()) } returnsMany
                listOf(listOf(1L), emptyList())
            coEvery { mockBandalartDao.getPendingCompletionResetSyncIds() } returns listOf(1L)
            coEvery { mockBandalartDataStore.markBandalartsIncomplete(setOf(1L)) } throws
                IllegalStateException("temporary write failure") andThen Unit
            coEvery { mockBandalartDao.clearCompletionResetSyncPending(listOf(1L)) } returns Unit
            coEvery { reconciler.reconcileAll() } returns Unit
            val repository =
                DefaultBandalartRepository(
                    bandalartDataStore = mockBandalartDataStore,
                    bandalartDao = mockBandalartDao,
                    deadlineReminderReconciler = reconciler,
                )

            val firstAttempt = runCatching { repository.applyDueDailyResets() }
            val secondAttempt = repository.applyDueDailyResets()

            assertFalse(firstAttempt.isSuccess)
            assertEquals(emptySet<Long>(), secondAttempt)
            coVerify(exactly = 2) { mockBandalartDataStore.markBandalartsIncomplete(setOf(1L)) }
            coVerify(exactly = 1) { mockBandalartDao.clearCompletionResetSyncPending(listOf(1L)) }
            coVerify(exactly = 1) { reconciler.reconcileAll() }
        }

    @Test
    @DisplayName("템플릿 ID를 원자 생성용 DB draft로 변환해야 한다")
    fun createBandalartFromTemplate() =
        runTest {
            val template = BandalartTemplateCatalog.find(BandalartTemplateId.STUDY_PLAN_V1)
            val expectedDto =
                CreateBandalartDto(
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                    mainColor = template.id.mainColor,
                    subGoals =
                        template.subGoals.map { subGoal ->
                            CreateBandalartSubGoalDto(subGoal.title, subGoal.tasks)
                        },
                )
            val stored =
                BandalartDBEntity(
                    id = 7L,
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                )
            coEvery { mockBandalartDao.createBandalartTree(expectedDto, any()) } returns 7L
            coEvery { mockBandalartDao.getBandalart(7L) } returns stored

            val result = bandalartRepository.createBandalart(BandalartTemplateId.STUDY_PLAN_V1)

            assertEquals(stored.toEntity(), result)
            coVerify(exactly = 1) { mockBandalartDao.createBandalartTree(expectedDto, any()) }
        }

    @Test
    @DisplayName("습관형 템플릿은 dailyResetEnabled=true와 오늘 날짜 anchor로 생성해야 한다")
    fun createBandalartFromRoutineTemplate() =
        runTest {
            val fixedToday = LocalDate(2026, 12, 28)
            val repository =
                DefaultBandalartRepository(
                    bandalartDataStore = mockBandalartDataStore,
                    bandalartDao = mockBandalartDao,
                    dailyResetDateProvider = DailyResetDateProvider { fixedToday },
                    localeProvider = {
                        object : Locale {
                            override val language = Language.KOREAN
                        }
                    },
                )
            val template = BandalartTemplateCatalog.find(BandalartTemplateId.DAILY_ROUTINE_V1)
            val expectedDto =
                CreateBandalartDto(
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                    mainColor = template.id.mainColor,
                    subGoals =
                        template.subGoals.map { subGoal ->
                            CreateBandalartSubGoalDto(subGoal.title, subGoal.tasks)
                        },
                    dailyResetEnabled = true,
                )
            val stored =
                BandalartDBEntity(
                    id = 9L,
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                    dailyResetEnabled = true,
                    lastDailyResetDate = "2026-12-28",
                )
            coEvery { mockBandalartDao.createBandalartTree(expectedDto, "2026-12-28") } returns 9L
            coEvery { mockBandalartDao.getBandalart(9L) } returns stored

            val result = repository.createBandalart(BandalartTemplateId.DAILY_ROUTINE_V1)

            assertEquals(stored.toEntity(), result)
            coVerify(exactly = 1) { mockBandalartDao.createBandalartTree(expectedDto, "2026-12-28") }
        }

    @Test
    @DisplayName("현재 로케일에 맞는 언어로 템플릿 반다라트를 생성해야 한다")
    fun createBandalartFromLocalizedTemplate() =
        runTest {
            val localizedRepository =
                DefaultBandalartRepository(
                    bandalartDataStore = mockBandalartDataStore,
                    bandalartDao = mockBandalartDao,
                    localeProvider = {
                        object : Locale {
                            override val language = Language.GERMAN
                        }
                    },
                )
            val template =
                BandalartTemplateCatalog.find(
                    id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
                    language = BandalartTemplateLanguage.GERMAN,
                )
            val expectedDto =
                CreateBandalartDto(
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                    mainColor = template.id.mainColor,
                    subGoals =
                        template.subGoals.map { subGoal ->
                            CreateBandalartSubGoalDto(subGoal.title, subGoal.tasks)
                        },
                )
            val stored =
                BandalartDBEntity(
                    id = 8L,
                    title = template.title,
                    profileEmoji = template.profileEmoji,
                )
            coEvery { mockBandalartDao.createBandalartTree(expectedDto, any()) } returns 8L
            coEvery { mockBandalartDao.getBandalart(8L) } returns stored

            val result = localizedRepository.createBandalart(BandalartTemplateId.NEW_YEAR_GOALS_V1)

            assertEquals(stored.toEntity(), result)
            coVerify(exactly = 1) { mockBandalartDao.createBandalartTree(expectedDto, any()) }
        }

    @Nested
    @DisplayName("반다라트 셀 업데이트 테스트")
    inner class BandalartCellUpdateTest {
        @Test
        @DisplayName("메인 셀을 전체 필드로 업데이트할 수 있어야 한다")
        fun testUpdateBandalartMainCell() =
            runTest {
                // given
                val bandalartId = 1L
                val cellId = 2L
                val updateEntity =
                    UpdateBandalartMainCellEntity(
                        title = "Updated Title",
                        description = "Updated Description",
                        dueDate = "2025-12-31T23:59:59",
                        profileEmoji = "😎",
                        mainColor = "#FF0000",
                        subColor = "#00FF00",
                    )

                coEvery { mockBandalartDao.updateMainCellWithDto(any(), any()) } returns Unit

                // when
                bandalartRepository.updateBandalartMainCell(bandalartId, cellId, updateEntity)

                // then
                coVerify { mockBandalartDao.updateMainCellWithDto(cellId, updateEntity.toDto()) }
            }

        @Test
        @DisplayName("서브 셀을 부분 필드로 업데이트할 수 있어야 한다")
        fun testUpdateBandalartSubCell() =
            runTest {
                // given
                val bandalartId = 1L
                val cellId = 2L
                val updateEntity =
                    UpdateBandalartSubCellEntity(
                        title = "Updated Sub Cell",
                        description = "Sub Cell Description",
                        dueDate = "2025-10-15T12:00:00",
                    )

                coEvery { mockBandalartDao.updateSubCellWithDto(any(), any()) } returns Unit

                // when
                bandalartRepository.updateBandalartSubCell(bandalartId, cellId, updateEntity)

                // then
                coVerify { mockBandalartDao.updateSubCellWithDto(cellId, updateEntity.toDto()) }
            }

        @Test
        @DisplayName("태스크 셀을 완료 상태와 함께 업데이트할 수 있어야 한다")
        fun testUpdateBandalartTaskCell() =
            runTest {
                // given
                val bandalartId = 1L
                val cellId = 2L
                val updateEntity =
                    UpdateBandalartTaskCellEntity(
                        title = "Task Cell Title",
                        description = "Task Description",
                        dueDate = "2025-08-01T10:00:00",
                        isCompleted = true,
                    )

                coEvery { mockBandalartDao.updateTaskCellWithDto(any(), any(), any(), any()) } returns Unit

                // when
                bandalartRepository.updateBandalartTaskCell(bandalartId, cellId, updateEntity)

                // then
                coVerify { mockBandalartDao.updateTaskCellWithDto(cellId, updateEntity.toDto(), any(), any()) }
            }

        @Test
        @DisplayName("반다라트 이모지를 업데이트할 수 있어야 한다")
        fun testUpdateBandalartEmoji() =
            runTest {
                // given
                val bandalartId = 1L
                val cellId = 2L
                val updateEntity = UpdateBandalartEmojiEntity(profileEmoji = "😎")

                coEvery { mockBandalartDao.updateEmojiWithDto(any(), any()) } returns Unit

                // when
                bandalartRepository.updateBandalartEmoji(bandalartId, cellId, updateEntity)

                // then
                coVerify { mockBandalartDao.updateEmojiWithDto(cellId, updateEntity.toDto()) }
            }
    }

    @Nested
    @DisplayName("반다라트 삭제 및 조회 테스트")
    inner class BandalartDeletionAndRetrievalTest {
        @Test
        @DisplayName("특정 반다라트를 삭제할 수 있어야 한다")
        fun testDeleteBandalart() =
            runTest {
                // given
                val bandalartId = 1L
                val mockMainCell =
                    mockk<BandalartCellDBEntity> {
                        every { id } returns 2L
                    }
                val mockMainCellWithChildren =
                    mockk<BandalartCellWithChildrenDto> {
                        every { cell } returns mockMainCell
                    }

                coEvery { mockBandalartDao.getBandalartMainCell(bandalartId) } returns mockMainCellWithChildren
                coEvery { mockBandalartDao.deleteCellOrReset(any()) } returns Unit

                // when
                bandalartRepository.deleteBandalart(bandalartId)

                // then
                coVerify { mockBandalartDao.getBandalartMainCell(bandalartId) }
                coVerify { mockBandalartDao.deleteCellOrReset(2L) }
            }

        @Test
        @DisplayName("특정 반다라트를 조회할 수 있어야 한다")
        fun testGetBandalart() =
            runTest {
                // given
                val bandalartId = 1L
                val mockBandalartDbEntity = BandalartDBEntity(id = bandalartId)

                coEvery { mockBandalartDao.getBandalart(bandalartId) } returns mockBandalartDbEntity

                // when
                val result = bandalartRepository.getBandalart(bandalartId)

                // then
                assertEquals(mockBandalartDbEntity.toEntity(), result)
                coVerify { mockBandalartDao.getBandalart(bandalartId) }
            }

        @Test
        @DisplayName("메인 셀을 조회할 수 있어야 한다")
        fun testGetBandalartMainCell() =
            runTest {
                // given
                val bandalartId = 1L
                val mockMainCell = BandalartCellDBEntity(id = 2L, bandalartId = bandalartId)
                val mockMainCellWithChildren =
                    BandalartCellWithChildrenDto(
                        cell = mockMainCell,
                        children = emptyList(),
                    )

                coEvery { mockBandalartDao.getBandalartMainCell(bandalartId) } returns mockMainCellWithChildren

                // when
                val result = bandalartRepository.getBandalartMainCell(bandalartId)

                // then
                assertEquals(mockMainCell.toEntity(), result)
                coVerify { mockBandalartDao.getBandalartMainCell(bandalartId) }
            }

        @Test
        @DisplayName("자식 셀들을 조회할 수 있어야 한다")
        fun testGetChildCells() =
            runTest {
                // given
                val parentId = 1L
                val mockChildCells =
                    listOf(
                        BandalartCellDBEntity(
                            id = 2L,
                            bandalartId = 1L,
                            parentId = parentId,
                            title = "Child Cell 1",
                            description = "Description 1",
                            dueDate = "2025-10-15T12:00:00",
                            isCompleted = false,
                        ),
                        BandalartCellDBEntity(
                            id = 3L,
                            bandalartId = 1L,
                            parentId = parentId,
                            title = "Child Cell 2",
                            description = "Description 2",
                            dueDate = "2025-11-20T15:30:00",
                            isCompleted = true,
                        ),
                    )

                coEvery { mockBandalartDao.getChildCells(parentId) } returns mockChildCells

                // when
                val result = bandalartRepository.getChildCells(parentId)

                // then
                assertEquals(mockChildCells.map { it.toEntity() }, result)
                coVerify { mockBandalartDao.getChildCells(parentId) }
            }
    }

    @Nested
    @DisplayName("이전 반다라트 관리 테스트")
    inner class PreviousBandalartManagementTest {
        @Test
        @DisplayName("이전 반다라트 목록을 조회할 수 있어야 한다")
        fun testGetPrevBandalartList() =
            runTest {
                // given
                val mockPrevBandalartList =
                    listOf(
                        Pair(1L, true),
                        Pair(2L, false),
                    )

                coEvery { mockBandalartDataStore.getPrevBandalartList() } returns mockPrevBandalartList

                // when
                val result = bandalartRepository.getPrevBandalartList()

                // then
                assertEquals(mockPrevBandalartList, result)
                coVerify { mockBandalartDataStore.getPrevBandalartList() }
            }

        @Test
        @DisplayName("반다라트 ID를 업서트할 수 있어야 한다")
        fun testUpsertBandalartId() =
            runTest {
                // given
                val bandalartId = 1L
                val isCompleted = true

                coEvery { mockBandalartDataStore.upsertBandalartId(bandalartId, isCompleted) } returns Unit

                // when
                bandalartRepository.upsertBandalartId(bandalartId, isCompleted)

                // then
                coVerify { mockBandalartDataStore.upsertBandalartId(bandalartId, isCompleted) }
            }

        @Test
        @DisplayName("완료된 반다라트 ID를 확인할 수 있어야 한다")
        fun testCheckCompletedBandalartId() =
            runTest {
                // given
                val bandalartId = 1L
                val isCompleted = true

                coEvery { mockBandalartDataStore.checkCompletedBandalartId(bandalartId) } returns isCompleted

                // when
                val result = bandalartRepository.checkCompletedBandalartId(bandalartId)

                // then
                assertEquals(isCompleted, result)
                coVerify { mockBandalartDataStore.checkCompletedBandalartId(bandalartId) }
            }

        @Test
        @DisplayName("완료된 반다라트 ID를 삭제할 수 있어야 한다")
        fun testDeleteCompletedBandalartId() =
            runTest {
                // given
                val bandalartId = 1L

                coEvery { mockBandalartDataStore.deleteBandalartId(bandalartId) } returns Unit

                // when
                bandalartRepository.deleteCompletedBandalartId(bandalartId)

                // then
                coVerify { mockBandalartDataStore.deleteBandalartId(bandalartId) }
            }
    }
}
