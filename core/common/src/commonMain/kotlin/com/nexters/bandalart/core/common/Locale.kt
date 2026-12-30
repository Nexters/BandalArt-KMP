/*
 * Copyright 2025 easyhooon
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

package com.nexters.bandalart.core.common

interface Locale {
    val language: Language
}

enum class Language(
    val languageTag: String,
) {
    KOREAN("ko"),
    ENGLISH("en"),
    JAPANESE("ja"),
    CHINESE_TRADITIONAL("zh-Hant"),
    CHINESE_SIMPLIFIED("zh-Hans"),
    SPANISH("es"),
    GERMAN("de"),
    FRENCH("fr"),
    ;

    companion object {
        fun fromLocale(
            language: String,
            script: String = "",
            region: String = "",
        ): Language =
            when (language.lowercase()) {
                "ko" -> KOREAN
                "ja" -> JAPANESE
                "es" -> SPANISH
                "de" -> GERMAN
                "fr" -> FRENCH
                "zh" -> resolveChinese(script = script, region = region)
                else -> ENGLISH
            }

        fun fromLanguageTag(tag: String?): Language {
            val normalized = tag?.trim()?.takeIf { it.isNotEmpty() } ?: return ENGLISH
            val parts = normalized.replace('_', '-').split('-').filter { it.isNotEmpty() }
            val language = parts.firstOrNull().orEmpty()
            var script = ""
            var region = ""
            parts.drop(1).forEach { subtag ->
                when {
                    script.isEmpty() && subtag.length == 4 && subtag.all { it.isLetter() } -> script = subtag
                    region.isEmpty() && (subtag.length == 2 && subtag.all { it.isLetter() } || subtag.length == 3 && subtag.all { it.isDigit() }) ->
                        region = subtag
                }
            }
            return fromLocale(language = language, script = script, region = region)
        }

        private fun resolveChinese(
            script: String,
            region: String,
        ): Language =
            when {
                script.equals("hant", ignoreCase = true) -> CHINESE_TRADITIONAL
                script.equals("hans", ignoreCase = true) -> CHINESE_SIMPLIFIED
                region.uppercase() in TRADITIONAL_CHINESE_REGIONS -> CHINESE_TRADITIONAL
                else -> CHINESE_SIMPLIFIED
            }

        private val TRADITIONAL_CHINESE_REGIONS = setOf("TW", "HK", "MO")
    }
}

expect fun getLocale(): Locale
