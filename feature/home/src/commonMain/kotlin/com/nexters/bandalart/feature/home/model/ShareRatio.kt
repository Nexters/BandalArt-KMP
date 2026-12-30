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

package com.nexters.bandalart.feature.home.model

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * 공유 이미지 비율. [size]에 [density]를 곱한 값이 이미지 픽셀 크기다(짧은 변이 항상 1080px).
 * 4:5와 1:1은 표 글자가 줄지 않도록 캔버스를 키우고 밀도를 낮췄다.
 */
enum class ShareRatio(
    val label: String,
    val size: DpSize,
    val density: Float,
) {
    STORY(label = "9:16", size = DpSize(360.dp, 640.dp), density = 3f),
    PORTRAIT(label = "4:5", size = DpSize(432.dp, 540.dp), density = 2.5f),
    SQUARE(label = "1:1", size = DpSize(540.dp, 540.dp), density = 2f),
    WIDE(label = "16:9", size = DpSize(640.dp, 360.dp), density = 3f),
}
