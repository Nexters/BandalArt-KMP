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

package com.nexters.bandalart.appsintoss

import com.nexters.bandalart.core.common.SupportMailDraft
import com.nexters.bandalart.core.common.SupportMailLauncher
import com.nexters.bandalart.core.common.SupportMailOpenResult
import io.github.aakira.napier.Napier
import io.github.l2hyunwoo.ait.AppsInTossClient
import io.github.l2hyunwoo.ait.RuntimeHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class WebSupportMailLauncher(
    private val client: AppsInTossClient,
    private val scope: CoroutineScope,
) : SupportMailLauncher {
    override val platformName: String = "Web"

    override fun open(draft: SupportMailDraft): SupportMailOpenResult = SupportMailOpenResult.UNAVAILABLE

    override fun copyToClipboard(text: String): Boolean {
        if (client.host == RuntimeHost.BROWSER) {
            return copyTextInBrowser(text)
        }
        scope.launch {
            runCatching { client.clipboard.setText(text) }
                .onFailure { Napier.w("클립보드 복사 실패", it) }
        }
        return true
    }
}

internal expect fun copyTextInBrowser(text: String): Boolean
