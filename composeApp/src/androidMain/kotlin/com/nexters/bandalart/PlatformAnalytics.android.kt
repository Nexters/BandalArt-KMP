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

package com.nexters.bandalart

import com.nexters.bandalart.core.domain.analytics.UserAction
import com.nexters.bandalart.core.domain.analytics.UserActionTracker
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.analytics.FirebaseAnalyticsEvents
import dev.gitlive.firebase.analytics.FirebaseAnalyticsParam
import dev.gitlive.firebase.analytics.analytics
import dev.gitlive.firebase.analytics.logEvent

internal object FirebaseUserActionTracker : UserActionTracker {
    override fun track(action: UserAction) {
        Firebase.analytics.logEvent(action.name) {
            action.params.forEach { (key, value) -> param(key, value) }
        }
    }
}

internal actual fun createPlatformUserActionTracker(): UserActionTracker = FirebaseUserActionTracker

internal actual fun logScreenView(analyticsScreen: AnalyticsScreen) {
    Firebase.analytics.logEvent(FirebaseAnalyticsEvents.SCREEN_VIEW) {
        param(FirebaseAnalyticsParam.SCREEN_NAME, analyticsScreen.name)
        param(FirebaseAnalyticsParam.SCREEN_CLASS, analyticsScreen.className)
    }
}
