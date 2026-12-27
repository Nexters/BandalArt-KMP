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

class BandalartWidgetLocalizationTest {
    @Test
    fun `widget resources cover all eight supported languages`() {
        val requiredKeys =
            setOf(
                "app_name",
                "app_name_dev",
                "bandalart_widget_name",
                "bandalart_widget_description",
                "bandalart_widget_loading",
                "bandalart_widget_preview_title",
                "bandalart_widget_preview_ratio",
                "bandalart_widget_unconfigured",
                "bandalart_widget_deleted",
                "bandalart_widget_completion_ratio",
                "bandalart_widget_remaining_tasks",
                "bandalart_widget_streak",
                "bandalart_widget_no_subgoal",
                "bandalart_widget_no_tasks",
                "bandalart_widget_unnamed_goal",
                "bandalart_widget_config_title",
                "bandalart_widget_config_section_title",
                "bandalart_widget_config_choose_goal",
                "bandalart_widget_config_create_first",
                "bandalart_widget_config_subgoal",
                "bandalart_widget_config_subgoal_description",
                "bandalart_widget_config_none",
                "bandalart_widget_config_unnamed_subgoal",
                "bandalart_widget_config_saving",
                "bandalart_widget_config_save",
                "exit_dialog_title",
                "exit_dialog_confirm",
                "exit_dialog_cancel",
                "exit_dialog_ad_label",
            )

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
        val translations = directories.associateWith(::resourceStrings)
        translations.forEach { (directory, strings) ->
            assertEquals(requiredKeys, strings.keys, "$directory keys mismatch")
            assertTrue(requiredKeys.all { strings.getValue(it).isNotBlank() }, "$directory has blank widget translations")
            assertTrue(strings.getValue("bandalart_widget_completion_ratio").contains("%1\$d%%"), "$directory ratio format mismatch")
            assertTrue(strings.getValue("bandalart_widget_remaining_tasks").contains("%1\$d"), "$directory remaining format mismatch")
            assertTrue(strings.getValue("bandalart_widget_streak").contains("%1\$d"), "$directory streak format mismatch")
        }
        assertEquals(
            8,
            translations.values
                .map { it.getValue("bandalart_widget_unconfigured") }
                .toSet()
                .size,
        )
    }

    private fun resourceStrings(directory: String): Map<String, String> {
        val document =
            DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .parse(File("src/main/res/$directory/strings.xml"))
        val strings = document.getElementsByTagName("string")
        return (0 until strings.length).associate { index ->
            val node = strings.item(index)
            node.attributes.getNamedItem("name").nodeValue to node.textContent
        }
    }
}
