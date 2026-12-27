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

/** 플랫폼이 허용하는 기능. 쓸 수 없는 기능은 안내 문구 없이 화면에서 숨긴다. */
data class PlatformFeatures(
    val isAdRequiredForExtraSlot: Boolean = true,
    val isThemeSelectable: Boolean = true,
    val isCloudBackupVisible: Boolean = true,
    val isContactVisible: Boolean = true,
    val isImageShareVisible: Boolean = true,
    /** 플랫폼이 뒤로 가기 버튼을 직접 그리면 앱의 버튼은 숨긴다. */
    val isBackButtonVisible: Boolean = true,
)
