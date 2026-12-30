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
package com.nexters.bandalart.feature.complete.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CompleteMotionTest {
    @Test
    fun playsEntranceOnlyWhenMotionEnabled() {
        assertTrue(shouldPlayCompleteEntrance(enabled = true))
        assertFalse(shouldPlayCompleteEntrance(enabled = false))
    }

    @Test
    fun cardAndEmojiSettleAtFinalStateWhenComplete() {
        assertEquals(0f, completeCardAlpha(0f), 0.001f)
        assertEquals(24f, completeCardTranslationY(0f, maxOffsetPx = 24f), 0.001f)
        assertTrue(completeEmojiScale(0f) < 1f)

        val end = COMPLETE_ENTRANCE_MILLIS.toFloat()
        assertEquals(1f, completeCardAlpha(end), 0.001f)
        assertEquals(1f, completeCardScale(end), 0.001f)
        assertEquals(0f, completeCardTranslationY(end, maxOffsetPx = 24f), 0.001f)
        assertEquals(1f, completeEmojiScale(end), 0.001f)
        assertEquals(0f, completeEmojiRotation(end), 0.001f)
    }
}
