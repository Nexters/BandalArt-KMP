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

package com.nexters.bandalart.core.common.utils

const val MANDATORY_UPDATE_PRIORITY_THRESHOLD = 4

fun isMandatoryUpdate(updatePriority: Int): Boolean = updatePriority >= MANDATORY_UPDATE_PRIORITY_THRESHOLD

/** 우선순위 0(일반 배포)은 Play 자동 업데이트에 맡기고, 1~3으로 배포한 버전만 선택 업데이트를 안내한다. */
fun shouldPromptFlexibleUpdate(updatePriority: Int): Boolean = updatePriority in 1 until MANDATORY_UPDATE_PRIORITY_THRESHOLD
