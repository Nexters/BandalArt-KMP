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

package com.nexters.bandalart.core.domain.repository

import com.nexters.bandalart.core.domain.entity.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalTime

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val recentEmojis: Flow<List<String>>
    val deadlineReminderEnabled: Flow<Boolean>

    val deadlineReminderTime: Flow<LocalTime>
    val weeklyReviewReminderEnabled: Flow<Boolean>

    /** iOS에서 Liquid Glass 효과를 쓸지 여부. 기기별 표시 설정이라 클라우드 백업에는 넣지 않는다. */
    val liquidGlassEnabled: Flow<Boolean>
    val taskCompletionTooltipDismissed: Flow<Boolean>
    val routineSettingsTooltipDismissed: Flow<Boolean>
    val widgetGuideShown: Flow<Boolean>
    val firstStreakGuideShown: Flow<Boolean>
    val firstRoutineCompletionGuideShown: Flow<Boolean>

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun addRecentEmoji(emoji: String)

    suspend fun setDeadlineReminderEnabled(enabled: Boolean)

    suspend fun setDeadlineReminderTime(time: LocalTime)

    suspend fun setWeeklyReviewReminderEnabled(enabled: Boolean)

    suspend fun setLiquidGlassEnabled(enabled: Boolean)

    suspend fun dismissTaskCompletionTooltip()

    suspend fun dismissRoutineSettingsTooltip()

    suspend fun markWidgetGuideShown()

    suspend fun markFirstStreakGuideShown()

    suspend fun markFirstRoutineCompletionGuideShown()
}
