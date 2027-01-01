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

import android.app.Application
import android.content.Intent
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.nexters.bandalart.ads.AdsInitializer
import com.nexters.bandalart.ads.AdConsentManager
import com.nexters.bandalart.ads.AndroidBannerAdHost
import com.nexters.bandalart.ads.AndroidExitDialogHost
import com.nexters.bandalart.ads.AndroidRewardedAdGateway
import com.nexters.bandalart.ads.DelegatingRewardedAdGateway
import com.nexters.bandalart.billing.AndroidPremiumPurchaseGateway
import com.nexters.bandalart.core.data.backup.BackupApiConfig
import com.nexters.bandalart.di.metro.AppGraph
import com.nexters.bandalart.di.metro.createAndroidAppGraph
import com.nexters.bandalart.di.metro.installAndroidDeadlineReminderInfrastructure
import com.nexters.bandalart.di.metro.observeAndroidWidgetStateChanges
import com.nexters.bandalart.di.metro.reconcileAndroidDeadlineReminders
import com.nexters.bandalart.di.metro.recordRewardedCreation
import com.nexters.bandalart.review.AndroidInAppReviewGateway
import com.nexters.bandalart.widget.BandalartGlanceWidget
import com.nexters.bandalart.widget.BandalartWidgetProcessLifecycleObserver
import com.nexters.bandalart.widget.BandalartWidgetRefreshRunner
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import io.github.easyhooon.ding.Ding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class BandalartApplication : Application() {
    lateinit var appGraph: AppGraph
        private set
    private val adsInitializer by lazy { AdsInitializer(applicationContext) }
    internal val adConsentManager by lazy { AdConsentManager(applicationContext, adsInitializer) }
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val widgetRefreshRunner = BandalartWidgetRefreshRunner(::refreshWidgets)
    private val widgetProcessLifecycleObserver =
        BandalartWidgetProcessLifecycleObserver(
            onBackground = {
                applicationScope.launch { widgetRefreshRunner.refresh() }
            },
        )

    override fun onCreate() {
        super.onCreate()

        val rewardedAdGateway = DelegatingRewardedAdGateway()
        val inAppReviewGateway = AndroidInAppReviewGateway(this)
        val premiumPurchaseGateway = AndroidPremiumPurchaseGateway.create(this, applicationScope)
        val bannerAdHost = AndroidBannerAdHost(adsInitializer::awaitInitialized)
        val exitDialogHost = AndroidExitDialogHost(adsInitializer::awaitInitialized)
        appGraph =
            createAndroidAppGraph(
                application = this,
                bannerAdHost = bannerAdHost,
                exitDialogHost = exitDialogHost,
                adPrivacyOptionsHost = adConsentManager,
                rewardedAdGateway = rewardedAdGateway,
                inAppReviewGateway = inAppReviewGateway,
                premiumPurchaseGateway = premiumPurchaseGateway,
                backupApiConfig =
                    BackupApiConfig(
                        url = BuildConfig.SUPABASE_URL,
                        publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
                    ),
            )
        installAndroidDeadlineReminderInfrastructure(
            appGraph = appGraph,
            launchIntentFactory = { _, _ ->
                Intent(this, DeadlineNotificationTrampolineActivity::class.java)
            },
            weeklyReviewLaunchIntentFactory = {
                Intent(this, DeadlineNotificationTrampolineActivity::class.java)
            },
            notificationCapture = { notificationId, title, body, data ->
                Ding.captureNotification(
                    context = this,
                    source = "deadline-reminder",
                    notificationId = notificationId,
                    title = title,
                    body = body,
                    data = data,
                )
            },
        )
        rewardedAdGateway.delegate =
            AndroidRewardedAdGateway(
                application = this,
                awaitAdsInitialized = adsInitializer::awaitInitialized,
                recordReward = { requestId ->
                    recordRewardedCreation(appGraph, requestId)
                },
            )

        if (BuildConfig.DEBUG) {
            Napier.base(DebugAntilog())
        }

        Firebase.initialize(this)

        observeBandalartChangesForWidgets()
        ProcessLifecycleOwner.get().lifecycle.addObserver(widgetProcessLifecycleObserver)
        ProcessLifecycleOwner.get().lifecycle.addObserver(premiumPurchaseGateway)
    }

    internal fun reconcileDeadlineRemindersOnUserLaunch() {
        applicationScope.launch {
            reconcileAndroidDeadlineReminders(appGraph)
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private fun observeBandalartChangesForWidgets() {
        applicationScope.launch {
            observeAndroidWidgetStateChanges(appGraph).collect {
                widgetRefreshRunner.refresh()
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun refreshWidgets() {
        try {
            BandalartGlanceWidget().updateAll(this@BandalartApplication)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Napier.e("Failed to refresh widgets", exception, tag = "BandalartWidget")
        }
    }
}
