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

package com.nexters.bandalart.widget

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LocalizationResourcesParityTest {
    @Test
    fun `compose resources cover all eight languages with matching keys and format specifiers`() {
        val baseDir = File("../core/designsystem/src/commonMain/composeResources")
        val directories =
            listOf(
                "values",
                "values-en",
                "values-ja",
                "values-b+zh+Hant",
                "values-b+zh+Hans",
                "values-es",
                "values-de",
                "values-fr",
            )
        assertXmlParity(
            baseDir = baseDir,
            directories = directories,
            allowEmptyKeys = setOf("delete_bandalart_taskcell_dialog_message"),
        )
    }

    @Test
    fun `composeApp Android notification resources cover all eight languages with matching keys and format specifiers`() {
        val baseDir = File("../composeApp/src/androidMain/res")
        val directories =
            listOf(
                "values",
                "values-ko",
                "values-ja",
                "values-b+zh+Hant",
                "values-b+zh+Hans",
                "values-es",
                "values-de",
                "values-fr",
            )
        assertXmlParity(
            baseDir = baseDir,
            directories = directories,
            allowEmptyKeys = emptySet(),
        )
    }

    private fun assertXmlParity(
        baseDir: File,
        directories: List<String>,
        allowEmptyKeys: Set<String>,
    ) {
        val parsed = directories.associateWith { dir -> parseStringsXml(File(baseDir, "$dir/strings.xml")) }
        val reference = parsed.getValue(directories.first())

        directories.drop(1).forEach { dir ->
            val current = parsed.getValue(dir)
            assertEquals(reference.keys, current.keys, "$baseDir/$dir keys mismatch")
            reference.forEach { (key, refValue) ->
                val value = current.getValue(key)
                if (key !in allowEmptyKeys) {
                    assertTrue(value.isNotBlank(), "$baseDir/$dir has blank translation for $key")
                }
                assertEquals(
                    extractFormatSpecifiers(refValue),
                    extractFormatSpecifiers(value),
                    "$baseDir/$dir format specifier mismatch for $key",
                )
            }
        }
    }

    private fun parseStringsXml(file: File): Map<String, String> {
        val document =
            DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .parse(file)
        val strings = document.getElementsByTagName("string")
        val result = linkedMapOf<String, String>()
        for (index in 0 until strings.length) {
            val node = strings.item(index)
            val name = node.attributes.getNamedItem("name").nodeValue
            assertTrue(name !in result, "Duplicate key $name in ${file.path}")
            result[name] = node.textContent
        }
        return result
    }

    private fun extractFormatSpecifiers(text: String): List<String> =
        FORMAT_SPECIFIER_REGEX
            .findAll(text)
            .map { it.value }
            .sorted()
            .toList()

    private companion object {
        val FORMAT_SPECIFIER_REGEX = Regex("""%(?:\d+\$)?[sd]|%%|%(?!\d+\$[sd])""")
    }
}
