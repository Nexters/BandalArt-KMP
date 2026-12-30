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

package com.nexters.bandalart.core.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LocaleTest {
    @Test
    fun resolvesAllEightSupportedLanguagesFromLanguageTags() {
        assertEquals(Language.KOREAN, Language.fromLanguageTag("ko"))
        assertEquals(Language.KOREAN, Language.fromLanguageTag("ko-KR"))
        assertEquals(Language.KOREAN, Language.fromLanguageTag("ko-US"))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("en-US"))
        assertEquals(Language.JAPANESE, Language.fromLanguageTag("ja-JP"))
        assertEquals(Language.JAPANESE, Language.fromLanguageTag("ja-US"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-Hant"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-Hant-TW"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-Hant-HK"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-TW"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-HK"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLanguageTag("zh-MO"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh-Hans"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh-Hans-CN"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh-Hans-SG"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh-CN"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh-SG"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLanguageTag("zh"))
        assertEquals(Language.SPANISH, Language.fromLanguageTag("es-ES"))
        assertEquals(Language.SPANISH, Language.fromLanguageTag("es-MX"))
        assertEquals(Language.SPANISH, Language.fromLanguageTag("es-419"))
        assertEquals(Language.GERMAN, Language.fromLanguageTag("de-DE"))
        assertEquals(Language.GERMAN, Language.fromLanguageTag("de-AT"))
        assertEquals(Language.GERMAN, Language.fromLanguageTag("de-CH"))
        assertEquals(Language.FRENCH, Language.fromLanguageTag("fr-FR"))
        assertEquals(Language.FRENCH, Language.fromLanguageTag("fr-CA"))
    }

    @Test
    fun fallsBackToEnglishForUnsupportedOrBlankTags() {
        assertEquals(Language.ENGLISH, Language.fromLanguageTag(null))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag(""))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("no"))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("nb-NO"))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("it-IT"))
    }

    @Test
    fun resolvesChineseScriptBeforeRegionInFromLocale() {
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLocale(language = "zh", script = "Hant", region = "US"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLocale(language = "zh", script = "Hans", region = "TW"))
        assertEquals(Language.CHINESE_TRADITIONAL, Language.fromLocale(language = "zh", region = "TW"))
        assertEquals(Language.CHINESE_SIMPLIFIED, Language.fromLocale(language = "zh", region = "CN"))
    }
}
