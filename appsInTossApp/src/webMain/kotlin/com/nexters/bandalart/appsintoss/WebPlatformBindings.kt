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

import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.save_bandalart_image_failed
import com.nexters.bandalart.core.common.AppVersionProvider
import com.nexters.bandalart.core.common.ImageHandlerProvider
import com.nexters.bandalart.core.common.NoOpAdPrivacyOptionsHost
import com.nexters.bandalart.core.common.NoOpBannerAdHost
import com.nexters.bandalart.core.common.NoOpExitDialogHost
import com.nexters.bandalart.core.common.NoOpInAppReviewGateway
import com.nexters.bandalart.core.common.NoOpRewardedAdGateway
import com.nexters.bandalart.core.common.PlatformFeatures
import com.nexters.bandalart.core.data.backup.BackupApiConfig
import com.nexters.bandalart.core.database.BandalartDatabaseFactory
import com.nexters.bandalart.core.datastore.BandalartDataStoreFactory
import com.nexters.bandalart.core.domain.ads.NoOpAdTrackingPermission
import com.nexters.bandalart.core.domain.premium.NoOpPremiumPurchaseGateway
import com.nexters.bandalart.core.domain.backup.DeviceBackupKeyProvider
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.NoOpDeadlineReminderScheduler
import com.nexters.bandalart.core.domain.notification.NoOpWeeklyReviewReminderScheduler
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.core.domain.widget.UnsupportedHomeWidgetSupport
import com.nexters.bandalart.di.metro.PlatformBindings
import io.github.aakira.napier.Napier
import io.github.l2hyunwoo.ait.AppsInTossClient
import io.github.l2hyunwoo.ait.RuntimeHost
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.w3c.dom.HTMLAnchorElement

private const val WEB_APP_VERSION = "1.0.0"

internal class WebPlatformBindings(
    private val client: AppsInTossClient,
    private val scope: CoroutineScope,
) : PlatformBindings {
    override val platformFeatures =
        PlatformFeatures(
            isAdRequiredForExtraSlot = false,
            isThemeSelectable = false,
            isCloudBackupVisible = false,
            isContactVisible = false,
            isImageShareVisible = false,
            isBackButtonVisible = false,
        )
    override val databaseFactory = BandalartDatabaseFactory(createSQLiteDriver())
    override val dataStoreFactory = BandalartDataStoreFactory()
    override val appVersionProvider = AppVersionProvider(WEB_APP_VERSION)
    override val bannerAdHost = NoOpBannerAdHost
    override val exitDialogHost = NoOpExitDialogHost
    override val adPrivacyOptionsHost = NoOpAdPrivacyOptionsHost
    override val imageHandlerProvider =
        ImageHandlerProvider { base64, fileName ->
            savePng(base64 = base64, fileName = fileName)
        }
    override val inAppReviewGateway = NoOpInAppReviewGateway
    override val supportMailLauncher = WebSupportMailLauncher(client, scope)
    override val rewardedAdGateway = NoOpRewardedAdGateway
    override val deadlineReminderScheduler = NoOpDeadlineReminderScheduler
    override val deadlineNotificationAuthorization = NoOpDeadlineNotificationAuthorization
    override val weeklyReviewNotificationAuthorization =
        WeeklyReviewNotificationAuthorization(deadlineNotificationAuthorization)
    override val weeklyReviewReminderScheduler = NoOpWeeklyReviewReminderScheduler
    override val homeWidgetSupport = UnsupportedHomeWidgetSupport
    override val adTrackingPermission = NoOpAdTrackingPermission
    override val premiumPurchaseGateway = NoOpPremiumPurchaseGateway
    override val backupApiConfig = BackupApiConfig(url = "", publishableKey = "")
    override val deviceBackupKeyProvider = DeviceBackupKeyProvider { null }

    private fun savePng(
        base64: String,
        fileName: String,
    ) {
        if (client.host == RuntimeHost.BROWSER) {
            val link =
                (document.createElement("a") as HTMLAnchorElement).apply {
                    href = "data:image/png;base64,$base64"
                    download = fileName
                }
            link.click()
            return
        }
        scope.launch {
            runCatching {
                client.file.saveBase64(
                    data = base64,
                    fileName = fileName,
                    mimeType = "image/png",
                )
            }.onFailure {
                Napier.w("이미지 저장 실패", it)
                showWebToast(getString(Res.string.save_bandalart_image_failed))
            }
        }
    }
}
