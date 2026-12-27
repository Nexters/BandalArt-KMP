package com.nexters.bandalart.appsintoss

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import io.github.l2hyunwoo.ait.HostEvent
import io.github.l2hyunwoo.ait.RuntimeHost
import io.github.l2hyunwoo.ait.SafeAreaInsets
import io.github.l2hyunwoo.ait.createAppsInTossClient

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "compose-root") {
        val client = remember { createAppsInTossClient() }
        var insets by remember { mutableStateOf(SafeAreaInsets.Zero) }
        var storageStatus by remember { mutableStateOf("저장소를 여는 중") }

        LaunchedEffect(Unit) { storageStatus = checkStorage() }
        DisposableEffect(client) { onDispose { client.close() } }
        LaunchedEffect(client) {
            if (client.host == RuntimeHost.BROWSER) return@LaunchedEffect
            client.events.collect { event ->
                when (event) {
                    is HostEvent.SafeArea -> insets = event.insets
                    HostEvent.Back -> client.screen.close()
                    HostEvent.Home -> Unit
                }
            }
        }

        FeasibilityScreen(
            host = client.host.name,
            storageStatus = storageStatus,
            // 토스 내비게이션 바가 WebView 위쪽에 있어 상단 여백은 더하지 않는다.
            modifier =
                Modifier.padding(
                    start = insets.left.dp,
                    end = insets.right.dp,
                    bottom = insets.bottom.dp,
                ),
        )
    }
}
