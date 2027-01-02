/*
 * Copyright 2025 easyhooon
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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.domain.premium.showsPassiveAds
import com.nexters.bandalart.core.ui.LocalPlatformFeatures
import com.nexters.bandalart.core.ui.LocalShowSnackbar
import com.nexters.bandalart.core.ui.PlatformHapticProvider
import com.nexters.bandalart.core.ui.component.emoji.preloadFluentEmojiCatalog
import com.nexters.bandalart.di.metro.AppGraph
import com.nexters.bandalart.feature.splash.SplashScreen
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.ui.BandalartSnackbar
import com.slack.circuit.backstack.rememberSaveableBackStack
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SNACKBAR_DURATION_MILLIS = 2_800L

@Composable
fun BandalartApp(appGraph: AppGraph) {
    key(appGraph) {
        val themeMode by appGraph.settingsRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
        val liquidGlassEnabled by appGraph.settingsRepository.liquidGlassEnabled.collectAsState(initial = true)
        val premiumStatus by appGraph.premiumRepository.status.collectAsState(initial = PremiumStatus.UNKNOWN)
        LaunchedEffect(premiumStatus) {
            appGraph.adTrackingPermission.setAdsEnabled(premiumStatus.showsPassiveAds)
        }
        val isDarkTheme = appGraph.platformFeatures.isThemeSelectable && themeMode.isDarkTheme(isSystemInDarkTheme())

        PlatformHapticProvider {
            BandalartTheme(darkTheme = isDarkTheme, liquidGlassEnabled = liquidGlassEnabled) {
                SystemBarAppearance(isDarkTheme)
                val snackbarHostState = remember { SnackbarHostState() }
                val backStack = rememberSaveableBackStack(root = SplashScreen)
                val navigator = rememberBandalartNavigator(backStack)
                val pendingWidgetLaunchId by
                    appGraph.bandalartWidgetLaunchTarget.pendingBandalartId.collectAsState()
                val currentScreen = backStack.topRecord?.screen ?: SplashScreen
                TrackScreenView(currentScreen)
                LaunchedEffect(Unit) {
                    preloadFluentEmojiCatalog()
                }
                appGraph.exitDialogHost.Content(
                    enabled = currentScreen is HomeScreen && premiumStatus.showsPassiveAds,
                )
                LaunchedEffect(pendingWidgetLaunchId, currentScreen) {
                    widgetLaunchDestination(currentScreen, pendingWidgetLaunchId)?.let { destination ->
                        navigator.resetRoot(destination)
                    }
                }
                val snackbarScope = rememberCoroutineScope()
                var snackbarJob by remember { mutableStateOf<Job?>(null) }
                val showSnackbar: suspend (String) -> Unit = { message ->
                    snackbarJob?.cancel()
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarJob =
                        snackbarScope.launch {
                            val hostJob =
                                launch {
                                    snackbarHostState.showSnackbar(
                                        message = message,
                                        duration = SnackbarDuration.Indefinite,
                                    )
                                }
                            delay(SNACKBAR_DURATION_MILLIS)
                            snackbarHostState.currentSnackbarData?.dismiss()
                            hostJob.cancel()
                        }
                }

                CircuitCompositionLocals(appGraph.circuit) {
                    CompositionLocalProvider(
                        LocalShowSnackbar provides showSnackbar,
                        LocalPlatformFeatures provides appGraph.platformFeatures,
                    ) {
                        Scaffold(
                            modifier = Modifier.enableTestTagsAsResourceId(),
                            snackbarHost = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    SnackbarHost(
                                        modifier =
                                            Modifier
                                                .statusBarsPadding()
                                                .padding(top = 72.dp, start = 20.dp, end = 20.dp),
                                        hostState = snackbarHostState,
                                        snackbar = {
                                            BandalartSnackbar(message = it.visuals.message)
                                        },
                                    )
                                }
                            },
                        ) { innerPadding ->
                            NavigableCircuitContent(
                                navigator = navigator,
                                backStack = backStack,
                                modifier = Modifier.padding(innerPadding),
                            )
                        }
                    }
                }
            }
        }
    }
}
