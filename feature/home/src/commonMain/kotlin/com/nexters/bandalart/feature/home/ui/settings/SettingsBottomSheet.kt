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

package com.nexters.bandalart.feature.home.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_cancel
import bandalart.core.designsystem.generated.resources.backup_title
import bandalart.core.designsystem.generated.resources.clear_description
import bandalart.core.designsystem.generated.resources.ic_cloud_download
import bandalart.core.designsystem.generated.resources.ic_notifications_outlined
import bandalart.core.designsystem.generated.resources.ic_replay
import bandalart.core.designsystem.generated.resources.settings_app_info
import bandalart.core.designsystem.generated.resources.settings_appearance
import bandalart.core.designsystem.generated.resources.settings_cloud_backup_body
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_body
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_blocked
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_confirm
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_degraded
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_dialog_body
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_dialog_title
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_overflow
import bandalart.core.designsystem.generated.resources.settings_deadline_reminder_section
import bandalart.core.designsystem.generated.resources.settings_contact
import bandalart.core.designsystem.generated.resources.settings_liquid_glass
import bandalart.core.designsystem.generated.resources.settings_liquid_glass_body
import bandalart.core.designsystem.generated.resources.settings_onboarding_replay
import bandalart.core.designsystem.generated.resources.settings_premium_active
import bandalart.core.designsystem.generated.resources.settings_premium_body
import bandalart.core.designsystem.generated.resources.settings_premium_restore
import bandalart.core.designsystem.generated.resources.settings_premium_title
import bandalart.core.designsystem.generated.resources.settings_privacy_options
import bandalart.core.designsystem.generated.resources.settings_theme_dark
import bandalart.core.designsystem.generated.resources.settings_theme_light
import bandalart.core.designsystem.generated.resources.settings_theme_system
import bandalart.core.designsystem.generated.resources.settings_title
import bandalart.core.designsystem.generated.resources.settings_version
import bandalart.core.designsystem.generated.resources.settings_version_value
import bandalart.core.designsystem.generated.resources.settings_weekly_review_open
import bandalart.core.designsystem.generated.resources.settings_weekly_review_reminder
import bandalart.core.designsystem.generated.resources.settings_weekly_review_reminder_body
import bandalart.core.designsystem.generated.resources.settings_weekly_review_reminder_dialog_title
import com.nexters.bandalart.core.ui.component.BandalartGlassIconButton
import com.nexters.bandalart.core.ui.component.BandalartSheetContent
import com.nexters.bandalart.core.ui.component.bandalartSheetContainerColor
import com.nexters.bandalart.core.ui.component.bandalartSheetBackgroundColor
import com.nexters.bandalart.core.ui.component.bandalartSheetTintColor
import com.nexters.bandalart.core.ui.component.bandalartSheetWindowInsets
import com.nexters.bandalart.core.designsystem.theme.pretendardFontFamily
import com.nexters.bandalart.core.domain.entity.ThemeMode
import com.nexters.bandalart.core.domain.notification.DeadlineNotificationAuthorizationStatus
import com.nexters.bandalart.core.domain.notification.DeadlineReminderSchedulingHealth
import com.nexters.bandalart.core.domain.premium.PremiumStatus
import com.nexters.bandalart.core.ui.LocalPlatformFeatures
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.ui.bandalart.BandalartActionAlertDialog
import com.nexters.bandalart.feature.home.ui.bottomSheetContentWindowInsets
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import zone.ien.hig.adaptive.AdaptiveSwitch
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAdaptiveApi::class)
@Composable
internal fun SettingsBottomSheet(
    themeMode: ThemeMode,
    deadlineReminderEnabled: Boolean,
    deadlineReminderTime: LocalTime,
    deadlineNotificationAuthorizationStatus: DeadlineNotificationAuthorizationStatus,
    deadlineReminderSchedulingHealth: DeadlineReminderSchedulingHealth,
    weeklyReviewReminderEnabled: Boolean,
    liquidGlassEnabled: Boolean,
    weeklyReviewNotificationAuthorizationStatus: DeadlineNotificationAuthorizationStatus,
    appVersion: String,
    premiumStatus: PremiumStatus,
    premiumPrice: String?,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    isPrivacyOptionsVisible: Boolean = false,
    onOpenPrivacyOptions: () -> Unit = {},
) {
    val platformFeatures = LocalPlatformFeatures.current
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeadlineReminderConfirmation by remember { mutableStateOf(false) }
    var showDeadlineReminderTimePicker by remember { mutableStateOf(false) }
    var showWeeklyReviewReminderConfirmation by remember { mutableStateOf(false) }

    if (showDeadlineReminderTimePicker) {
        DeadlineReminderTimePickerDialog(
            initialTime = deadlineReminderTime,
            onConfirm = { time ->
                showDeadlineReminderTimePicker = false
                onHomeUiAction(HomeScreen.Event.SetDeadlineReminderTime(time))
            },
            onDismiss = { showDeadlineReminderTimePicker = false },
        )
    }

    if (showDeadlineReminderConfirmation) {
        BandalartActionAlertDialog(
            icon = Res.drawable.ic_notifications_outlined,
            iconContentDescription = stringResource(Res.string.settings_deadline_reminder),
            title = stringResource(Res.string.settings_deadline_reminder_dialog_title),
            message = stringResource(Res.string.settings_deadline_reminder_dialog_body),
            confirmLabel = stringResource(Res.string.settings_deadline_reminder_confirm),
            cancelLabel = stringResource(Res.string.action_cancel),
            onConfirmClick = {
                showDeadlineReminderConfirmation = false
                onHomeUiAction(HomeScreen.Event.ConfirmDeadlineReminderPermission)
            },
            onCancelClick = { showDeadlineReminderConfirmation = false },
        )
    }

    if (showWeeklyReviewReminderConfirmation) {
        BandalartActionAlertDialog(
            icon = Res.drawable.ic_notifications_outlined,
            iconContentDescription = stringResource(Res.string.settings_weekly_review_reminder),
            title = stringResource(Res.string.settings_weekly_review_reminder_dialog_title),
            message = stringResource(Res.string.settings_deadline_reminder_dialog_body),
            confirmLabel = stringResource(Res.string.settings_deadline_reminder_confirm),
            cancelLabel = stringResource(Res.string.action_cancel),
            onConfirmClick = {
                showWeeklyReviewReminderConfirmation = false
                onHomeUiAction(HomeScreen.Event.ConfirmWeeklyReviewReminderPermission)
            },
            onCancelClick = { showWeeklyReviewReminderConfirmation = false },
        )
    }

    ModalBottomSheet(
        contentWindowInsets = { bandalartSheetWindowInsets(bottomSheetContentWindowInsets()) },
        onDismissRequest = { onHomeUiAction(HomeScreen.Event.DismissBottomSheet) },
        modifier = modifier.statusBarsPadding(),
        sheetState = bottomSheetState,
        containerColor = bandalartSheetContainerColor(),
        dragHandle = null,
    ) {
        BandalartSheetContent(insets = bottomSheetContentWindowInsets()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
            ) {
                SettingsHeader(onCloseClick = { onHomeUiAction(HomeScreen.Event.DismissBottomSheet) })
                if (platformFeatures.isThemeSelectable) {
                    SettingsSectionTitle(text = stringResource(Res.string.settings_appearance))
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            ThemeModeRow(
                                mode = mode,
                                selected = mode == themeMode,
                                onClick = { onHomeUiAction(HomeScreen.Event.SelectThemeMode(mode)) },
                            )
                        }
                    }
                }
                // Liquid Glass는 iOS(Cupertino)에서만 그리므로 Android에는 설정을 보이지 않는다.
                if (currentTheme == Theme.Cupertino) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LiquidGlassRow(
                        enabled = liquidGlassEnabled,
                        onToggle = { enabled -> onHomeUiAction(HomeScreen.Event.SetLiquidGlassEnabled(enabled)) },
                    )
                }
                if (platformFeatures.isThemeSelectable) {
                    Spacer(modifier = Modifier.height(28.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                if (deadlineNotificationAuthorizationStatus != DeadlineNotificationAuthorizationStatus.UNSUPPORTED) {
                    // 앱 설정이 켜져 있어도 권한을 아직 묻지 않았으면(재설치·복원, 권한 회수) 예약이 모두 취소된 상태라 꺼짐으로 보여 준다.
                    // 사용자가 다시 켜면 확인 팝업과 권한 요청을 거친다.
                    val isDeadlineReminderOn =
                        deadlineReminderEnabled &&
                            deadlineNotificationAuthorizationStatus != DeadlineNotificationAuthorizationStatus.REQUESTABLE
                    SettingsSectionTitle(text = stringResource(Res.string.settings_deadline_reminder_section))
                    DeadlineReminderRow(
                        enabled = isDeadlineReminderOn,
                        authorizationStatus = deadlineNotificationAuthorizationStatus,
                        schedulingHealth = deadlineReminderSchedulingHealth,
                        onToggle = { enabled ->
                            if (!enabled) {
                                onHomeUiAction(HomeScreen.Event.SetDeadlineReminderEnabled(false))
                            } else if (
                                deadlineNotificationAuthorizationStatus ==
                                DeadlineNotificationAuthorizationStatus.BLOCKED
                            ) {
                                onHomeUiAction(HomeScreen.Event.ConfirmDeadlineReminderPermission)
                            } else {
                                showDeadlineReminderConfirmation = true
                            }
                        },
                    )
                    if (isDeadlineReminderOn) {
                        DeadlineReminderTimeRow(
                            time = deadlineReminderTime,
                            onClick = { showDeadlineReminderTimePicker = true },
                        )
                    }
                    // 주간 회고 채널이나 앱 알림이 꺼져 있으면 알림이 오지 않으므로 꺼짐으로 보여 준다.
                    WeeklyReviewReminderRow(
                        enabled =
                            weeklyReviewReminderEnabled &&
                                weeklyReviewNotificationAuthorizationStatus != DeadlineNotificationAuthorizationStatus.REQUESTABLE &&
                                weeklyReviewNotificationAuthorizationStatus != DeadlineNotificationAuthorizationStatus.BLOCKED,
                        onToggle = { enabled ->
                            if (!enabled) {
                                onHomeUiAction(HomeScreen.Event.SetWeeklyReviewReminderEnabled(false))
                            } else if (
                                weeklyReviewNotificationAuthorizationStatus ==
                                DeadlineNotificationAuthorizationStatus.BLOCKED
                            ) {
                                onHomeUiAction(HomeScreen.Event.ConfirmWeeklyReviewReminderPermission)
                            } else {
                                showWeeklyReviewReminderConfirmation = true
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                SettingsWeeklyReviewRow(
                    onClick = { onHomeUiAction(HomeScreen.Event.OpenWeeklyReview) },
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                // 스토어가 가격을 주지 않는 플랫폼에서는 이미 산 사용자에게만 행을 보인다.
                if (premiumStatus == PremiumStatus.PREMIUM || premiumPrice != null) {
                    SettingsPremiumRow(
                        isPremium = premiumStatus == PremiumStatus.PREMIUM,
                        price = premiumPrice,
                        onPurchaseClick = { onHomeUiAction(HomeScreen.Event.PurchasePremium) },
                        onRestoreClick = { onHomeUiAction(HomeScreen.Event.RestorePremium) },
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                if (platformFeatures.isCloudBackupVisible) {
                    SettingsCloudBackupRow(
                        onClick = { onHomeUiAction(HomeScreen.Event.OpenCloudBackup) },
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                SettingsSectionTitle(text = stringResource(Res.string.settings_app_info))
                SettingsOnboardingReplayRow(
                    onClick = { onHomeUiAction(HomeScreen.Event.OpenOnboardingReplay) },
                )
                if (platformFeatures.isContactVisible) {
                    SettingsContactRow(
                        onClick = { onHomeUiAction(HomeScreen.Event.ContactSupport) },
                    )
                }
                if (isPrivacyOptionsVisible) {
                    SettingsPrivacyOptionsRow(onClick = onOpenPrivacyOptions)
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.settings_version),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontFamily = pretendardFontFamily(),
                        fontWeight = FontWeight.W600,
                        letterSpacing = (-0.3).sp,
                        lineHeight = 21.sp,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(Res.string.settings_version_value, appVersion),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        fontFamily = pretendardFontFamily(),
                        letterSpacing = (-0.3).sp,
                        lineHeight = 21.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPremiumRow(
    isPremium: Boolean,
    price: String?,
    onPurchaseClick: () -> Unit,
    onRestoreClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = !isPremium, onClick = onPurchaseClick)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_premium_title),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
            Text(
                text =
                    if (isPremium) {
                        stringResource(Res.string.settings_premium_active)
                    } else {
                        stringResource(Res.string.settings_premium_body, price.orEmpty())
                    },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp, end = 12.dp),
            )
        }
        if (!isPremium) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
    if (!isPremium) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onRestoreClick)
                    .padding(start = 62.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.settings_premium_restore),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
        }
    }
}

@Composable
private fun SettingsCloudBackupRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_cloud_download),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.backup_title),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
            Text(
                text = stringResource(Res.string.settings_cloud_backup_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp, end = 12.dp),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsWeeklyReviewRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_weekly_review_open),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = FontWeight.W600,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun WeeklyReviewReminderRow(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onToggle(!enabled) }
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_weekly_review_reminder),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
            Text(
                text = stringResource(Res.string.settings_weekly_review_reminder_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp, end = 12.dp),
            )
        }
        AdaptiveSwitch(
            checked = enabled,
            onCheckedChange = onToggle,
        )
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun LiquidGlassRow(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onToggle(!enabled) }
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_liquid_glass),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
            Text(
                text = stringResource(Res.string.settings_liquid_glass_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp, end = 12.dp),
            )
        }
        AdaptiveSwitch(
            checked = enabled,
            onCheckedChange = onToggle,
        )
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun DeadlineReminderRow(
    enabled: Boolean,
    authorizationStatus: DeadlineNotificationAuthorizationStatus,
    schedulingHealth: DeadlineReminderSchedulingHealth,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onToggle(!enabled) }
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_deadline_reminder),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontFamily = pretendardFontFamily(),
                fontWeight = FontWeight.W600,
            )
            Text(
                text =
                    when {
                        authorizationStatus == DeadlineNotificationAuthorizationStatus.BLOCKED ->
                            stringResource(Res.string.settings_deadline_reminder_blocked)
                        enabled && schedulingHealth.lastErrorCategory != null ->
                            stringResource(Res.string.settings_deadline_reminder_degraded)
                        schedulingHealth.overflowCount > 0 ->
                            stringResource(
                                Res.string.settings_deadline_reminder_overflow,
                                schedulingHealth.overflowCount,
                            )
                        else -> stringResource(Res.string.settings_deadline_reminder_body)
                    },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontFamily = pretendardFontFamily(),
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp, end = 12.dp),
            )
        }
        AdaptiveSwitch(
            checked = enabled,
            onCheckedChange = onToggle,
        )
    }
}

@Composable
private fun SettingsPrivacyOptionsRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(Res.string.settings_privacy_options),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = FontWeight.W600,
            letterSpacing = (-0.3).sp,
            lineHeight = 21.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsOnboardingReplayRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_replay),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(Res.string.settings_onboarding_replay),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = FontWeight.W600,
            letterSpacing = (-0.3).sp,
            lineHeight = 21.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsContactRow(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Email,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = stringResource(Res.string.settings_contact),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = FontWeight.W600,
            letterSpacing = (-0.3).sp,
            lineHeight = 21.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun SettingsHeader(onCloseClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_title),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 20.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = FontWeight.W700,
            letterSpacing = (-0.4).sp,
            lineHeight = 28.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        val closeIcon: @Composable () -> Unit = {
            Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = stringResource(Res.string.clear_description),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        AdaptiveWidget(
            material = {
                IconButton(
                    onClick = onCloseClick,
                    content = closeIcon,
                )
            },
            cupertino = {
                BandalartGlassIconButton(
                    onClick = onCloseClick,
                    hazeState = null,
                    content = closeIcon,
                )
            },
        )
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 13.sp,
        fontFamily = pretendardFontFamily(),
        fontWeight = FontWeight.W600,
        letterSpacing = (-0.26).sp,
        lineHeight = 18.2.sp,
        modifier = Modifier.padding(start = 24.dp, top = 12.dp, bottom = 10.dp),
    )
}

@Composable
private fun ThemeModeRow(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val label =
        when (mode) {
            ThemeMode.SYSTEM -> stringResource(Res.string.settings_theme_system)
            ThemeMode.LIGHT -> stringResource(Res.string.settings_theme_light)
            ThemeMode.DARK -> stringResource(Res.string.settings_theme_dark)
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = if (selected) bandalartSheetTintColor(MaterialTheme.colorScheme.surfaceVariant) else bandalartSheetBackgroundColor(),
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onClick)
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            fontFamily = pretendardFontFamily(),
            fontWeight = if (selected) FontWeight.W600 else FontWeight.W400,
            letterSpacing = (-0.32).sp,
            lineHeight = 22.4.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors =
                RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = MaterialTheme.colorScheme.outline,
                ),
        )
    }
}
