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

package com.nexters.bandalart.core.domain.template

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BandalartTemplateCatalogTest {
    @Test
    fun catalogContainsTenUniqueVersionedTemplatesWithinGridCapacityForAllEightLanguages() {
        assertEquals(8, BandalartTemplateLanguage.entries.size)

        BandalartTemplateLanguage.entries.forEach { language ->
            val templates = BandalartTemplateCatalog.templates(language)
            val maxLength = language.maxCellTitleLength

            assertEquals(10, templates.size, "$language should have 10 templates")
            assertEquals(BandalartTemplateId.entries.toSet(), templates.map { it.id }.toSet(), "$language template IDs mismatch")
            assertEquals(templates.size, templates.map { it.id }.distinct().size, "$language has duplicate template IDs")
            assertTrue(templates.all { it.id.storedValue.endsWith("_v1") })
            assertTrue(templates.all { it.subGoals.size <= 4 }, "$language exceeds 4 subGoals")
            assertTrue(templates.flatMap { it.subGoals }.all { it.tasks.size <= 5 }, "$language exceeds 5 tasks")
            assertTrue(templates.all { it.title.isNotBlank() && it.summary.isNotBlank() }, "$language has blank title or summary")
            assertTrue(
                templates.all { it.title.length <= maxLength },
                "$language title exceeds $maxLength chars: ${templates.filter { it.title.length > maxLength }.map { it.title }}",
            )
            assertTrue(
                templates.flatMap { it.subGoals }.all { it.title.isNotBlank() && it.title.length <= maxLength },
                "$language subGoal exceeds $maxLength chars: ${
                    templates.flatMap { it.subGoals }.filter { it.title.length > maxLength }.map { it.title }
                }",
            )
            assertTrue(
                templates.flatMap { it.subGoals }.flatMap { it.tasks }.all { it.isNotBlank() && it.length <= maxLength },
                "$language task exceeds $maxLength chars: ${
                    templates.flatMap { it.subGoals }.flatMap { it.tasks }.filter { it.length > maxLength }
                }",
            )
        }

        val traditional = BandalartTemplateCatalog.find(BandalartTemplateId.NEW_YEAR_GOALS_V1, BandalartTemplateLanguage.CHINESE_TRADITIONAL)
        val simplified = BandalartTemplateCatalog.find(BandalartTemplateId.NEW_YEAR_GOALS_V1, BandalartTemplateLanguage.CHINESE_SIMPLIFIED)
        assertNotEquals(traditional.title, simplified.title)
    }

    @Test
    fun templateLanguageTagsRoundTripAndUnknownTagsFallBackToEnglish() {
        BandalartTemplateLanguage.entries.forEach { language ->
            assertEquals(language, BandalartTemplateLanguage.fromLanguageTag(language.languageTag))
        }
        assertEquals(BandalartTemplateLanguage.ENGLISH, BandalartTemplateLanguage.fromLanguageTag("no"))
        assertEquals(BandalartTemplateLanguage.ENGLISH, BandalartTemplateLanguage.fromLanguageTag(null))
    }

    @Test
    fun storedIdsRoundTripAndUnknownIdsRemainUnsupported() {
        BandalartTemplateId.entries.forEach { id ->
            assertEquals(id, BandalartTemplateId.fromStoredValue(id.storedValue))
        }
        assertEquals(null, BandalartTemplateId.fromStoredValue("unknown_v1"))
    }

    @Test
    fun eachTemplateHasItsOwnMainColor() {
        val colors = BandalartTemplateId.entries.map { it.mainColor }

        assertEquals(colors.size, colors.distinct().size)
        assertTrue(colors.all { it.matches(Regex("#[0-9A-F]{6}")) })
    }

    @Test
    fun habitTemplatesEnableDailyResetByDefaultAcrossAllLanguages() {
        val expectedRoutineIds =
            setOf(
                BandalartTemplateId.DAILY_ROUTINE_V1,
                BandalartTemplateId.WORKOUT_HABIT_V1,
                BandalartTemplateId.READING_HABIT_V1,
                BandalartTemplateId.HEALTHY_EATING_V1,
            )

        BandalartTemplateLanguage.entries.forEach { language ->
            val routineIds =
                BandalartTemplateCatalog
                    .templates(language)
                    .filter { it.dailyResetEnabled }
                    .map { it.id }
                    .toSet()
            assertEquals(expectedRoutineIds, routineIds, "$language routine template IDs mismatch")
        }
    }
}
