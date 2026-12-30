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

package com.nexters.bandalart.core.common.utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InAppUpdatePolicyTest {
    @Test
    fun normalReleaseDoesNotPromptFlexibleUpdate() {
        assertFalse(shouldPromptFlexibleUpdate(updatePriority = 0))
    }

    @Test
    fun onlyPriorityOneToThreePromptsFlexibleUpdate() {
        assertTrue(shouldPromptFlexibleUpdate(updatePriority = 1))
        assertTrue(shouldPromptFlexibleUpdate(updatePriority = 3))
        assertFalse(shouldPromptFlexibleUpdate(updatePriority = 4))
    }

    @Test
    fun priorityBelowFourIsNotMandatory() {
        assertFalse(isMandatoryUpdate(updatePriority = 0))
        assertFalse(isMandatoryUpdate(updatePriority = 3))
    }

    @Test
    fun priorityFourOrHigherUsesImmediateFlow() {
        assertTrue(isMandatoryUpdate(updatePriority = 4))
        assertTrue(isMandatoryUpdate(updatePriority = 5))
    }

    @Test
    fun semanticVersionDoesNotAffectMandatoryPolicy() {
        val minorFeaturePriority = 0
        val patchHotfixPriority = 4

        assertFalse(isMandatoryUpdate(updatePriority = minorFeaturePriority))
        assertTrue(isMandatoryUpdate(updatePriority = patchHotfixPriority))
    }
}
