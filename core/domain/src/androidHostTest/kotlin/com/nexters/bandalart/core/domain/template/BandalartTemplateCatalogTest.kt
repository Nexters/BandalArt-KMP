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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BandalartTemplateCatalogTest {
    @Test
    fun catalogContainsTenUniqueVersionedTemplatesWithinGridCapacity() {
        val templates = BandalartTemplateCatalog.templates

        assertEquals(10, templates.size)
        assertEquals(BandalartTemplateId.entries.toSet(), templates.map { it.id }.toSet())
        assertEquals(templates.size, templates.map { it.id }.distinct().size)
        assertTrue(templates.all { it.id.storedValue.endsWith("_v1") })
        assertTrue(templates.all { it.subGoals.size <= 4 })
        assertTrue(templates.flatMap { it.subGoals }.all { it.tasks.size <= 5 })
        assertTrue(templates.all { it.title.length <= 15 })
        assertTrue(templates.flatMap { it.subGoals }.all { it.title.length <= 15 })
        assertTrue(templates.flatMap { it.subGoals }.flatMap { it.tasks }.all { it.length <= 15 })
    }

    @Test
    fun storedIdsRoundTripAndUnknownIdsRemainUnsupported() {
        BandalartTemplateId.entries.forEach { id ->
            assertEquals(id, BandalartTemplateId.fromStoredValue(id.storedValue))
        }
        assertEquals(null, BandalartTemplateId.fromStoredValue("unknown_v1"))
    }
}
