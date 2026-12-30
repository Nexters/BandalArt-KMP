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

import com.nexters.bandalart.core.data.mapper.toDto
import com.nexters.bandalart.core.data.mapper.toEntity
import com.nexters.bandalart.core.database.BandalartDao
import com.nexters.bandalart.core.database.entity.CreateBandalartDto
import com.nexters.bandalart.core.database.entity.CreateBandalartSubGoalDto
import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.entity.CellCompletionRecord
import com.nexters.bandalart.core.domain.entity.CompletionHeatmap
import com.nexters.bandalart.core.domain.entity.UpdateBandalartEmojiEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartMainCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartSubCellEntity
import com.nexters.bandalart.core.domain.entity.UpdateBandalartTaskCellEntity
import com.nexters.bandalart.core.domain.entity.WeeklyReviewSummary
import com.nexters.bandalart.core.domain.notification.DeadlineReminderReconciler
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineReminderReconciler
import com.nexters.bandalart.core.domain.policy.DailyResetDateProvider
import com.nexters.bandalart.core.domain.policy.SystemDailyResetDateProvider
import com.nexters.bandalart.core.domain.policy.calculateCompletionHeatmap
import com.nexters.bandalart.core.domain.policy.calculateCompletionStreak
import com.nexters.bandalart.core.common.Locale
import com.nexters.bandalart.core.common.getLocale
import com.nexters.bandalart.core.domain.policy.calculateWeeklyReviewSummary
import com.nexters.bandalart.core.domain.policy.completionHeatmapStartOf
import com.nexters.bandalart.core.domain.policy.weekStartOf
import com.nexters.bandalart.core.domain.repository.BandalartRepository
import com.nexters.bandalart.core.domain.template.BandalartTemplateCatalog
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import com.nexters.bandalart.core.domain.template.BandalartTemplateLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlin.time.Clock

class DefaultBandalartRepository(
    private val bandalartDataStore: BandalartDataStore,
    private val bandalartDao: BandalartDao,
    private val deadlineReminderReconciler: DeadlineReminderReconciler = NoOpDeadlineReminderReconciler,
    private val dailyResetDateProvider: DailyResetDateProvider = SystemDailyResetDateProvider,
    private val localeProvider: () -> Locale = ::getLocale,
) : BandalartRepository {
    override suspend fun createBandalart(templateId: BandalartTemplateId?): BandalartEntity {
        val templateLanguage = BandalartTemplateLanguage.fromLanguageTag(localeProvider().language.languageTag)
        val template = templateId?.let { BandalartTemplateCatalog.find(it, templateLanguage) }
        val bandalartId =
            bandalartDao.createBandalartTree(
                template = template?.toCreateDto(),
                today = dailyResetDateProvider.today().toString(),
            )
        return bandalartDao.getBandalart(bandalartId).toEntity().also {
            deadlineReminderReconciler.reconcileAll()
        }
    }

    override suspend fun applyTemplateToBandalart(
        bandalartId: Long,
        templateId: BandalartTemplateId,
    ): BandalartEntity? {
        val templateLanguage = BandalartTemplateLanguage.fromLanguageTag(localeProvider().language.languageTag)
        val template = BandalartTemplateCatalog.find(templateId, templateLanguage)
        val applied =
            bandalartDao.applyTemplateToBandalart(
                bandalartId = bandalartId,
                template = template.toCreateDto(),
                today = dailyResetDateProvider.today().toString(),
            )
        if (!applied) return null
        return bandalartDao.getBandalart(bandalartId).toEntity().also {
            deadlineReminderReconciler.reconcileAll()
        }
    }

    override fun getBandalartList(): Flow<List<BandalartEntity>> =
        flow {
            applyDueDailyResets()
            emitAll(
                bandalartDao
                    .getBandalartList()
                    .map { list -> list.map { it.toEntity() } },
            )
        }

    override suspend fun getBandalart(bandalartId: Long): BandalartEntity {
        applyDueDailyResets()
        return bandalartDao.getBandalart(bandalartId).toEntity()
    }

    override suspend fun deleteBandalart(bandalartId: Long) {
        val mainCell = bandalartDao.getBandalartMainCell(bandalartId).cell
        mainCell.id?.let { cellId ->
            bandalartDao.deleteCellOrReset(cellId)
        }
        deadlineReminderReconciler.reconcileAll()
    }

    override suspend fun getBandalartMainCell(bandalartId: Long): BandalartCellEntity = bandalartDao.getBandalartMainCell(bandalartId).cell.toEntity()

    override suspend fun getChildCells(parentId: Long): List<BandalartCellEntity> {
        val childCells = bandalartDao.getChildCells(parentId)
        return childCells.map { it.toEntity() }
    }

    override suspend fun updateBandalartMainCell(
        bandalartId: Long,
        cellId: Long,
        updateBandalartMainCellEntity: UpdateBandalartMainCellEntity,
    ) {
        bandalartDao.updateMainCellWithDto(cellId, updateBandalartMainCellEntity.toDto())
        deadlineReminderReconciler.reconcileAll()
    }

    override suspend fun updateBandalartSubCell(
        bandalartId: Long,
        cellId: Long,
        updateBandalartSubCellEntity: UpdateBandalartSubCellEntity,
    ) {
        bandalartDao.updateSubCellWithDto(cellId, updateBandalartSubCellEntity.toDto())
        deadlineReminderReconciler.reconcileAll()
    }

    override suspend fun updateBandalartTaskCell(
        bandalartId: Long,
        cellId: Long,
        updateBandalartTaskCellEntity: UpdateBandalartTaskCellEntity,
    ) {
        bandalartDao.updateTaskCellWithDto(
            cellId = cellId,
            updateDto = updateBandalartTaskCellEntity.toDto(),
            today = dailyResetDateProvider.today().toString(),
            completedAt = Clock.System.now().toEpochMilliseconds(),
        )
        deadlineReminderReconciler.reconcileAll()
    }

    override suspend fun setTaskCompleted(
        bandalartId: Long,
        subGoalId: Long,
        taskId: Long,
        completed: Boolean,
    ): Boolean =
        bandalartDao
            .setTaskCompletedIfOwned(
                bandalartId = bandalartId,
                subGoalId = subGoalId,
                taskId = taskId,
                completed = completed,
                today = dailyResetDateProvider.today().toString(),
                completedAt = Clock.System.now().toEpochMilliseconds(),
            ).also { wasUpdated ->
                if (wasUpdated) deadlineReminderReconciler.reconcileAll()
            }

    override suspend fun updateBandalartEmoji(
        bandalartId: Long,
        cellId: Long,
        updateBandalartEmojiEntity: UpdateBandalartEmojiEntity,
    ) {
        bandalartDao.updateEmojiWithDto(cellId, updateBandalartEmojiEntity.toDto())
    }

    override suspend fun deleteBandalartCell(cellId: Long) {
        bandalartDao.deleteCellOrReset(cellId)
        deadlineReminderReconciler.reconcileAll()
    }

    override suspend fun setDailyResetEnabled(
        bandalartId: Long,
        enabled: Boolean,
    ) {
        bandalartDao.setDailyResetEnabled(
            bandalartId = bandalartId,
            enabled = enabled,
            today = dailyResetDateProvider.today().toString(),
        )
    }

    override suspend fun resetCompletionsNow(bandalartId: Long): Boolean {
        val wasReset =
            bandalartDao.resetCompletionsNow(
                bandalartId = bandalartId,
                today = dailyResetDateProvider.today().toString(),
            )
        val synchronizedPendingReset = syncPendingCompletionResets()
        if (wasReset || synchronizedPendingReset) deadlineReminderReconciler.reconcileAll()
        return wasReset
    }

    override fun observeCompletionStreak(): Flow<Int> =
        bandalartDao.observeCompletedDates().map { dates ->
            calculateCompletionStreak(
                completedDates = dates.map(LocalDate::parse),
                today = dailyResetDateProvider.today(),
            )
        }

    override suspend fun getWeeklyReviewSummary(): WeeklyReviewSummary {
        applyDueDailyResets()
        val today = dailyResetDateProvider.today()
        val records =
            bandalartDao.getCompletionRecordsBetween(
                startDate = weekStartOf(today).toString(),
                endDate = today.toString(),
            )
        return calculateWeeklyReviewSummary(
            records = records.map { CellCompletionRecord(it.bandalartId, LocalDate.parse(it.completedDate)) },
            bandalarts = bandalartDao.getAllBandalarts().map { it.toEntity() },
            today = today,
        )
    }

    override suspend fun getCompletionHeatmap(): CompletionHeatmap {
        applyDueDailyResets()
        val today = dailyResetDateProvider.today()
        val records =
            bandalartDao.getCompletionRecordsBetween(
                startDate = completionHeatmapStartOf(today).toString(),
                endDate = today.toString(),
            )
        return calculateCompletionHeatmap(
            completedDates = records.map { LocalDate.parse(it.completedDate) },
            today = today,
        )
    }

    override suspend fun applyDueDailyResets(): Set<Long> {
        val resetIds =
            bandalartDao
                .applyDueDailyResets(dailyResetDateProvider.today().toString())
                .toSet()
        val synchronizedPendingReset = syncPendingCompletionResets()
        if (resetIds.isNotEmpty() || synchronizedPendingReset) deadlineReminderReconciler.reconcileAll()
        return resetIds
    }

    private suspend fun syncPendingCompletionResets(): Boolean {
        val pendingIds = bandalartDao.getPendingCompletionResetSyncIds()
        if (pendingIds.isEmpty()) return false
        bandalartDataStore.markBandalartsIncomplete(pendingIds.toSet())
        bandalartDao.clearCompletionResetSyncPending(pendingIds)
        return true
    }

    override suspend fun setRecentBandalartId(recentBandalartId: Long) {
        bandalartDataStore.setRecentBandalartId(recentBandalartId)
    }

    override suspend fun getRecentBandalartId(): Long = bandalartDataStore.getRecentBandalartId()

    override fun observeRecentBandalartId(): Flow<Long> = bandalartDataStore.recentBandalartId

    override suspend fun setRecentSubGoalId(
        bandalartId: Long,
        subGoalId: Long,
    ) {
        bandalartDataStore.setRecentSubGoalId(bandalartId, subGoalId)
    }

    override suspend fun getRecentSubGoalId(bandalartId: Long): Long = bandalartDataStore.getRecentSubGoalId(bandalartId)

    override fun observeRecentSubGoalId(): Flow<Long> = bandalartDataStore.recentSubGoalId

    override suspend fun getPrevBandalartList(): List<Pair<Long, Boolean>> = bandalartDataStore.getPrevBandalartList()

    override suspend fun upsertBandalartId(
        bandalartId: Long,
        isCompleted: Boolean
    ) {
        bandalartDataStore.upsertBandalartId(bandalartId, isCompleted)
    }

    override suspend fun checkCompletedBandalartId(bandalartId: Long): Boolean = bandalartDataStore.checkCompletedBandalartId(bandalartId)

    override suspend fun deleteCompletedBandalartId(bandalartId: Long) {
        bandalartDataStore.deleteBandalartId(bandalartId)
    }
}

private fun com.nexters.bandalart.core.domain.template.BandalartTemplate.toCreateDto() =
    CreateBandalartDto(
        title = title,
        profileEmoji = profileEmoji,
        mainColor = id.mainColor,
        subGoals =
            subGoals.map { subGoal ->
                CreateBandalartSubGoalDto(
                    title = subGoal.title,
                    tasks = subGoal.tasks,
                )
            },
        dailyResetEnabled = dailyResetEnabled,
    )
