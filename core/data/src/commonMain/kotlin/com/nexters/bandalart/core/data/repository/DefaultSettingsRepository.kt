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

package com.nexters.bandalart.core.data.repository

import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.notification.DeadlineReminderTime
import com.nexters.bandalart.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalTime

class DefaultSettingsRepository(
    private val bandalartDataStore: BandalartDataStore,
) : SettingsRepository {
    override val themeMode: Flow<ThemeMode> =
        bandalartDataStore.themeMode.map(ThemeMode::fromStorageValue)
    override val recentEmojis: Flow<List<String>> = bandalartDataStore.recentEmojis
    override val deadlineReminderEnabled: Flow<Boolean> = bandalartDataStore.deadlineReminderEnabled

    override val deadlineReminderTime: Flow<LocalTime> =
        bandalartDataStore.deadlineReminderMinuteOfDay.map(DeadlineReminderTime::fromMinuteOfDay)
    override val weeklyReviewReminderEnabled: Flow<Boolean> = bandalartDataStore.weeklyReviewReminderEnabled
    override val liquidGlassEnabled: Flow<Boolean> = bandalartDataStore.liquidGlassEnabled
    override val taskCompletionTooltipDismissed: Flow<Boolean> =
        bandalartDataStore.taskCompletionTooltipDismissed
    override val routineSettingsTooltipDismissed: Flow<Boolean> =
        bandalartDataStore.routineSettingsTooltipDismissed
    override val widgetGuideShown: Flow<Boolean> = bandalartDataStore.widgetGuideShown
    override val firstStreakGuideShown: Flow<Boolean> = bandalartDataStore.firstStreakGuideShown
    override val firstRoutineCompletionGuideShown: Flow<Boolean> =
        bandalartDataStore.firstRoutineCompletionGuideShown

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        bandalartDataStore.setThemeMode(themeMode.storageValue)
    }

    override suspend fun addRecentEmoji(emoji: String) {
        bandalartDataStore.addRecentEmoji(emoji)
    }

    override suspend fun setDeadlineReminderEnabled(enabled: Boolean) {
        bandalartDataStore.setDeadlineReminderEnabled(enabled)
    }

    override suspend fun setDeadlineReminderTime(time: LocalTime) {
        bandalartDataStore.setDeadlineReminderMinuteOfDay(DeadlineReminderTime.toMinuteOfDay(time))
    }

    override suspend fun setWeeklyReviewReminderEnabled(enabled: Boolean) {
        bandalartDataStore.setWeeklyReviewReminderEnabled(enabled)
    }

    override suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        bandalartDataStore.setLiquidGlassEnabled(enabled)
    }

    override suspend fun dismissTaskCompletionTooltip() {
        bandalartDataStore.dismissTaskCompletionTooltip()
    }

    override suspend fun dismissRoutineSettingsTooltip() {
        bandalartDataStore.dismissRoutineSettingsTooltip()
    }

    override suspend fun markWidgetGuideShown() {
        bandalartDataStore.markWidgetGuideShown()
    }

    override suspend fun markFirstStreakGuideShown() {
        bandalartDataStore.markFirstStreakGuideShown()
    }

    override suspend fun markFirstRoutineCompletionGuideShown() {
        bandalartDataStore.markFirstRoutineCompletionGuideShown()
    }
}
