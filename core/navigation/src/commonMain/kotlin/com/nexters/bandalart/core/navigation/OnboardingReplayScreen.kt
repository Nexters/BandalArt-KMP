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

package com.nexters.bandalart.core.navigation

import com.slack.circuit.runtime.screen.ParcelableScreen

/** 설정에서 온보딩을 다시 볼 때 쓰는 화면. 최초 온보딩과 달리 완료 상태를 바꾸지 않고 이전 화면으로 돌아간다. */
@CommonParcelize
data object OnboardingReplayScreen : ParcelableScreen
