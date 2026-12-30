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

package com.nexters.bandalart.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.pretendard_bold
import bandalart.core.designsystem.generated.resources.pretendard_medium
import bandalart.core.designsystem.generated.resources.pretendard_regular
import bandalart.core.designsystem.generated.resources.pretendard_semi_bold
import org.jetbrains.compose.resources.Font

@Composable
actual fun pretendardFontFamily(): FontFamily =
    FontFamily(
        Font(Res.font.pretendard_bold, FontWeight.Bold, FontStyle.Normal),
        Font(Res.font.pretendard_medium, FontWeight.Medium, FontStyle.Normal),
        Font(Res.font.pretendard_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.pretendard_semi_bold, FontWeight.SemiBold, FontStyle.Normal),
    )
