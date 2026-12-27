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

package com.nexters.bandalart.feature.home.ui.settings

import com.nexters.bandalart.core.common.Language
import kotlinx.datetime.LocalTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DeadlineReminderTimeRowTest {
    @Test
    fun formatsReminderTimeForAllEightLanguages() {
        val morning = LocalTime(9, 5)
        val evening = LocalTime(20, 30)

        assertEquals("오전 9:05", morning.toReminderTimeText(Language.KOREAN))
        assertEquals("오후 8:30", evening.toReminderTimeText(Language.KOREAN))
        assertEquals("9:05 AM", morning.toReminderTimeText(Language.ENGLISH))
        assertEquals("8:30 PM", evening.toReminderTimeText(Language.ENGLISH))
        assertEquals("午前9:05", morning.toReminderTimeText(Language.JAPANESE))
        assertEquals("午後8:30", evening.toReminderTimeText(Language.JAPANESE))
        assertEquals("上午 9:05", morning.toReminderTimeText(Language.CHINESE_TRADITIONAL))
        assertEquals("下午 8:30", evening.toReminderTimeText(Language.CHINESE_TRADITIONAL))
        assertEquals("上午 9:05", morning.toReminderTimeText(Language.CHINESE_SIMPLIFIED))
        assertEquals("下午 8:30", evening.toReminderTimeText(Language.CHINESE_SIMPLIFIED))
        assertEquals("09:05", morning.toReminderTimeText(Language.SPANISH))
        assertEquals("20:30", evening.toReminderTimeText(Language.SPANISH))
        assertEquals("09:05", morning.toReminderTimeText(Language.GERMAN))
        assertEquals("20:30", evening.toReminderTimeText(Language.GERMAN))
        assertEquals("09:05", morning.toReminderTimeText(Language.FRENCH))
        assertEquals("20:30", evening.toReminderTimeText(Language.FRENCH))
    }
}
