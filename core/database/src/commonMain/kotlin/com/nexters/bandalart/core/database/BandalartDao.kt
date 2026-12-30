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

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.nexters.bandalart.core.database.entity.BandalartCellDBEntity
import com.nexters.bandalart.core.database.entity.BandalartCellWithChildrenDto
import com.nexters.bandalart.core.database.entity.BandalartDBEntity
import com.nexters.bandalart.core.database.entity.BandalartWidgetSnapshotDto
import com.nexters.bandalart.core.database.entity.CellCompletionRecordDBEntity
import com.nexters.bandalart.core.database.entity.CreateBandalartDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartEmojiDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartMainCellDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartSubCellDto
import com.nexters.bandalart.core.database.entity.UpdateBandalartTaskCellDto
import kotlinx.coroutines.flow.Flow

@Dao
interface BandalartDao {
    // Create

    /** 새로운 반다라트 생성 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createBandalart(bandalart: BandalartDBEntity): Long

    /** 반다라트 셀 삽입 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCell(cell: BandalartCellDBEntity): Long

    /** 부모 셀과 자식 셀들을 한번에 삽입 */
    @Transaction
    suspend fun insertCellWithChildren(
        cell: BandalartCellDBEntity,
        children: List<BandalartCellDBEntity>
    ) {
        val parentId = insertCell(cell)
        children.forEach { childCell ->
            insertCell(childCell.copy(parentId = parentId))
        }
    }

    /** 반다라트 생성 (메인 셀 1개, 서브 셀 4개, 각 서브 셀당 하위 셀 5개) */
    @Transaction
    suspend fun createBandalartTree(
        template: CreateBandalartDto? = null,
        today: String? = null,
    ): Long {
        val dailyResetEnabled = template?.dailyResetEnabled == true
        // 1. 기본 반다라트 생성
        val bandalartId =
            createBandalart(
                BandalartDBEntity(
                    mainColor = template?.mainColor ?: "#3FFFBA",
                    subColor = "#111827",
                    profileEmoji = template?.profileEmoji,
                    title = template?.title,
                    dailyResetEnabled = dailyResetEnabled,
                    lastDailyResetDate = if (dailyResetEnabled) today else null,
                ),
            )

        // 2. 메인 셀 생성
        val mainCellId =
            insertCell(
                BandalartCellDBEntity(
                    bandalartId = bandalartId,
                    title = template?.title.orEmpty(),
                ),
            )

        // 3. 4개의 서브 셀 생성
        repeat(4) { subGoalIndex ->
            val subGoal = template?.subGoals?.getOrNull(subGoalIndex)
            val subCellId =
                insertCell(
                    BandalartCellDBEntity(
                        bandalartId = bandalartId,
                        parentId = mainCellId,
                        title = subGoal?.title,
                    ),
                )

            // 4. 각 서브 셀마다 5개의 태스크 셀 생성
            repeat(5) { taskIndex ->
                insertCell(
                    BandalartCellDBEntity(
                        bandalartId = bandalartId,
                        parentId = subCellId,
                        title = subGoal?.tasks?.getOrNull(taskIndex),
                    ),
                )
            }
        }

        return bandalartId
    }

    /** 기존 빈 생성 호출을 위한 호환 경계 */
    @Transaction
    suspend fun createEmptyBandalart(): Long = createBandalartTree()

    /** 기존 반다라트에 템플릿 내용을 덮어쓴다. */
    @Transaction
    suspend fun applyTemplateToBandalart(
        bandalartId: Long,
        template: CreateBandalartDto,
        today: String? = null,
    ): Boolean {
        val bandalart = findBandalart(bandalartId) ?: return false
        val mainCell = findBandalartMainCell(bandalartId)?.cell ?: return false
        val mainCellId = mainCell.id ?: return false

        updateBandalart(
            bandalart.copy(
                title = template.title,
                profileEmoji = template.profileEmoji,
                mainColor = template.mainColor,
                isCompleted = false,
                completionRatio = 0,
                dailyResetEnabled = template.dailyResetEnabled,
                lastDailyResetDate = if (template.dailyResetEnabled) today else null,
            ),
        )
        updateCell(
            mainCell.copy(
                title = template.title.orEmpty(),
                description = null,
                dueDate = null,
                isCompleted = false,
            ),
        )

        val subCells = getChildCells(mainCellId)
        subCells.forEachIndexed { subGoalIndex, subCell ->
            val subGoal = template.subGoals.getOrNull(subGoalIndex)
            updateCell(
                subCell.copy(
                    title = subGoal?.title,
                    description = null,
                    dueDate = null,
                    isCompleted = false,
                ),
            )
            val subCellId = subCell.id ?: return@forEachIndexed
            val taskCells = getChildCells(subCellId)
            taskCells.forEachIndexed { taskIndex, taskCell ->
                updateCell(
                    taskCell.copy(
                        title = subGoal?.tasks?.getOrNull(taskIndex),
                        description = null,
                        dueDate = null,
                        isCompleted = false,
                    ),
                )
            }
        }
        return true
    }

    // Read - 반다라트
    @Query("SELECT * FROM bandalarts WHERE id = :bandalartId")
    suspend fun getBandalart(bandalartId: Long): BandalartDBEntity

    @Query("SELECT * FROM bandalarts WHERE id = :bandalartId")
    suspend fun findBandalart(bandalartId: Long): BandalartDBEntity?

    /** 모든 반다라트 목록 조회 */
    @Query("SELECT * FROM bandalarts")
    fun getBandalartList(): Flow<List<BandalartDBEntity>>

    @Query("SELECT * FROM bandalarts")
    suspend fun getAllBandalarts(): List<BandalartDBEntity>

    // Read - 셀

    /** 특정 반다라트의 메인 셀(최상위 셀) 조회 */
    @Transaction
    @Query("SELECT * FROM bandalart_cells WHERE bandalartId = :bandalartId AND parentId IS NULL")
    suspend fun getBandalartMainCell(bandalartId: Long): BandalartCellWithChildrenDto

    @Transaction
    @Query("SELECT * FROM bandalart_cells WHERE bandalartId = :bandalartId AND parentId IS NULL")
    suspend fun findBandalartMainCell(bandalartId: Long): BandalartCellWithChildrenDto?

    /** 특정 셀 조회 */
    @Query("SELECT * FROM bandalart_cells WHERE id = :cellId")
    suspend fun getCell(cellId: Long): BandalartCellDBEntity

    @Query("SELECT * FROM bandalart_cells WHERE id = :cellId")
    suspend fun findCell(cellId: Long): BandalartCellDBEntity?

    /** 특정 셀과 그 자식 셀들 조회 */
    @Transaction
    @Query("SELECT * FROM bandalart_cells WHERE id = :cellId")
    suspend fun getBandalartCell(cellId: Long): BandalartCellWithChildrenDto

    /** 특정 셀의 자식 셀들 조회 */
    @Query("SELECT * FROM bandalart_cells WHERE parentId = :parentId")
    suspend fun getChildCells(parentId: Long): List<BandalartCellDBEntity>

    @Query("SELECT * FROM bandalart_cells WHERE bandalartId = :bandalartId")
    suspend fun getAllCellsInBandalart(bandalartId: Long): List<BandalartCellDBEntity>

    @Query("SELECT * FROM bandalart_cells")
    suspend fun getAllCells(): List<BandalartCellDBEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBandalartsForBackup(bandalarts: List<BandalartDBEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCellsForBackup(cells: List<BandalartCellDBEntity>)

    @Query("DELETE FROM bandalarts")
    suspend fun deleteAllBandalartsForBackup()

    @Transaction
    suspend fun replaceAllForBackup(
        bandalarts: List<BandalartDBEntity>,
        cells: List<BandalartCellDBEntity>,
    ) {
        deleteAllBandalartsForBackup()
        insertBandalartsForBackup(bandalarts)
        insertCellsForBackup(cells)
    }

    @Transaction
    suspend fun findWidgetSnapshot(
        bandalartId: Long,
        subGoalId: Long?,
    ): BandalartWidgetSnapshotDto? {
        val bandalart = findBandalart(bandalartId) ?: return null
        val mainCell = findBandalartMainCell(bandalartId)?.cell ?: return null
        if (mainCell.id == null || mainCell.bandalartId != bandalartId || mainCell.parentId != null) return null

        val remainingTaskCount = countRemainingTasks(bandalartId)
        if (subGoalId == null) {
            return BandalartWidgetSnapshotDto(
                bandalart = bandalart,
                subGoal = null,
                tasks = emptyList(),
                remainingTaskCount = remainingTaskCount,
            )
        }

        val subGoal = findCell(subGoalId) ?: return null
        if (
            subGoal.bandalartId != bandalartId ||
            subGoal.parentId != mainCell.id ||
            subGoal.title.isNullOrBlank()
        ) {
            return null
        }
        val tasks =
            getChildCells(subGoalId).filter { task ->
                task.id != null &&
                    task.bandalartId == bandalartId &&
                    task.parentId == subGoalId &&
                    !task.title.isNullOrBlank()
            }
        return BandalartWidgetSnapshotDto(
            bandalart = bandalart,
            subGoal = subGoal,
            tasks = tasks,
            remainingTaskCount = remainingTaskCount,
        )
    }

    /** 제목이 있고 아직 완료하지 않은 태스크 셀 수 */
    @Query(
        """
        SELECT COUNT(*) FROM bandalart_cells AS task
        INNER JOIN bandalart_cells AS subGoal ON task.parentId = subGoal.id
        WHERE task.bandalartId = :bandalartId
            AND subGoal.parentId IS NOT NULL
            AND task.isCompleted = 0
            AND task.title IS NOT NULL
            AND TRIM(task.title) != ''
        """,
    )
    suspend fun countRemainingTasks(bandalartId: Long): Int

    // Update - 반다라트

    /** 반다라트 정보 업데이트 */
    @Update
    suspend fun updateBandalart(bandalart: BandalartDBEntity)

    @Transaction
    suspend fun setDailyResetEnabled(
        bandalartId: Long,
        enabled: Boolean,
        today: String,
    ) {
        val bandalart = findBandalart(bandalartId) ?: return
        updateBandalart(
            bandalart.copy(
                dailyResetEnabled = enabled,
                lastDailyResetDate = if (enabled) today else null,
            ),
        )
    }

    @Transaction
    suspend fun resetCompletionsNow(
        bandalartId: Long,
        today: String,
    ): Boolean {
        val bandalart = findBandalart(bandalartId) ?: return false
        val hadCompletion =
            bandalart.isCompleted ||
                bandalart.completionRatio > 0 ||
                countCompletedCells(bandalartId) > 0
        if (!hadCompletion) return false

        clearCellCompletions(bandalartId)
        updateBandalart(
            bandalart.copy(
                isCompleted = false,
                completionRatio = 0,
                lastDailyResetDate = if (bandalart.dailyResetEnabled) today else bandalart.lastDailyResetDate,
                completionResetSyncPending = true,
            ),
        )
        return true
    }

    @Transaction
    suspend fun applyDueDailyResets(today: String): List<Long> {
        val resetIds = mutableListOf<Long>()
        getDailyResetBandalarts().forEach { bandalart ->
            val bandalartId = bandalart.id ?: return@forEach
            val anchor = bandalart.lastDailyResetDate
            when {
                anchor == null -> {
                    updateBandalart(bandalart.copy(lastDailyResetDate = today))
                }

                today > anchor -> {
                    clearCellCompletions(bandalartId)
                    updateBandalart(
                        bandalart.copy(
                            isCompleted = false,
                            completionRatio = 0,
                            lastDailyResetDate = today,
                            completionResetSyncPending = true,
                        ),
                    )
                    resetIds += bandalartId
                }
            }
        }
        return resetIds
    }

    @Query("SELECT * FROM bandalarts WHERE dailyResetEnabled = 1")
    suspend fun getDailyResetBandalarts(): List<BandalartDBEntity>

    @Query("SELECT COUNT(*) FROM bandalart_cells WHERE bandalartId = :bandalartId AND isCompleted = 1")
    suspend fun countCompletedCells(bandalartId: Long): Int

    @Query("UPDATE bandalart_cells SET isCompleted = 0 WHERE bandalartId = :bandalartId")
    suspend fun clearCellCompletions(bandalartId: Long)

    @Query("SELECT id FROM bandalarts WHERE completionResetSyncPending = 1")
    suspend fun getPendingCompletionResetSyncIds(): List<Long>

    @Query("UPDATE bandalarts SET completionResetSyncPending = 0 WHERE id IN (:bandalartIds)")
    suspend fun clearCompletionResetSyncPending(bandalartIds: List<Long>)

    // Update - 셀

    /** 메인 셀 정보 업데이트 */
    @Transaction
    suspend fun updateMainCellWithDto(
        cellId: Long,
        updateDto: UpdateBandalartMainCellDto,
    ) {
        val bandalartCell = getBandalartCell(cellId)
        val currentBandalart = getBandalart(bandalartCell.cell.bandalartId)

        // 기존 값을 유지하면서 업데이트할 필드만 수정
        val updatedBandalart =
            currentBandalart.copy(
                title = updateDto.title ?: currentBandalart.title,
                description = updateDto.description ?: currentBandalart.description,
                dueDate = updateDto.dueDate,
                profileEmoji = updateDto.profileEmoji ?: currentBandalart.profileEmoji,
                mainColor = updateDto.mainColor,
                subColor = updateDto.subColor,
                isCompleted = currentBandalart.isCompleted,
                completionRatio = currentBandalart.completionRatio,
            )
        updateBandalart(updatedBandalart)

        val originalCell = bandalartCell.cell
        updateCell(
            originalCell.copy(
                title = updateDto.title ?: originalCell.title,
                description = updateDto.description ?: originalCell.description,
                dueDate = updateDto.dueDate,
                isCompleted = originalCell.isCompleted,
            ),
        )

        updateCompletionStatus(originalCell.bandalartId)
    }

    /** 서브 셀 정보 업데이트 */
    @Transaction
    suspend fun updateSubCellWithDto(
        cellId: Long,
        updateDto: UpdateBandalartSubCellDto,
    ) {
        val originalCell = getBandalartCell(cellId).cell
        val updatedCell =
            originalCell.copy(
                title = updateDto.title,
                description = updateDto.description,
                dueDate = updateDto.dueDate,
                // 기존 상태 유지
                isCompleted = originalCell.isCompleted,
            )
        updateCell(updatedCell)
        updateCompletionStatus(updatedCell.bandalartId)
    }

    /** 태스크 셀 정보 업데이트 */
    @Transaction
    suspend fun updateTaskCellWithDto(
        cellId: Long,
        updateDto: UpdateBandalartTaskCellDto,
        today: String,
        completedAt: Long,
    ) {
        val originalCell = getBandalartCell(cellId).cell
        val updatedCell =
            originalCell.copy(
                title = updateDto.title,
                description = updateDto.description,
                dueDate = updateDto.dueDate,
                isCompleted = updateDto.isCompleted ?: originalCell.isCompleted,
            )
        updateCell(updatedCell)
        recordTaskCompletionChange(originalCell, updatedCell.isCompleted, today, completedAt)
        // 태스크 셀이 업데이트되면 전체 완료 상태 업데이트
        updateCompletionStatus(updatedCell.bandalartId)
    }

    @Transaction
    suspend fun setTaskCompletedIfOwned(
        bandalartId: Long,
        subGoalId: Long,
        taskId: Long,
        completed: Boolean,
        today: String,
        completedAt: Long,
    ): Boolean {
        if (findBandalart(bandalartId) == null) return false

        val mainCell = findBandalartMainCell(bandalartId)?.cell ?: return false
        val subGoal = findCell(subGoalId) ?: return false
        val task = findCell(taskId) ?: return false
        val isOwnedTask =
            mainCell.id != null &&
                mainCell.bandalartId == bandalartId &&
                mainCell.parentId == null &&
                subGoal.bandalartId == bandalartId &&
                subGoal.parentId == mainCell.id &&
                !subGoal.title.isNullOrBlank() &&
                task.bandalartId == bandalartId &&
                task.parentId == subGoal.id &&
                !task.title.isNullOrBlank()
        if (!isOwnedTask) return false

        updateCell(task.copy(isCompleted = completed))
        recordTaskCompletionChange(task, completed, today, completedAt)
        updateCompletionStatus(bandalartId)
        return true
    }

    /** 완료로 바뀌면 오늘 기록을 남기고, 완료를 해제하면 오늘 기록만 지운다. */
    private suspend fun recordTaskCompletionChange(
        originalTask: BandalartCellDBEntity,
        isCompleted: Boolean,
        today: String,
        completedAt: Long,
    ) {
        val taskId = originalTask.id ?: return
        if (originalTask.isCompleted == isCompleted) return
        if (isCompleted) {
            insertCompletionRecord(
                CellCompletionRecordDBEntity(
                    bandalartId = originalTask.bandalartId,
                    cellId = taskId,
                    completedDate = today,
                    completedAt = completedAt,
                ),
            )
        } else {
            deleteCompletionRecord(taskId, today)
        }
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletionRecord(record: CellCompletionRecordDBEntity)

    @Query("DELETE FROM cell_completion_records WHERE cellId = :cellId AND completedDate = :completedDate")
    suspend fun deleteCompletionRecord(
        cellId: Long,
        completedDate: String,
    )

    @Query("SELECT * FROM cell_completion_records ORDER BY completedAt")
    suspend fun getAllCompletionRecords(): List<CellCompletionRecordDBEntity>

    /** 완료 기록이 있는 날짜 목록(최신순) */
    @Query("SELECT DISTINCT completedDate FROM cell_completion_records ORDER BY completedDate DESC")
    fun observeCompletedDates(): Flow<List<String>>

    @Query("SELECT DISTINCT completedDate FROM cell_completion_records ORDER BY completedDate DESC")
    suspend fun getCompletedDates(): List<String>

    @Query("SELECT * FROM cell_completion_records WHERE completedDate BETWEEN :startDate AND :endDate")
    suspend fun getCompletionRecordsBetween(
        startDate: String,
        endDate: String,
    ): List<CellCompletionRecordDBEntity>

    /** 셀의 이모지 업데이트 */
    @Transaction
    suspend fun updateEmojiWithDto(
        cellId: Long,
        updateDto: UpdateBandalartEmojiDto,
    ) {
        val bandalartCell = getBandalartCell(cellId)
        updateBandalart(
            getBandalart(bandalartCell.cell.bandalartId).copy(
                profileEmoji = updateDto.profileEmoji,
            ),
        )
    }

    /** 셀 정보 업데이트 */
    @Update
    suspend fun updateCell(cell: BandalartCellDBEntity)

    @Query("UPDATE bandalarts SET completionRatio = :ratio WHERE id = :bandalartId")
    suspend fun updateBandalartRatio(
        bandalartId: Long,
        ratio: Int
    )

    // 삭제 관련 함수

    /** 반다라트 삭제 */
    @Delete
    suspend fun deleteBandalart(bandalart: BandalartDBEntity)

    /** 특정 셀 삭제 */
    @Transaction
    suspend fun deleteCellOrReset(cellId: Long) {
        val cell = getCell(cellId)
        when {
            // MainCell (부모가 없는 경우)
            cell.parentId == null -> {
                // MainCell 의 경우 해당 반다라트 자체를 삭제
                deleteBandalart(getBandalart(cell.bandalartId))
            }

            // TaskCell (부모의 부모가 있는 경우)
            getCell(cell.parentId).parentId != null -> resetTaskCell(cellId)

            // SubCell (부모가 있고, 그 부모가 MainCell인 경우)
            else -> resetSubCellWithChildren(cellId)
        }
    }

    @Transaction
    suspend fun resetSubCellWithChildren(cellId: Long) {
        val subCell = getCell(cellId)
        // SubCell 초기화
        updateCell(
            subCell.copy(
                title = "",
                description = null,
                dueDate = null,
                isCompleted = false,
            ),
        )

        // 자식 TaskCell 들도 초기화
        val taskCells = getChildCells(cellId)
        taskCells.forEach { taskCell ->
            updateCell(
                taskCell.copy(
                    title = "",
                    description = null,
                    dueDate = null,
                    isCompleted = false,
                ),
            )
        }
        updateCompletionStatus(subCell.bandalartId)
    }

    @Transaction
    suspend fun resetTaskCell(cellId: Long) {
        val taskCell = getCell(cellId)
        updateCell(
            taskCell.copy(
                title = "",
                description = null,
                dueDate = null,
                isCompleted = false,
            ),
        )
        updateCompletionStatus(taskCell.bandalartId)
    }

    /** 반다라트의 완료율 업데이트 */
    @Query("UPDATE bandalarts SET completionRatio = :newRatio WHERE id = :bandalartId")
    suspend fun updateRatio(
        bandalartId: Long,
        newRatio: Int
    )

    /** 반다라트의 전체 완료율 계산 및 업데이트 */
    private suspend fun updateCompletionStatus(bandalartId: Long) {
        // 메인셀 조회
        val mainCellWithChildren = getBandalartMainCell(bandalartId)
        val mainCell = getCell(mainCellWithChildren.cell.id!!) // 실제 DB에서 메인셀 조회
        val subGoals = getChildCells(mainCell.id!!)

        // 서브셀 자동 완료 체크
        subGoals.forEach { subGoal ->
            val subGoalChildren = subGoal.id?.let { getChildCells(it) } ?: return@forEach
            val allChildrenCompleted = subGoalChildren.all { it.isCompleted }
            if (allChildrenCompleted && !subGoal.isCompleted) {
                updateCell(subGoal.copy(isCompleted = true))
            } else if (!allChildrenCompleted && subGoal.isCompleted) {
                // 태스크셀이 하나라도 미완료면 서브셀도 미완료로 변경
                updateCell(subGoal.copy(isCompleted = false))
            }
        }

        // 메인셀
        val updatedSubGoals = getChildCells(mainCell.id) // 업데이트된 서브셀들 다시 조회
        val allSubGoalsCompleted = updatedSubGoals.all { it.isCompleted }
        if (allSubGoalsCompleted && !mainCell.isCompleted) {
            updateCell(mainCell.copy(isCompleted = true))
        } else if (!allSubGoalsCompleted && mainCell.isCompleted) {
            updateCell(mainCell.copy(isCompleted = false))
        }

        // 모든 자동 완료 처리가 끝난 후 최종 완료율 계산
        val allCells = getAllCellsInBandalart(bandalartId)
        val completedCells = allCells.count { it.isCompleted }
        val totalCompletionRatio = completedCells * 4 // 각 셀당 4%

        // 현재 반다라트 가져오기
        val currentBandalart = getBandalart(bandalartId)

        // 반다라트 전체 완료율 업데이트
        updateBandalartRatio(bandalartId, totalCompletionRatio)

        // bandalart 테이블 업데이트 - isCompleted와 completionRatio 모두 업데이트
        updateBandalart(
            currentBandalart.copy(
                // 메인셀의 완료 상태와 동일하게 설정
                isCompleted = allSubGoalsCompleted,
                completionRatio = totalCompletionRatio,
            ),
        )
    }

    // Util function

    /** 특정 셀의 존재 여부 확인 */
    @Query("SELECT EXISTS(SELECT 1 FROM bandalart_cells WHERE id = :cellId)")
    suspend fun cellExists(cellId: String): Boolean

    /** 특정 반다라트의 존재 여부 확인 */
    @Query("SELECT EXISTS(SELECT 1 FROM bandalarts WHERE id = :bandalartId)")
    suspend fun bandalartExists(bandalartId: String): Boolean
}
