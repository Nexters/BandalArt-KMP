package com.nexters.bandalart.appsintoss

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.nexters.bandalart.BandalartApp
import com.nexters.bandalart.di.metro.createAppGraph
import io.github.aakira.napier.Napier
import io.github.l2hyunwoo.ait.HostEvent
import io.github.l2hyunwoo.ait.RuntimeHost
import io.github.l2hyunwoo.ait.SafeAreaInsets
import io.github.l2hyunwoo.ait.createAppsInTossClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "compose-root") {
        val client = remember { createAppsInTossClient() }
        val scope = rememberCoroutineScope()
        val appGraph = remember(client, scope) { createAppGraph(WebPlatformBindings(client, scope)) }
        var insets by remember { mutableStateOf(SafeAreaInsets.Zero) }

        // 토스 뒤로가기 버튼은 열린 시트와 화면을 먼저 닫고, 닫을 것이 없으면 미니앱을 종료한다.
        val backInput = remember { DirectNavigationEventInput() }
        val backDispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
        DisposableEffect(backDispatcher) {
            backDispatcher.addInput(backInput)
            onDispose { backDispatcher.removeInput(backInput) }
        }
        NavigationBackHandler(
            state = rememberNavigationEventState(NavigationEventInfo.None),
            onBackCompleted = {
                if (client.host != RuntimeHost.BROWSER) {
                    scope.launch {
                        runCatching { client.screen.close() }.onFailure { Napier.w("미니앱 종료 실패", it) }
                    }
                }
            },
        )

        DisposableEffect(client) { onDispose { client.close() } }
        LaunchedEffect(client) {
            if (client.host == RuntimeHost.BROWSER) return@LaunchedEffect
            client.events.collect { event ->
                when (event) {
                    is HostEvent.SafeArea -> insets = event.insets
                    HostEvent.Back -> backInput.backCompleted()
                    HostEvent.Home -> Unit
                }
            }
        }

        // 토스 내비게이션 바가 WebView 위쪽에 있어 상단 여백은 더하지 않는다.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = insets.left.dp,
                        end = insets.right.dp,
                        bottom = insets.bottom.dp,
                    ),
        ) {
            BandalartApp(appGraph)
        }
    }
}
