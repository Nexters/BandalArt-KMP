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

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import kotlin.js.ExperimentalWasmJsInterop

private const val TOAST_ELEMENT_ID = "bandalart-web-toast"
private const val TOAST_DURATION_MILLIS = 2_800

private var hideToastTimeoutId: Int? = null

@OptIn(ExperimentalWasmJsInterop::class)
internal fun showWebToast(message: String) {
    val body = document.body ?: return
    hideToastTimeoutId?.let { window.clearTimeout(it) }
    document.getElementById(TOAST_ELEMENT_ID)?.remove()

    val toast =
        (document.createElement("div") as HTMLElement).apply {
            id = TOAST_ELEMENT_ID
            textContent = message
            style.position = "fixed"
            style.left = "50%"
            style.top = "72px"
            style.transform = "translateX(-50%)"
            style.backgroundColor = "rgba(31, 41, 55, 0.94)"
            style.color = "#F3F4F6"
            style.padding = "12px 20px"
            style.borderRadius = "24px"
            style.fontSize = "13px"
            style.fontWeight = "600"
            style.zIndex = "9999"
            style.setProperty("pointer-events", "none")
            style.maxWidth = "min(360px, calc(100vw - 40px))"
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
