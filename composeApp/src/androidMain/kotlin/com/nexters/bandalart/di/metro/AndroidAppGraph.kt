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

package com.nexters.bandalart.di.metro

import android.app.Application
import android.content.Intent
import com.nexters.bandalart.backup.AndroidDeviceBackupKeyProvider
import com.nexters.bandalart.core.common.AndroidSupportMailLauncher
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.common.BannerAdHost
import com.nexters.bandalart.core.common.AdPrivacyOptionsHost
import com.nexters.bandalart.core.common.ExitDialogHost
import com.nexters.bandalart.core.common.NoOpAdPrivacyOptionsHost
import com.nexters.bandalart.core.common.ImageHandlerProvider
import com.nexters.bandalart.core.common.InAppReviewGateway
import com.nexters.bandalart.core.common.NoOpInAppReviewGateway
import com.nexters.bandalart.core.common.PlatformFeatures
import com.nexters.bandalart.core.common.RewardedAdGateway
import com.nexters.bandalart.core.database.BandalartDatabaseFactory
import com.nexters.bandalart.core.data.backup.BackupApiConfig
import com.nexters.bandalart.core.datastore.BandalartDataStoreFactory
import com.nexters.bandalart.core.domain.ads.NoOpAdTrackingPermission
import com.nexters.bandalart.core.domain.premium.NoOpPremiumPurchaseGateway
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseGateway
import com.nexters.bandalart.core.domain.backup.DeviceBackupKeyProvider
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.domain.entity.BandalartEntity
import com.nexters.bandalart.core.domain.entity.BandalartWidgetSnapshot
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.notification.AndroidDeadlineNotificationAuthorization
import com.nexters.bandalart.widget.AndroidHomeWidgetSupport
import com.nexters.bandalart.notification.AndroidDeadlineReminderScheduler
import com.nexters.bandalart.notification.AndroidDeadlineReminderDependencies
import com.nexters.bandalart.notification.AndroidDeadlineReminderDependenciesRegistry
import com.nexters.bandalart.notification.AndroidWeeklyReviewReminderScheduler
import com.nexters.bandalart.notification.WeeklyReviewReminderWork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class AndroidWidgetRecentSelection(
    val bandalartId: Long,
    val subGoalId: Long,
)

private class AndroidPlatformBindings(
    application: Application,
    override val bannerAdHost: BannerAdHost,
    override val exitDialogHost: ExitDialogHost,
    override val adPrivacyOptionsHost: AdPrivacyOptionsHost,
    override val rewardedAdGateway: RewardedAdGateway,
    override val inAppReviewGateway: InAppReviewGateway,
    override val premiumPurchaseGateway: PremiumPurchaseGateway,
    override val backupApiConfig: BackupApiConfig,
) : PlatformBindings {
    override val platformFeatures = PlatformFeatures()
    override val databaseFactory = BandalartDatabaseFactory(application)
    override val dataStoreFactory = BandalartDataStoreFactory(application)
    override val appVersionProvider = AppVersionProvider(application)
    override val imageHandlerProvider = ImageHandlerProvider(application)
    override val supportMailLauncher = AndroidSupportMailLauncher(application)
    override val deadlineReminderScheduler = AndroidDeadlineReminderScheduler(application)
    override val deadlineNotificationAuthorization = AndroidDeadlineNotificationAuthorization(application)
    override val weeklyReviewNotificationAuthorization =
        WeeklyReviewNotificationAuthorization(
            AndroidDeadlineNotificationAuthorization(application, WeeklyReviewReminderWork.CHANNEL_ID),
        )
    override val weeklyReviewReminderScheduler = AndroidWeeklyReviewReminderScheduler(application)
    override val homeWidgetSupport = AndroidHomeWidgetSupport(application)
    override val adTrackingPermission = NoOpAdTrackingPermission
    override val deviceBackupKeyProvider: DeviceBackupKeyProvider =
        if (backupApiConfig.isConfigured) AndroidDeviceBackupKeyProvider(application) else DeviceBackupKeyProvider { null }
}

fun createAndroidAppGraph(
    application: Application,
    bannerAdHost: BannerAdHost,
    exitDialogHost: ExitDialogHost,
    rewardedAdGateway: RewardedAdGateway,
    inAppReviewGateway: InAppReviewGateway = NoOpInAppReviewGateway,
    adPrivacyOptionsHost: AdPrivacyOptionsHost = NoOpAdPrivacyOptionsHost,
    premiumPurchaseGateway: PremiumPurchaseGateway = NoOpPremiumPurchaseGateway,
    backupApiConfig: BackupApiConfig = BackupApiConfig(url = "", publishableKey = ""),
): AppGraph =
    createAppGraph(
        AndroidPlatformBindings(
            application,
            bannerAdHost,
            exitDialogHost,
            adPrivacyOptionsHost,
            rewardedAdGateway,
            inAppReviewGateway,
            premiumPurchaseGateway,
            backupApiConfig,
        ),
    )

fun installAndroidDeadlineReminderInfrastructure(
    appGraph: AppGraph,
    launchIntentFactory: (batchId: String, bandalartId: Long) -> Intent,
    weeklyReviewLaunchIntentFactory: () -> Intent,
    notificationCapture: (
        notificationId: Int,
        title: String,
        body: String,
        data: Map<String, String>,
    ) -> Unit,
) {
    AndroidDeadlineReminderDependenciesRegistry.install(
        object : AndroidDeadlineReminderDependencies {
            override val deadlineReminderProjectionRepository
                get() = appGraph.deadlineReminderProjectionRepository
            override val settingsRepository
                get() = appGraph.settingsRepository
            override val deadlineNotificationAuthorization
                get() = appGraph.deadlineNotificationAuthorization
            override val deadlineReminderReconciler
                get() = appGraph.deadlineReminderReconciler
            override val weeklyReviewNotificationAuthorization
                get() = appGraph.weeklyReviewNotificationAuthorization
            override val weeklyReviewReminderReconciler
                get() = appGraph.weeklyReviewReminderReconciler

            override fun createDeadlineNotificationLaunchIntent(
                batchId: String,
                bandalartId: Long,
            ): Intent = launchIntentFactory(batchId, bandalartId)

            override fun createWeeklyReviewLaunchIntent(): Intent = weeklyReviewLaunchIntentFactory()

            override fun captureDeadlineNotification(
                notificationId: Int,
                title: String,
                body: String,
                data: Map<String, String>,
            ) {
                notificationCapture(notificationId, title, body, data)
            }
        },
    )
}

suspend fun reconcileAndroidDeadlineReminders(appGraph: AppGraph) {
    appGraph.deadlineReminderReconciler.reconcileAll()
    appGraph.weeklyReviewReminderReconciler.reconcile()
}

fun recordAndroidDeadlineNotificationLaunch(
    appGraph: AppGraph,
    bandalartId: Long,
) {
    appGraph.deadlineNotificationLaunchTarget.record(bandalartId)
}

fun recordAndroidWeeklyReviewLaunch(appGraph: AppGraph) {
    appGraph.weeklyReviewLaunchTarget.record()
}

fun recordAndroidWidgetLaunch(
    appGraph: AppGraph,
    bandalartId: Long,
) {
    appGraph.bandalartWidgetLaunchTarget.record(bandalartId)
}

fun observeAndroidWidgetStateChanges(appGraph: AppGraph): Flow<AndroidWidgetRecentSelection> =
    combine(
        appGraph.bandalartRepository.getBandalartList(),
        appGraph.bandalartDataStore.recentBandalartSelection,
    ) { _, selection ->
        AndroidWidgetRecentSelection(
            bandalartId = selection.bandalartId,
            subGoalId = selection.subGoalId,
        )
    }

fun observeAndroidWidgetBandalarts(appGraph: AppGraph): Flow<List<BandalartEntity>> = appGraph.bandalartRepository.getBandalartList()

suspend fun setAndroidWidgetRecentBandalartId(
    appGraph: AppGraph,
    bandalartId: Long,
) {
    appGraph.bandalartRepository.setRecentBandalartId(bandalartId)
}

suspend fun setAndroidWidgetRecentSubGoalId(
    appGraph: AppGraph,
    bandalartId: Long,
    subGoalId: Long,
) {
    appGraph.bandalartRepository.setRecentSubGoalId(bandalartId, subGoalId)
}

suspend fun getAndroidWidgetSubGoals(
    appGraph: AppGraph,
    bandalartId: Long,
): List<BandalartCellEntity> {
    val mainCell = appGraph.bandalartRepository.getBandalartMainCell(bandalartId) ?: return emptyList()
    return appGraph.bandalartRepository.getChildCells(mainCell.id)
}

suspend fun getAndroidWidgetSnapshot(
    appGraph: AppGraph,
    bandalartId: Long,
    subGoalId: Long?,
): BandalartWidgetSnapshot? = appGraph.bandalartWidgetRepository.getSnapshot(bandalartId, subGoalId)

suspend fun setAndroidWidgetTaskCompleted(
    appGraph: AppGraph,
    bandalartId: Long,
    subGoalId: Long,
    taskId: Long,
    completed: Boolean,
): BandalartWidgetSnapshot? =
    appGraph.bandalartWidgetRepository.setTaskCompleted(
        bandalartId = bandalartId,
        subGoalId = subGoalId,
        taskId = taskId,
        completed = completed,
    )

suspend fun recordRewardedCreation(
    appGraph: AppGraph,
    requestId: Long,
): Boolean = appGraph.bandalartSlotRepository.grantRewardedCreation(requestId) != null
