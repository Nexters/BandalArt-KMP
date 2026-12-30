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

    // Compose Resources는 스크립트 없는 중국어 로케일(zh-TW 등)에서 Hans와 Hant가 모두 맞는다고 보고 예외를 던진다.
    // 지역별 디렉터리가 있어야 하나로 정해지므로, 있는지와 원본과 같은지를 함께 확인한다.
    @Test
    fun `script-less Chinese locales use the same strings as their script directories`() {
        val baseDir = File("../core/designsystem/src/commonMain/composeResources")
        val copies =
            mapOf(
                "values-zh" to "values-b+zh+Hans",
                "values-zh-rTW" to "values-b+zh+Hant",
                "values-zh-rHK" to "values-b+zh+Hant",
                "values-zh-rMO" to "values-b+zh+Hant",
            )
        copies.forEach { (copy, original) ->
            assertEquals(
                File(baseDir, "$original/strings.xml").readText(),
                File(baseDir, "$copy/strings.xml").readText(),
                "$copy must match $original",
            )
        }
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
