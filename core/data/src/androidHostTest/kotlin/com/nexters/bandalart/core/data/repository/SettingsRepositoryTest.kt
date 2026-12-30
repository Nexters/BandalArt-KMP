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
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SettingsRepositoryTest {
    private val dataStore = mockk<BandalartDataStore>()

    @Test
    fun storedValuesAreMappedToThemeModeWithSystemFallback() =
        runTest {
            every { dataStore.themeMode } returns flowOf("unexpected")
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)

            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(ThemeMode.SYSTEM, repository.themeMode.first())
        }

    @Test
    fun themeSelectionIsStoredAsStableString() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.setThemeMode(any()) } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            repository.setThemeMode(ThemeMode.DARK)

            coVerify(exactly = 1) { dataStore.setThemeMode("dark") }
        }

    @Test
    fun recentEmojisAreExposedAndSelectionsAreStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(listOf("🎯", "🚀"))
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.addRecentEmoji(any()) } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(listOf("🎯", "🚀"), repository.recentEmojis.first())
            repository.addRecentEmoji("🎯")

            coVerify(exactly = 1) { dataStore.addRecentEmoji("🎯") }
        }

    @Test
    fun liquidGlassSettingIsExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(listOf("🎯", "🚀"))
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.setLiquidGlassEnabled(any()) } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.liquidGlassEnabled.first())
            repository.setLiquidGlassEnabled(false)

            coVerify(exactly = 1) { dataStore.setLiquidGlassEnabled(false) }
        }

    @Test
    fun deadlineReminderPreferenceIsExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(true)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.setDeadlineReminderEnabled(any()) } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.deadlineReminderEnabled.first())
            repository.setDeadlineReminderEnabled(false)

            coVerify(exactly = 1) { dataStore.setDeadlineReminderEnabled(false) }
        }

    @Test
    fun deadlineReminderTimeIsMappedFromMinuteOfDayAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(true)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(450)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.setDeadlineReminderMinuteOfDay(any()) } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(LocalTime(hour = 7, minute = 30), repository.deadlineReminderTime.first())
            repository.setDeadlineReminderTime(LocalTime(hour = 21, minute = 15))

            coVerify(exactly = 1) { dataStore.setDeadlineReminderMinuteOfDay(1275) }
        }

    @Test
    fun taskCompletionTooltipDismissalIsExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(true)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.dismissTaskCompletionTooltip() } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.taskCompletionTooltipDismissed.first())
            repository.dismissTaskCompletionTooltip()

            coVerify(exactly = 1) { dataStore.dismissTaskCompletionTooltip() }
        }

    @Test
    fun routineSettingsTooltipDismissalIsExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(true)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.dismissRoutineSettingsTooltip() } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.routineSettingsTooltipDismissed.first())
            repository.dismissRoutineSettingsTooltip()

            coVerify(exactly = 1) { dataStore.dismissRoutineSettingsTooltip() }
        }

    @Test
    fun widgetGuideShownIsExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(true)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(false)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(false)
            coEvery { dataStore.markWidgetGuideShown() } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.widgetGuideShown.first())
            repository.markWidgetGuideShown()

            coVerify(exactly = 1) { dataStore.markWidgetGuideShown() }
        }

    @Test
    fun firstStreakAndRoutineCompletionGuidesAreExposedAndStored() =
        runTest {
            every { dataStore.themeMode } returns flowOf(null)
            every { dataStore.recentEmojis } returns flowOf(emptyList())
            every { dataStore.deadlineReminderEnabled } returns flowOf(false)
            every { dataStore.deadlineReminderMinuteOfDay } returns flowOf(540)
            every { dataStore.taskCompletionTooltipDismissed } returns flowOf(false)
            every { dataStore.routineSettingsTooltipDismissed } returns flowOf(false)
            every { dataStore.widgetGuideShown } returns flowOf(false)
            every { dataStore.weeklyReviewReminderEnabled } returns flowOf(false)
            every { dataStore.liquidGlassEnabled } returns flowOf(true)
            every { dataStore.firstStreakGuideShown } returns flowOf(true)
            every { dataStore.firstRoutineCompletionGuideShown } returns flowOf(true)
            coEvery { dataStore.markFirstStreakGuideShown() } returns Unit
            coEvery { dataStore.markFirstRoutineCompletionGuideShown() } returns Unit
            val repository = DefaultSettingsRepository(dataStore)

            assertEquals(true, repository.firstStreakGuideShown.first())
            assertEquals(true, repository.firstRoutineCompletionGuideShown.first())
            repository.markFirstStreakGuideShown()
            repository.markFirstRoutineCompletionGuideShown()

            coVerify(exactly = 1) { dataStore.markFirstStreakGuideShown() }
            coVerify(exactly = 1) { dataStore.markFirstRoutineCompletionGuideShown() }
        }
}
