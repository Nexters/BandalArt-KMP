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

import com.nexters.bandalart.ads.IosAdPrivacyOptionsHost
import com.nexters.bandalart.ads.IosAdTrackingPermission
import com.nexters.bandalart.ads.IosAdsBridge
import com.nexters.bandalart.ads.IosBannerAdHost
import com.nexters.bandalart.ads.IosRewardedAdGateway
import com.nexters.bandalart.backup.BackupBuildConfig
import com.nexters.bandalart.backup.IosDeviceBackupKeyBridge
import com.nexters.bandalart.billing.IosPremiumPurchaseGateway
import com.nexters.bandalart.billing.IosPurchaseBridge
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.common.ImageHandlerProvider
import com.nexters.bandalart.core.common.IosInAppReviewGateway
import com.nexters.bandalart.core.common.NoOpExitDialogHost
import com.nexters.bandalart.core.common.IosSupportMailLauncher
import com.nexters.bandalart.core.common.PlatformFeatures
import com.nexters.bandalart.core.data.backup.BackupApiConfig
import com.nexters.bandalart.core.database.BandalartDatabaseFactory
import com.nexters.bandalart.core.datastore.BandalartDataStoreFactory
import com.nexters.bandalart.core.domain.backup.DeviceBackupKeyProvider
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.notification.IosDeadlineNotificationAuthorization
import com.nexters.bandalart.widget.IosHomeWidgetSupport
import com.nexters.bandalart.notification.IosDeadlineReminderScheduler
import com.nexters.bandalart.notification.IosWeeklyReviewReminderScheduler

private class IosPlatformBindings(
    adsBridge: IosAdsBridge,
    deviceBackupKeyBridge: IosDeviceBackupKeyBridge,
    purchaseBridge: IosPurchaseBridge,
) : PlatformBindings {
    override val platformFeatures = PlatformFeatures()
    override val databaseFactory = BandalartDatabaseFactory()
    override val dataStoreFactory = BandalartDataStoreFactory()
    override val appVersionProvider = AppVersionProvider()
    override val bannerAdHost = IosBannerAdHost(adsBridge)
    override val exitDialogHost = NoOpExitDialogHost
    override val adPrivacyOptionsHost = IosAdPrivacyOptionsHost(adsBridge)
    override val imageHandlerProvider = ImageHandlerProvider()
    override val inAppReviewGateway = IosInAppReviewGateway()
    override val supportMailLauncher = IosSupportMailLauncher()
    override val rewardedAdGateway = IosRewardedAdGateway(adsBridge)
    override val deadlineReminderScheduler = IosDeadlineReminderScheduler()
    override val deadlineNotificationAuthorization = IosDeadlineNotificationAuthorization()
    override val weeklyReviewNotificationAuthorization =
        WeeklyReviewNotificationAuthorization(deadlineNotificationAuthorization)
    override val weeklyReviewReminderScheduler = IosWeeklyReviewReminderScheduler()
    override val homeWidgetSupport = IosHomeWidgetSupport()
    override val adTrackingPermission = IosAdTrackingPermission(adsBridge)
    override val premiumPurchaseGateway = IosPremiumPurchaseGateway(purchaseBridge)
    override val backupApiConfig =
        BackupApiConfig(
            url = BackupBuildConfig.SUPABASE_URL,
            publishableKey = BackupBuildConfig.SUPABASE_PUBLISHABLE_KEY,
        )
    override val deviceBackupKeyProvider: DeviceBackupKeyProvider =
        if (backupApiConfig.isConfigured) {
            DeviceBackupKeyProvider(deviceBackupKeyBridge::getDeviceKey)
        } else {
            DeviceBackupKeyProvider { null }
        }
}

internal fun createIosAppGraph(
    adsBridge: IosAdsBridge,
    deviceBackupKeyBridge: IosDeviceBackupKeyBridge,
    purchaseBridge: IosPurchaseBridge,
): AppGraph = createAppGraph(IosPlatformBindings(adsBridge, deviceBackupKeyBridge, purchaseBridge))
