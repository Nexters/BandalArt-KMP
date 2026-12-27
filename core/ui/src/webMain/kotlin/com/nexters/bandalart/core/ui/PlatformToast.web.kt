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

package com.nexters.bandalart.core.ui

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop

private const val TOAST_ELEMENT_ID = "bandalart-web-toast"
private const val TOAST_DURATION_MILLIS = 2_000

private var hideToastTimeoutId: Int? = null

@OptIn(ExperimentalWasmJsInterop::class)
actual fun showPlatformToast(message: String) {
    val body = document.body ?: return
    hideToastTimeoutId?.let { window.clearTimeout(it) }
    document.getElementById(TOAST_ELEMENT_ID)?.remove()

    val toast =
        (document.createElement("div") as HTMLElement).apply {
            id = TOAST_ELEMENT_ID
            textContent = message
            style.position = "fixed"
            style.left = "50%"
            style.bottom = "48px"
            style.transform = "translateX(-50%)"
            style.backgroundColor = "rgba(17, 24, 39, 0.9)"
            style.color = "#FFFFFF"
            style.padding = "10px 16px"
            style.borderRadius = "999px"
            style.fontSize = "14px"
            style.zIndex = "9999"
            style.setProperty("pointer-events", "none")
            style.maxWidth = "calc(100vw - 32px)"
            style.textAlign = "center"
        }
    body.appendChild(toast)
    hideToastTimeoutId =
        window.setTimeout(
            handler = {
                toast.remove()
                hideToastTimeoutId = null
                null
            },
            timeout = TOAST_DURATION_MILLIS,
        )
}
