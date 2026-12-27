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

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

// https://github.com/wisemuji/compose-would-you-rather-game/issues/2
class IOSLocale : Locale {
    override val language: Language
        get() = Language.fromLanguageTag(NSLocale.preferredLanguages().firstOrNull() as? String)
}

actual fun getLocale(): Locale = IOSLocale()
