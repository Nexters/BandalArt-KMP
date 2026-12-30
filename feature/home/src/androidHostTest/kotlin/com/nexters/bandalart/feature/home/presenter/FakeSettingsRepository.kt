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

import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.notification.DeadlineReminderTime
import com.nexters.bandalart.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalTime

class FakeSettingsRepository(
    initialThemeMode: ThemeMode = ThemeMode.SYSTEM,
    initialDeadlineReminderEnabled: Boolean = false,
    initialDeadlineReminderTime: LocalTime = DeadlineReminderTime.Default,
    initialWeeklyReviewReminderEnabled: Boolean = false,
    initialTaskCompletionTooltipDismissed: Boolean = false,
    initialRoutineSettingsTooltipDismissed: Boolean = false,
    initialWidgetGuideShown: Boolean = false,
    initialFirstStreakGuideShown: Boolean = true,
    initialFirstRoutineCompletionGuideShown: Boolean = true,
    private val beforeRecentEmojiSave: suspend (String) -> Unit = {},
) : SettingsRepository {
    private val themeModeState = MutableStateFlow(initialThemeMode)
    private val recentEmojisState = MutableStateFlow<List<String>>(emptyList())
    private val deadlineReminderEnabledState = MutableStateFlow(initialDeadlineReminderEnabled)
    private val deadlineReminderTimeState = MutableStateFlow(initialDeadlineReminderTime)
    private val weeklyReviewReminderEnabledState = MutableStateFlow(initialWeeklyReviewReminderEnabled)
    private val taskCompletionTooltipDismissedState =
        MutableStateFlow(initialTaskCompletionTooltipDismissed)
    private val routineSettingsTooltipDismissedState =
        MutableStateFlow(initialRoutineSettingsTooltipDismissed)
    private val widgetGuideShownState = MutableStateFlow(initialWidgetGuideShown)
    private val firstStreakGuideShownState = MutableStateFlow(initialFirstStreakGuideShown)
    private val firstRoutineCompletionGuideShownState =
        MutableStateFlow(initialFirstRoutineCompletionGuideShown)

    override val themeMode = themeModeState.asStateFlow()
    override val recentEmojis = recentEmojisState.asStateFlow()
    override val deadlineReminderEnabled = deadlineReminderEnabledState.asStateFlow()
    override val deadlineReminderTime = deadlineReminderTimeState.asStateFlow()
    override val weeklyReviewReminderEnabled = weeklyReviewReminderEnabledState.asStateFlow()
    override val liquidGlassEnabled = MutableStateFlow(true)
    override val taskCompletionTooltipDismissed = taskCompletionTooltipDismissedState.asStateFlow()
    override val routineSettingsTooltipDismissed = routineSettingsTooltipDismissedState.asStateFlow()
    override val widgetGuideShown = widgetGuideShownState.asStateFlow()
    override val firstStreakGuideShown = firstStreakGuideShownState.asStateFlow()
    override val firstRoutineCompletionGuideShown = firstRoutineCompletionGuideShownState.asStateFlow()

    val savedThemeModes = mutableListOf<ThemeMode>()
    val savedRecentEmojis = mutableListOf<String>()
    var taskCompletionTooltipDismissals = 0
        private set
    var routineSettingsTooltipDismissals = 0
        private set
    var widgetGuideShownMarks = 0
        private set
    var firstStreakGuideShownMarks = 0
        private set
    var firstRoutineCompletionGuideShownMarks = 0
        private set

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        savedThemeModes += themeMode
        themeModeState.value = themeMode
    }

    override suspend fun addRecentEmoji(emoji: String) {
        beforeRecentEmojiSave(emoji)
        savedRecentEmojis += emoji
        recentEmojisState.value =
            (listOf(emoji) + recentEmojisState.value.filterNot { it == emoji })
                .take(12)
    }

    override suspend fun setDeadlineReminderEnabled(enabled: Boolean) {
        deadlineReminderEnabledState.value = enabled
    }

    override suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        liquidGlassEnabled.value = enabled
    }

    override suspend fun setWeeklyReviewReminderEnabled(enabled: Boolean) {
        weeklyReviewReminderEnabledState.value = enabled
    }

    override suspend fun setDeadlineReminderTime(time: LocalTime) {
        deadlineReminderTimeState.value = time
    }

    override suspend fun dismissTaskCompletionTooltip() {
        taskCompletionTooltipDismissals += 1
        taskCompletionTooltipDismissedState.value = true
    }

    override suspend fun dismissRoutineSettingsTooltip() {
        routineSettingsTooltipDismissals += 1
        routineSettingsTooltipDismissedState.value = true
    }

    override suspend fun markWidgetGuideShown() {
        widgetGuideShownMarks += 1
        widgetGuideShownState.value = true
    }

    override suspend fun markFirstStreakGuideShown() {
        firstStreakGuideShownMarks += 1
        firstStreakGuideShownState.value = true
    }

    override suspend fun markFirstRoutineCompletionGuideShown() {
        firstRoutineCompletionGuideShownMarks += 1
        firstRoutineCompletionGuideShownState.value = true
    }
}
