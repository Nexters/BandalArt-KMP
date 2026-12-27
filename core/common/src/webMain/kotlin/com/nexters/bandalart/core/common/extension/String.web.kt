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

package com.nexters.bandalart.core.common.extension

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlinx.datetime.LocalDateTime as KotlinLocalDateTime

actual class LocalDateTime(
    private val datetime: KotlinLocalDateTime
) {
    actual val year: Int get() = datetime.year
    actual val monthValue: Int get() = datetime.month.number
    actual val dayOfMonth: Int get() = datetime.day

    actual override fun toString(): String = datetime.format("yyyy-MM-dd'T'HH:mm")

    actual companion object {
        actual fun now(): LocalDateTime = LocalDateTime(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))

        actual fun parse(date: String): LocalDateTime = LocalDateTime(KotlinLocalDateTime.parse(date))

        actual fun parse(
            date: String,
            pattern: String
        ): LocalDateTime = LocalDateTime(KotlinLocalDateTime.parse(date, dateTimeFormat(pattern)))
    }
}

@OptIn(FormatStringsInDatetimeFormats::class)
private fun dateTimeFormat(pattern: String) = KotlinLocalDateTime.Format { byUnicodePattern(pattern) }

private fun KotlinLocalDateTime.format(pattern: String): String = dateTimeFormat(pattern).format(this)

actual fun String.toColor(): Color {
    val hex = removePrefix("#")
    return Color(
        red = hex.substring(0, 2).toInt(16),
        green = hex.substring(2, 4).toInt(16),
        blue = hex.substring(4, 6).toInt(16),
    )
}
