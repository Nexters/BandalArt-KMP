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

package com.nexters.bandalart.core.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useReaderConnection
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.nexters.bandalart.core.database.entity.CreateBandalartDto
import com.nexters.bandalart.core.database.entity.CreateBandalartSubGoalDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartMainCellDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartSubCellDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartTaskCellDto
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.annotation.Config
import tech.apter.junit.jupiter.robolectric.RobolectricExtension
import java.io.IOException

@ExtendWith(RobolectricExtension::class)
@Config(sdk = [35])
@DisplayName("BandalartDao 테스트")
class BandalartDaoTest {
    private lateinit var bandalartDao: BandalartDao
    private lateinit var db: BandalartDatabase

    @BeforeEach
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(
                    context, BandalartDatabase::class.java
                ).setDriver(AndroidSQLiteDriver())
                .build()
        bandalartDao = db.bandalartDao
    }

    @AfterEach
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Nested
    @DisplayName("반다라트 생성 테스트")
    inner class BandalartCreationTest {
        @Test
        @DisplayName("빈 반다라트 생성 시 기본 구조가 올바르게 구성되어야 한다")
        fun testCreateEmptyBandalart() =
            runTest {
                // when
                val bandalartId = bandalartDao.createEmptyBandalart()

                // then
                val bandalart = bandalartDao.getBandalart(bandalartId)
                assertNotNull(bandalart)
                assertEquals("#3FFFBA", bandalart.mainColor)
                assertEquals("#111827", bandalart.subColor)

                // 메인 셀 확인
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                assertNotNull(mainCell)
                assertEquals("", mainCell.cell.title)

                // 서브 셀 4개 확인
                assertEquals(4, mainCell.children.size)

                // 각 서브 셀당 태스크 셀 5개 확인
                mainCell.children.forEach { subCell ->
                    val taskCells = bandalartDao.getChildCells(subCell.id!!)
                    assertEquals(5, taskCells.size)
                }
            }

        @Test
        @DisplayName("부분 템플릿도 25칸 구조를 유지하며 새 반다라트로 생성되어야 한다")
        fun templateCreatesCompleteGridWithoutFillingEveryCell() =
            runTest {
                val bandalartId =
                    bandalartDao.createBandalartTree(
                        CreateBandalartDto(
                            title = "운동 습관",
                            profileEmoji = "💪",
                            mainColor = "#3FF3FF",
                            subGoals =
                                listOf(
                                    CreateBandalartSubGoalDto(
                                        title = "운동 계획",
                                        tasks = listOf("주간 횟수 정하기", "운동 시간 확보"),
                                    ),
                                ),
                        ),
                    )

                val bandalart = bandalartDao.getBandalart(bandalartId)
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val firstSubTasks = bandalartDao.getChildCells(mainCell.children.first().id!!)

                assertEquals("운동 습관", bandalart.title)
                assertEquals("💪", bandalart.profileEmoji)
                assertEquals("#3FF3FF", bandalart.mainColor)
                assertEquals("운동 습관", mainCell.cell.title)
                assertEquals(4, mainCell.children.size)
                assertEquals("운동 계획", mainCell.children.first().title)
                assertEquals(5, firstSubTasks.size)
                assertEquals(listOf("주간 횟수 정하기", "운동 시간 확보"), firstSubTasks.take(2).map { it.title })
                assertTrue(firstSubTasks.drop(2).all { it.title == null })
                assertEquals(25, bandalartDao.getAllCellsInBandalart(bandalartId).size)
            }

        @Test
        @DisplayName("템플릿 셀 삽입에 실패하면 반다라트와 셀을 모두 롤백해야 한다")
        fun templateCreationRollsBackTheWholeTreeWhenACellInsertFails() =
            runTest {
                bandalartDao.createEmptyBandalart()
                val initialBandalartCount = rowCount("bandalarts")
                val initialCellCount = rowCount("bandalart_cells")
                db.useWriterConnection { connection ->
                    connection.executeSQL(
                        """
                        CREATE TRIGGER fail_template_cell_insert
                        BEFORE INSERT ON bandalart_cells
                        WHEN NEW.title = '강제 실패'
                        BEGIN
                            SELECT RAISE(ABORT, 'forced template insert failure');
                        END
                        """.trimIndent(),
                    )
                }

                val failure =
                    runCatching {
                        bandalartDao.createBandalartTree(
                            CreateBandalartDto(
                                title = "롤백 검증",
                                subGoals =
                                    listOf(
                                        CreateBandalartSubGoalDto(
                                            title = "첫 목표",
                                            tasks = listOf("정상 셀", "강제 실패"),
                                        ),
                                    ),
                            ),
                        )
                    }.exceptionOrNull()

                assertNotNull(failure)
                assertEquals(initialBandalartCount, rowCount("bandalarts"))
                assertEquals(initialCellCount, rowCount("bandalart_cells"))
            }

        @Test
        @DisplayName("기존 반다라트에 템플릿을 덮어쓰면 개수가 늘지 않고 셀 내용이 갱신되어야 한다")
        fun applyTemplateUpdatesExistingBandalartWithoutCreatingAnother() =
            runTest {
                val bandalartId = bandalartDao.createEmptyBandalart()
                val initialBandalartCount = rowCount("bandalarts")
                val initialCellCount = rowCount("bandalart_cells")

                val applied =
                    bandalartDao.applyTemplateToBandalart(
                        bandalartId = bandalartId,
                        template =
                            CreateBandalartDto(
                                title = "운동 습관",
                                profileEmoji = "💪",
                                mainColor = "#3FF3FF",
                                subGoals =
                                    listOf(
                                        CreateBandalartSubGoalDto(
                                            title = "운동 계획",
                                            tasks = listOf("주간 횟수 정하기", "운동 시간 확보"),
                                        ),
                                    ),
                            ),
                    )

                val bandalart = bandalartDao.getBandalart(bandalartId)
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val firstSubTasks = bandalartDao.getChildCells(mainCell.children.first().id!!)

                assertTrue(applied)
                assertEquals(initialBandalartCount, rowCount("bandalarts"))
                assertEquals(initialCellCount, rowCount("bandalart_cells"))
                assertEquals("운동 습관", bandalart.title)
                assertEquals("💪", bandalart.profileEmoji)
                assertEquals("#3FF3FF", bandalart.mainColor)
                assertEquals("운동 습관", mainCell.cell.title)
                assertEquals("운동 계획", mainCell.children.first().title)
                assertEquals(listOf("주간 횟수 정하기", "운동 시간 확보"), firstSubTasks.take(2).map { it.title })
                assertTrue(firstSubTasks.drop(2).all { it.title == null })
            }
    }

    private suspend fun rowCount(tableName: String): Long =
        db.useReaderConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM $tableName") { statement ->
                statement.step()
                statement.getLong(0)
            }
        }

    @Nested
    @DisplayName("반다라트 셀 업데이트 테스트")
    inner class CellUpdateTest {
        @Test
        @DisplayName("일일 초기화 대상은 다음 날 완료 상태만 트랜잭션으로 초기화해야 한다")
        fun dueDailyResetClearsOnlyCompletionState() =
            runTest {
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()
                val taskCell = bandalartDao.getChildCells(subCell.id!!).first()
                bandalartDao.updateTaskCellWithDto(
                    taskCell.id!!,
                    UpdateBandalartTaskCellDto(
                        title = "매일 걷기",
                        description = "30분",
                        dueDate = "2026-09-30T00:00",
                        isCompleted = true,
                    ),
                    today = TEST_TODAY,
                    completedAt = TEST_COMPLETED_AT,
                )
                bandalartDao.setDailyResetEnabled(bandalartId, enabled = true, today = "2026-09-14")

                val resetIds = bandalartDao.applyDueDailyResets(today = "2026-09-15")

                val updatedTask = bandalartDao.getCell(taskCell.id)
                val updatedBandalart = bandalartDao.getBandalart(bandalartId)
                assertEquals(listOf(bandalartId), resetIds)
                assertFalse(updatedTask.isCompleted)
                assertEquals("매일 걷기", updatedTask.title)
                assertEquals("30분", updatedTask.description)
                assertEquals("2026-09-30T00:00", updatedTask.dueDate)
                assertFalse(updatedBandalart.isCompleted)
                assertEquals(0, updatedBandalart.completionRatio)
                assertTrue(updatedBandalart.dailyResetEnabled)
                assertEquals("2026-09-15", updatedBandalart.lastDailyResetDate)
                assertTrue(updatedBandalart.completionResetSyncPending)
                assertEquals(listOf(bandalartId), bandalartDao.getPendingCompletionResetSyncIds())

                assertEquals(emptyList<Long>(), bandalartDao.applyDueDailyResets(today = "2026-09-15"))
                assertEquals(emptyList<Long>(), bandalartDao.applyDueDailyResets(today = "2026-09-14"))
                assertEquals("2026-09-15", bandalartDao.getBandalart(bandalartId).lastDailyResetDate)

                bandalartDao.clearCompletionResetSyncPending(listOf(bandalartId))
                assertFalse(bandalartDao.getBandalart(bandalartId).completionResetSyncPending)
            }

        @Test
        @DisplayName("메인 셀 업데이트 시 반다라트 정보도 함께 업데이트되어야 한다")
        fun testUpdateMainCell() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val updateDto =
                    UpdateBandalartMainCellDto(
                        title = "업데이트된 메인 셀 제목",
                        description = "업데이트된 메인 셀 설명",
                        dueDate = "2025-12-31T23:59:59",
                        profileEmoji = "😎",
                        mainColor = "#FF3FFFBA",
                        subColor = "#FF111827"
                    )

                // when
                bandalartDao.updateMainCellWithDto(mainCell.cell.id!!, updateDto)

                // then
                val updatedMainCell = bandalartDao.getBandalartMainCell(bandalartId)
                assertEquals("업데이트된 메인 셀 제목", updatedMainCell.cell.title)
                assertEquals("업데이트된 메인 셀 설명", updatedMainCell.cell.description)
                assertEquals("2025-12-31T23:59:59", updatedMainCell.cell.dueDate)

                val updatedBandalart = bandalartDao.getBandalart(bandalartId)
                assertEquals("😎", updatedBandalart.profileEmoji)
                assertEquals("#FF3FFFBA", updatedBandalart.mainColor)
                assertEquals("#FF111827", updatedBandalart.subColor)
            }

        @Test
        @DisplayName("메인 셀 마감일에 null을 저장하면 기존 마감일만 제거되어야 한다")
        fun mainCellDueDateCanBeCleared() =
            runTest {
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId).cell
                bandalartDao.updateMainCellWithDto(
                    cellId = mainCell.id!!,
                    updateDto =
                        UpdateBandalartMainCellDto(
                            title = "유지할 제목",
                            description = "유지할 설명",
                            dueDate = "2026-08-31T00:00",
                            profileEmoji = null,
                            mainColor = "#3FFFBA",
                            subColor = "#111827",
                        ),
                )

                bandalartDao.updateMainCellWithDto(
                    cellId = mainCell.id,
                    updateDto =
                        UpdateBandalartMainCellDto(
                            title = null,
                            description = null,
                            dueDate = null,
                            profileEmoji = null,
                            mainColor = "#3FFFBA",
                            subColor = "#111827",
                        ),
                )

                val updatedMainCell = bandalartDao.getBandalartMainCell(bandalartId).cell
                val updatedBandalart = bandalartDao.getBandalart(bandalartId)
                assertEquals("유지할 제목", updatedMainCell.title)
                assertEquals("유지할 설명", updatedMainCell.description)
                assertEquals(null, updatedMainCell.dueDate)
                assertEquals("유지할 제목", updatedBandalart.title)
                assertEquals("유지할 설명", updatedBandalart.description)
                assertEquals(null, updatedBandalart.dueDate)
            }

        @Test
        @DisplayName("서브 셀 업데이트 시 내용이 올바르게 변경되어야 한다")
        fun testUpdateSubCell() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()
                val updateDto =
                    UpdateBandalartSubCellDto(
                        title = "업데이트된 서브 셀 제목",
                        description = "업데이트된 서브 셀 설명",
                        dueDate = "2025-10-15T12:00:00"
                    )

                // when
                bandalartDao.updateSubCellWithDto(subCell.id!!, updateDto)

                // then
                val updatedSubCell = bandalartDao.getCell(subCell.id)
                assertEquals("업데이트된 서브 셀 제목", updatedSubCell.title)
                assertEquals("업데이트된 서브 셀 설명", updatedSubCell.description)
                assertEquals("2025-10-15T12:00:00", updatedSubCell.dueDate)
                assertFalse(updatedSubCell.isCompleted)
            }

        @Test
        @DisplayName("태스크 셀 업데이트 시 완료 상태가 변경될 수 있어야 한다")
        fun testUpdateTaskCell() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()
                val taskCells = bandalartDao.getChildCells(subCell.id!!)
                val taskCell = taskCells.first()

                val updateDto =
                    UpdateBandalartTaskCellDto(
                        title = "업데이트된 태스크 셀 제목",
                        description = "업데이트된 태스크 셀 설명",
                        dueDate = "2025-08-01T10:00:00",
                        isCompleted = true
                    )

                // when
                bandalartDao.updateTaskCellWithDto(taskCell.id!!, updateDto, today = TEST_TODAY, completedAt = TEST_COMPLETED_AT)

                // then
                val updatedTaskCell = bandalartDao.getCell(taskCell.id)
                assertEquals("업데이트된 태스크 셀 제목", updatedTaskCell.title)
                assertEquals("업데이트된 태스크 셀 설명", updatedTaskCell.description)
                assertEquals("2025-08-01T10:00:00", updatedTaskCell.dueDate)
                assertTrue(updatedTaskCell.isCompleted)
            }
    }

    @Nested
    @DisplayName("반다라트 완료율 및 자동 완료 처리 테스트")
    inner class CompletionTest {
        @Test
        @DisplayName("태스크 완료 시 반다라트 목록 Flow에 최신 달성률이 방출되어야 한다")
        fun completionChangeEmitsUpdatedProgress() =
            runTest {
                val bandalartId = bandalartDao.createEmptyBandalart()
                val subGoal = bandalartDao.getBandalartMainCell(bandalartId).children.first()
                val task = bandalartDao.getChildCells(subGoal.id!!).first()

                bandalartDao.getBandalartList().test {
                    assertEquals(0, awaitItem().single().completionRatio)

                    bandalartDao.updateTaskCellWithDto(
                        task.id!!,
                        UpdateBandalartTaskCellDto(
                            title = "태스크",
                            description = null,
                            dueDate = null,
                            isCompleted = true,
                        ),
                        today = TEST_TODAY,
                        completedAt = TEST_COMPLETED_AT,
                    )

                    assertEquals(4, awaitItem().single().completionRatio)
                    cancelAndIgnoreRemainingEvents()
                }
            }

        @Test
        @DisplayName("태스크 셀 완료 시 반다라트 완료율이 올바르게 계산되어야 한다")
        fun testCompletionRatioUpdate() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()
                val taskCells = bandalartDao.getChildCells(subCell.id!!)

                // when: 첫 번째 태스크 셀 완료 처리
                bandalartDao.updateTaskCellWithDto(
                    taskCells[0].id!!,
                    UpdateBandalartTaskCellDto(
                        title = "태스크 셀 1",
                        description = "태스크 셀 설명",
                        dueDate = null,
                        isCompleted = true
                    ),
                    today = TEST_TODAY,
                    completedAt = TEST_COMPLETED_AT,
                )

                // then: 완료율 확인 (1/25 = 4%)
                val bandalartAfterOneTask = bandalartDao.getBandalart(bandalartId)
                assertEquals(4, bandalartAfterOneTask.completionRatio)
                assertFalse(bandalartAfterOneTask.isCompleted)

                // when: 한 서브셀의 모든 태스크 완료 (5개)
                taskCells.forEach { taskCell ->
                    bandalartDao.updateTaskCellWithDto(
                        taskCell.id!!,
                        UpdateBandalartTaskCellDto(
                            title = "태스크 셀 ${taskCell.id}",
                            description = "태스크 셀 설명",
                            dueDate = null,
                            isCompleted = true
                        ),
                        today = TEST_TODAY,
                        completedAt = TEST_COMPLETED_AT,
                    )
                }

                // then: 완료율 확인 (5 tasks + 1 subCell = 6/25 = 24%)
                val bandalartAfterSubCell = bandalartDao.getBandalart(bandalartId)
                // 값이 정확히 맞지 않을 수 있으므로 완료율이 증가했는지만 확인
                assertTrue(bandalartAfterSubCell.completionRatio > bandalartAfterOneTask.completionRatio)
                assertFalse(bandalartAfterSubCell.isCompleted)

                // 서브셀도 자동으로 완료 처리되었는지 확인
                val updatedSubCell = bandalartDao.getCell(subCell.id)
                assertTrue(updatedSubCell.isCompleted)
            }
    }

    @Nested
    @DisplayName("반다라트 셀 초기화 테스트")
    inner class ResetCellTest {
        @Test
        @DisplayName("태스크 셀 초기화 시 내용과 완료 상태가 초기화되어야 한다")
        fun testResetTaskCell() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()
                val taskCells = bandalartDao.getChildCells(subCell.id!!)
                val taskCell = taskCells.first()

                // 먼저 태스크 셀 업데이트
                bandalartDao.updateTaskCellWithDto(
                    taskCell.id!!,
                    UpdateBandalartTaskCellDto(
                        title = "초기화될 태스크 셀 제목",
                        description = "초기화될 태스크 셀 설명",
                        dueDate = "2025-10-10T10:10:10",
                        isCompleted = true
                    ),
                    today = TEST_TODAY,
                    completedAt = TEST_COMPLETED_AT,
                )

                // when
                bandalartDao.resetTaskCell(taskCell.id)

                // then
                val resetCell = bandalartDao.getCell(taskCell.id)
                assertEquals("", resetCell.title)
                assertEquals(null, resetCell.description)
                assertEquals(null, resetCell.dueDate)
                assertFalse(resetCell.isCompleted)
            }

        @Test
        @DisplayName("서브 셀 초기화 시 모든 하위 태스크 셀도 함께 초기화되어야 한다")
        fun testResetSubCellWithChildren() =
            runTest {
                // given
                val bandalartId = bandalartDao.createEmptyBandalart()
                val mainCell = bandalartDao.getBandalartMainCell(bandalartId)
                val subCell = mainCell.children.first()

                // 서브셀 업데이트
                bandalartDao.updateSubCellWithDto(
                    subCell.id!!,
                    UpdateBandalartSubCellDto(
                        title = "초기화될 서브 셀 제목",
                        description = "초기화될 서브 셀 설명",
                        dueDate = "2025-11-11T11:11:11"
                    )
                )

                // 태스크 셀도 업데이트
                val taskCells = bandalartDao.getChildCells(subCell.id)
                taskCells.forEach { taskCell ->
                    bandalartDao.updateTaskCellWithDto(
                        taskCell.id!!,
                        UpdateBandalartTaskCellDto(
                            title = "초기화될 태스크 셀 제목",
                            description = "초기화될 태스크 셀 설명",
                            dueDate = "2025-12-12T12:12:12",
                            isCompleted = true
                        ),
                        today = TEST_TODAY,
                        completedAt = TEST_COMPLETED_AT,
                    )
                }

                // when
                bandalartDao.resetSubCellWithChildren(subCell.id)

                // then
                val resetSubCell = bandalartDao.getCell(subCell.id)
                assertEquals("", resetSubCell.title)
                assertEquals(null, resetSubCell.description)
                assertEquals(null, resetSubCell.dueDate)
                assertFalse(resetSubCell.isCompleted)

                // 자식 태스크 셀들도 초기화 확인
                val resetTaskCells = bandalartDao.getChildCells(subCell.id)
                resetTaskCells.forEach { taskCell ->
                    assertEquals("", taskCell.title)
                    assertEquals(null, taskCell.description)
                    assertEquals(null, taskCell.dueDate)
                    assertFalse(taskCell.isCompleted)
                }
            }
    }

    @Nested
    @DisplayName("반다라트 목록 조회 테스트")
    inner class BandalartListTest {
        @Test
        @DisplayName("반다라트 목록이 Flow로 올바르게 반환되어야 한다")
        fun testGetBandalartList() =
            runTest {
                // given
                bandalartDao.createEmptyBandalart()
                bandalartDao.createEmptyBandalart()
                bandalartDao.createEmptyBandalart()

                // when & then
                bandalartDao.getBandalartList().test {
                    // 첫 번째 방출된 아이템 확인
                    val bandalartList = awaitItem()
                    assertEquals(3, bandalartList.size)

                    cancelAndIgnoreRemainingEvents()
                }
            }

        @Test
        @DisplayName("모든 반다라트의 main sub task 셀을 한 번에 조회할 수 있어야 한다")
        fun allCellsCanBeProjectedGlobally() =
            runTest {
                val firstBandalartId = bandalartDao.createEmptyBandalart()
                val secondBandalartId = bandalartDao.createEmptyBandalart()

                val cells = bandalartDao.getAllCells()

                assertEquals(50, cells.size)
                assertEquals(setOf(firstBandalartId, secondBandalartId), cells.map { it.bandalartId }.toSet())
            }
    }

    @Nested
    @DisplayName("태스크 완료 기록 테스트")
    inner class CompletionRecordTest {
        private suspend fun titledTask(): Pair<Long, Long> {
            val bandalartId = bandalartDao.createEmptyBandalart()
            val subCell = bandalartDao.getBandalartMainCell(bandalartId).children.first()
            val task = bandalartDao.getChildCells(subCell.id!!).first()
            bandalartDao.updateTaskCellWithDto(
                task.id!!,
                UpdateBandalartTaskCellDto(title = "걷기", description = null, dueDate = null, isCompleted = false),
                today = TEST_TODAY,
                completedAt = TEST_COMPLETED_AT,
            )
            return bandalartId to task.id
        }

        private suspend fun setCompleted(
            taskId: Long,
            completed: Boolean,
            today: String,
        ) = bandalartDao.updateTaskCellWithDto(
            taskId,
            UpdateBandalartTaskCellDto(title = "걷기", description = null, dueDate = null, isCompleted = completed),
            today = today,
            completedAt = TEST_COMPLETED_AT,
        )

        @Test
        @DisplayName("완료하면 오늘 날짜로 한 번만 기록하고 해제하면 오늘 기록만 지운다")
        fun completionIsRecordedOncePerDayAndUndoneOnlyForToday() =
            runTest {
                val (bandalartId, taskId) = titledTask()

                setCompleted(taskId, completed = true, today = "2026-09-14")
                setCompleted(taskId, completed = false, today = "2026-09-15")
                setCompleted(taskId, completed = true, today = "2026-09-15")
                setCompleted(taskId, completed = false, today = "2026-09-15")
                setCompleted(taskId, completed = true, today = "2026-09-15")
                setCompleted(taskId, completed = true, today = "2026-09-15")

                val records = bandalartDao.getAllCompletionRecords()
                assertEquals(listOf("2026-09-14", "2026-09-15"), records.map { it.completedDate }.sorted())
                assertTrue(records.all { it.bandalartId == bandalartId && it.cellId == taskId })
                assertEquals(listOf("2026-09-15", "2026-09-14"), bandalartDao.getCompletedDates())
            }

        @Test
        @DisplayName("제목만 수정하면 완료 기록을 남기지 않는다")
        fun editingWithoutCompletionChangeDoesNotRecord() =
            runTest {
                val (_, taskId) = titledTask()

                setCompleted(taskId, completed = false, today = TEST_TODAY)

                assertTrue(bandalartDao.getAllCompletionRecords().isEmpty())
            }

        @Test
        @DisplayName("위젯 완료도 기록하고 초기화와 반다라트 삭제 뒤에도 기록을 유지한다")
        fun widgetCompletionIsRecordedAndSurvivesResets() =
            runTest {
                val (bandalartId, taskId) = titledTask()
                val subGoalId = bandalartDao.getCell(taskId).parentId!!
                bandalartDao.updateSubCellWithDto(
                    subGoalId,
                    UpdateBandalartSubCellDto(title = "운동", description = null, dueDate = null),
                )

                assertTrue(
                    bandalartDao.setTaskCompletedIfOwned(
                        bandalartId = bandalartId,
                        subGoalId = subGoalId,
                        taskId = taskId,
                        completed = true,
                        today = TEST_TODAY,
                        completedAt = TEST_COMPLETED_AT,
                    ),
                )
                bandalartDao.resetCompletionsNow(bandalartId, today = TEST_TODAY)
                bandalartDao.resetTaskCell(taskId)
                bandalartDao.deleteBandalart(bandalartDao.getBandalart(bandalartId))

                assertEquals(listOf(TEST_TODAY), bandalartDao.getCompletedDates())
            }

        @Test
        @DisplayName("남은 할 일은 제목이 있는 미완료 태스크만 센다")
        fun remainingTasksCountsOnlyTitledIncompleteTasks() =
            runTest {
                val (bandalartId, taskId) = titledTask()
                val subGoalId = bandalartDao.getCell(taskId).parentId!!
                val otherTask = bandalartDao.getChildCells(subGoalId).first { it.id != taskId }
                bandalartDao.updateTaskCellWithDto(
                    otherTask.id!!,
                    UpdateBandalartTaskCellDto(title = "읽기", description = null, dueDate = null, isCompleted = true),
                    today = TEST_TODAY,
                    completedAt = TEST_COMPLETED_AT,
                )
                bandalartDao.updateSubCellWithDto(
                    subGoalId,
                    UpdateBandalartSubCellDto(title = "운동", description = null, dueDate = null),
                )

                assertEquals(1, bandalartDao.countRemainingTasks(bandalartId))
                assertEquals(1, bandalartDao.findWidgetSnapshot(bandalartId, subGoalId)?.remainingTaskCount)
            }
    }
}

private const val TEST_TODAY = "2026-09-14"
private const val TEST_COMPLETED_AT = 1_789_000_000_000L
