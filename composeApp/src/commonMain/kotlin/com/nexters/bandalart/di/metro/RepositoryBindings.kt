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

package com.nexters.bandalart.di.metro

import com.nexters.bandalart.createPlatformUserActionTracker
import com.nexters.bandalart.core.data.backup.BackupApiConfig
import com.nexters.bandalart.core.data.backup.BackupLocalDataSource
import com.nexters.bandalart.core.data.backup.BackupRemoteDataSource
import com.nexters.bandalart.core.data.backup.BackupRpcClient
import com.nexters.bandalart.core.data.backup.BackupRpcMetadataRow
import com.nexters.bandalart.core.data.backup.BackupRpcRow
import com.nexters.bandalart.core.data.backup.DefaultCloudBackupRepository
import com.nexters.bandalart.core.data.backup.DefaultStartupBackupPolicy
import com.nexters.bandalart.core.data.backup.RoomBackupLocalDataSource
import com.nexters.bandalart.core.data.backup.SupabaseBackupRemoteDataSource
import com.nexters.bandalart.core.data.backup.createSupabaseBackupRpcClient
import com.nexters.bandalart.core.data.repository.DefaultBandalartRepository
import com.nexters.bandalart.core.data.repository.DefaultBandalartSlotRepository
import com.nexters.bandalart.core.data.repository.DefaultBandalartWidgetRepository
import com.nexters.bandalart.core.data.notification.DefaultDeadlineReminderReconciler
import com.nexters.bandalart.core.data.notification.DefaultWeeklyReviewReminderReconciler
import com.nexters.bandalart.core.data.repository.DefaultDeadlineReminderProjectionRepository
import com.nexters.bandalart.core.data.repository.DefaultInAppReviewRepository
import com.nexters.bandalart.core.data.repository.DefaultInAppUpdateRepository
import com.nexters.bandalart.core.data.repository.DefaultOnboardingRepository
import com.nexters.bandalart.core.data.repository.DefaultPremiumRepository
import com.nexters.bandalart.core.data.repository.DefaultSettingsRepository
import com.nexters.bandalart.core.database.BandalartDao
import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.datastore.InAppUpdateDataStore
import com.nexters.bandalart.core.domain.analytics.UserActionTracker
import com.nexters.bandalart.core.domain.repository.BandalartRepository
import com.nexters.bandalart.core.domain.repository.BandalartSlotRepository
import com.nexters.bandalart.core.domain.repository.BandalartWidgetRepository
import com.nexters.bandalart.core.domain.widget.BandalartWidgetLaunchTarget
import com.nexters.bandalart.core.domain.widget.BufferedBandalartWidgetLaunchTarget
import com.nexters.bandalart.core.domain.repository.InAppReviewRepository
import com.nexters.bandalart.core.domain.repository.InAppUpdateRepository
import com.nexters.bandalart.core.domain.repository.OnboardingRepository
import com.nexters.bandalart.core.domain.premium.PremiumPurchaseGateway
import com.nexters.bandalart.core.domain.repository.PremiumRepository
import com.nexters.bandalart.core.domain.repository.SettingsRepository
import com.nexters.bandalart.core.domain.backup.CloudBackupRepository
import com.nexters.bandalart.core.domain.backup.DeviceBackupKeyProvider
import com.nexters.bandalart.core.domain.backup.StartupBackupPolicy
import com.nexters.bandalart.core.domain.notification.BufferedDeadlineNotificationLaunchTarget
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationLaunchTarget
import com.nexters.bandalart.core.domain.notification.DeadlineReminderPlanner
import com.nexters.bandalart.core.domain.notification.DeadlineReminderReconciler
import com.nexters.bandalart.core.domain.notification.DeadlineReminderScheduler
import com.nexters.bandalart.core.domain.notification.DeadlineReminderTimeZoneProvider
import com.nexters.bandalart.core.domain.notification.BufferedWeeklyReviewLaunchTarget
import com.nexters.bandalart.core.domain.notification.WeeklyReviewLaunchTarget
import com.nexters.bandalart.core.domain.notification.WeeklyReviewNotificationAuthorization
import com.nexters.bandalart.core.domain.notification.WeeklyReviewReminderReconciler
import com.nexters.bandalart.core.domain.notification.WeeklyReviewReminderScheduler
import com.nexters.bandalart.core.domain.repository.DeadlineReminderProjectionRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonObject
import kotlin.time.Clock
import kotlin.time.Instant

@BindingContainer
object RepositoryBindings {
    @Provides
    fun provideUserActionTracker(): UserActionTracker = createPlatformUserActionTracker()

    @Provides
    @SingleIn(AppScope::class)
    fun provideBandalartWidgetLaunchTarget(): BandalartWidgetLaunchTarget = BufferedBandalartWidgetLaunchTarget()

    @Provides
    @SingleIn(AppScope::class)
    fun provideBandalartRepository(
        bandalartDataStore: BandalartDataStore,
        bandalartDao: BandalartDao,
        deadlineReminderReconciler: DeadlineReminderReconciler,
    ): BandalartRepository = DefaultBandalartRepository(bandalartDataStore, bandalartDao, deadlineReminderReconciler)

    @Provides
    @SingleIn(AppScope::class)
    fun provideBandalartWidgetRepository(
        bandalartRepository: BandalartRepository,
        bandalartDao: BandalartDao,
    ): BandalartWidgetRepository = DefaultBandalartWidgetRepository(bandalartRepository, bandalartDao)

    @Provides
    @SingleIn(AppScope::class)
    fun provideBandalartSlotRepository(bandalartDataStore: BandalartDataStore): BandalartSlotRepository =
        DefaultBandalartSlotRepository(bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun providePremiumRepository(
        premiumPurchaseGateway: PremiumPurchaseGateway,
        bandalartDataStore: BandalartDataStore,
    ): PremiumRepository = DefaultPremiumRepository(premiumPurchaseGateway, bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideInAppReviewRepository(bandalartDataStore: BandalartDataStore): InAppReviewRepository = DefaultInAppReviewRepository(bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideInAppUpdateRepository(inAppUpdateDataStore: InAppUpdateDataStore): InAppUpdateRepository =
        DefaultInAppUpdateRepository(inAppUpdateDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideOnboardingRepository(bandalartDataStore: BandalartDataStore): OnboardingRepository = DefaultOnboardingRepository(bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideSettingsRepository(bandalartDataStore: BandalartDataStore): SettingsRepository = DefaultSettingsRepository(bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideBackupLocalDataSource(
        bandalartDao: BandalartDao,
        bandalartDataStore: BandalartDataStore,
    ): BackupLocalDataSource = RoomBackupLocalDataSource(bandalartDao, bandalartDataStore)

    @Provides
    @SingleIn(AppScope::class)
    fun provideBackupRpcClient(config: BackupApiConfig): BackupRpcClient =
        if (config.isConfigured) createSupabaseBackupRpcClient(config) else UnavailableBackupRpcClient

    @Provides
    @SingleIn(AppScope::class)
    fun provideBackupRemoteDataSource(rpcClient: BackupRpcClient): BackupRemoteDataSource = SupabaseBackupRemoteDataSource(rpcClient)

    @Provides
    @SingleIn(AppScope::class)
    fun provideCloudBackupRepository(
        deviceKeyProvider: DeviceBackupKeyProvider,
        localDataSource: BackupLocalDataSource,
        remoteDataSource: BackupRemoteDataSource,
    ): CloudBackupRepository = DefaultCloudBackupRepository(deviceKeyProvider, localDataSource, remoteDataSource)

    @Provides
    @SingleIn(AppScope::class)
    fun provideStartupBackupPolicy(repository: CloudBackupRepository): StartupBackupPolicy = DefaultStartupBackupPolicy(repository)

    @Provides
    @SingleIn(AppScope::class)
    fun provideDeadlineReminderProjectionRepository(bandalartDao: BandalartDao): DeadlineReminderProjectionRepository =
        DefaultDeadlineReminderProjectionRepository(bandalartDao)

    @Provides
    @SingleIn(AppScope::class)
    fun provideDeadlineReminderReconciler(
        settingsRepository: SettingsRepository,
        projectionRepository: DeadlineReminderProjectionRepository,
        scheduler: DeadlineReminderScheduler,
        authorization: DeadlineNotificationAuthorization,
    ): DeadlineReminderReconciler =
        DefaultDeadlineReminderReconciler(
            settingsRepository = settingsRepository,
            projectionRepository = projectionRepository,
            planner =
                DeadlineReminderPlanner(
                    clock = SystemDeadlineReminderClock,
                    timeZoneProvider = DeadlineReminderTimeZoneProvider(TimeZone::currentSystemDefault),
                ),
            scheduler = scheduler,
            authorization = authorization,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun provideDeadlineNotificationLaunchTarget(): DeadlineNotificationLaunchTarget = BufferedDeadlineNotificationLaunchTarget()

    @Provides
    @SingleIn(AppScope::class)
    fun provideWeeklyReviewReminderReconciler(
        settingsRepository: SettingsRepository,
        scheduler: WeeklyReviewReminderScheduler,
        authorization: WeeklyReviewNotificationAuthorization,
    ): WeeklyReviewReminderReconciler = DefaultWeeklyReviewReminderReconciler(settingsRepository, scheduler, authorization)

    @Provides
    @SingleIn(AppScope::class)
    fun provideWeeklyReviewLaunchTarget(): WeeklyReviewLaunchTarget = BufferedWeeklyReviewLaunchTarget()
}

private object UnavailableBackupRpcClient : BackupRpcClient {
    override suspend fun getBackup(deviceKey: String): BackupRpcRow? = error("Supabase backup API is not configured")

    override suspend fun putBackup(
        deviceKey: String,
        schemaVersion: Int,
        payload: JsonObject,
        bandalartCount: Int,
    ): BackupRpcMetadataRow = error("Supabase backup API is not configured")
}

private object SystemDeadlineReminderClock : Clock {
    override fun now(): Instant =
        Instant.fromEpochMilliseconds(
            kotlin.time.Clock.System
                .now()
                .toEpochMilliseconds(),
        )
}
