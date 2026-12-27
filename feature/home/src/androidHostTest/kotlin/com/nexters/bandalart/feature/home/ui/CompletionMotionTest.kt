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
import com.nexters.bandalart.feature.home.ui.bandalart.groupWaveScale
import com.nexters.bandalart.feature.home.ui.bandalart.shouldPlayCompletion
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
}
