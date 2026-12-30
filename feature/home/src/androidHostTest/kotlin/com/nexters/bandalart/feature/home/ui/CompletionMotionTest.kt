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
package com.nexters.bandalart.feature.home.ui

import com.nexters.bandalart.feature.home.ui.bandalart.GROUP_WAVE_MILLIS
import com.nexters.bandalart.feature.home.ui.bandalart.TEMPLATE_REVEAL_MILLIS
import com.nexters.bandalart.feature.home.ui.bandalart.groupWaveScale
import com.nexters.bandalart.feature.home.ui.bandalart.shouldPlayCompletion
import com.nexters.bandalart.feature.home.ui.bandalart.shouldPlayTemplateReveal
import com.nexters.bandalart.feature.home.ui.bandalart.templateBoardDistance
import com.nexters.bandalart.feature.home.ui.bandalart.templateRevealAlpha
import com.nexters.bandalart.feature.home.ui.bandalart.templateRevealScale
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CompletionMotionTest {
    @Test
    fun playsOnlyWhenCellBecomesCompleted() {
        assertTrue(shouldPlayCompletion(wasCompleted = false, isCompleted = true, enabled = true))
        assertFalse(shouldPlayCompletion(wasCompleted = true, isCompleted = true, enabled = true))
        assertFalse(shouldPlayCompletion(wasCompleted = true, isCompleted = false, enabled = true))
        assertFalse(shouldPlayCompletion(wasCompleted = false, isCompleted = true, enabled = false))
    }

    @Test
    fun waveReachesFartherCellsLaterAndEndsAtOriginalScale() {
        assertTrue(groupWaveScale(elapsedMillis = 350f, distance = 0) > 1f)
        assertEquals(1f, groupWaveScale(elapsedMillis = 350f, distance = 1), 0.001f)
        for (distance in 0..3) {
            assertEquals(1f, groupWaveScale(GROUP_WAVE_MILLIS.toFloat(), distance), 0.001f)
        }
    }

    @Test
    fun emphasizesBarOnlyWhenRatioIncreasesOnSameTable() {
        assertFalse(isRatioIncreased(shown = null, bandalartId = 1L, completionRatio = 40))
        assertTrue(isRatioIncreased(shown = 1L to 40, bandalartId = 1L, completionRatio = 45))
        assertFalse(isRatioIncreased(shown = 1L to 40, bandalartId = 1L, completionRatio = 35))
        assertFalse(isRatioIncreased(shown = 1L to 40, bandalartId = 2L, completionRatio = 80))
    }

    @Test
    fun templateRevealRipplesFromCenterAndSettlesAtFullVisibility() {
        assertTrue(shouldPlayTemplateReveal(enabled = true))
        assertFalse(shouldPlayTemplateReveal(enabled = false))

        assertEquals(0, templateBoardDistance(boardRow = 2, boardCol = 2))
        assertEquals(1, templateBoardDistance(boardRow = 1, boardCol = 1))
        assertEquals(1, templateBoardDistance(boardRow = 3, boardCol = 3))
        assertEquals(2, templateBoardDistance(boardRow = 0, boardCol = 0))
        assertEquals(2, templateBoardDistance(boardRow = 4, boardCol = 4))

        assertTrue(templateRevealAlpha(elapsedMillis = 50f, distance = 0) > 0f)
        assertEquals(0f, templateRevealAlpha(elapsedMillis = 50f, distance = 1), 0.001f)
        for (distance in 0..2) {
            assertEquals(1f, templateRevealAlpha(TEMPLATE_REVEAL_MILLIS.toFloat(), distance), 0.001f)
            assertEquals(1f, templateRevealScale(TEMPLATE_REVEAL_MILLIS.toFloat(), distance), 0.001f)
        }
    }

    @Test
    fun animatesStreakOnlyWhenIncreasingOnSameTable() {
        assertFalse(shouldAnimateStreakIncrease(previous = null, bandalartId = 1L, streak = 3, enabled = true))
        assertTrue(shouldAnimateStreakIncrease(previous = 1L to 3, bandalartId = 1L, streak = 4, enabled = true))
        assertFalse(shouldAnimateStreakIncrease(previous = 1L to 3, bandalartId = 1L, streak = 3, enabled = true))
        assertFalse(shouldAnimateStreakIncrease(previous = 1L to 3, bandalartId = 1L, streak = 2, enabled = true))
        assertFalse(shouldAnimateStreakIncrease(previous = 1L to 3, bandalartId = 2L, streak = 5, enabled = true))
        assertFalse(shouldAnimateStreakIncrease(previous = 1L to 3, bandalartId = 1L, streak = 4, enabled = false))
    }

    @Test
    fun popsCompleteBadgeOnlyWhenBecomingCompletedOnSameTable() {
        assertFalse(shouldPlayCompleteBadgePop(previous = null, bandalartId = 1L, isCompleted = true, enabled = true))
        assertTrue(shouldPlayCompleteBadgePop(previous = 1L to false, bandalartId = 1L, isCompleted = true, enabled = true))
        assertFalse(shouldPlayCompleteBadgePop(previous = 1L to true, bandalartId = 1L, isCompleted = true, enabled = true))
        assertFalse(shouldPlayCompleteBadgePop(previous = 1L to false, bandalartId = 2L, isCompleted = true, enabled = true))
        assertFalse(shouldPlayCompleteBadgePop(previous = 1L to false, bandalartId = 1L, isCompleted = true, enabled = false))
    }

    @Test
    fun popsEmojiOnlyWhenChangedToNonEmptyOnSameTable() {
        assertFalse(shouldPlayEmojiPop(previous = null, bandalartId = 1L, emoji = "🎯", enabled = true))
        assertTrue(shouldPlayEmojiPop(previous = 1L to "🎯", bandalartId = 1L, emoji = "🔥", enabled = true))
        assertTrue(shouldPlayEmojiPop(previous = 1L to null, bandalartId = 1L, emoji = "🔥", enabled = true))
        assertFalse(shouldPlayEmojiPop(previous = 1L to "🎯", bandalartId = 1L, emoji = "🎯", enabled = true))
        assertFalse(shouldPlayEmojiPop(previous = 1L to "🎯", bandalartId = 1L, emoji = "", enabled = true))
        assertFalse(shouldPlayEmojiPop(previous = 1L to "🎯", bandalartId = 2L, emoji = "🔥", enabled = true))
        assertFalse(shouldPlayEmojiPop(previous = 1L to "🎯", bandalartId = 1L, emoji = "🔥", enabled = false))
    }
}
