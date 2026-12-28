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

package com.nexters.bandalart.feature.home.ui.bandalart

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.arrow_forward_description
import bandalart.core.designsystem.generated.resources.bottomsheet_color
import bandalart.core.designsystem.generated.resources.bottomsheet_completed
import bandalart.core.designsystem.generated.resources.bottomsheet_description
import bandalart.core.designsystem.generated.resources.bottomsheet_description_placeholder
import bandalart.core.designsystem.generated.resources.bottomsheet_duedate
import bandalart.core.designsystem.generated.resources.bottomsheet_duedate_placeholder
import bandalart.core.designsystem.generated.resources.bottomsheet_in_completed
import bandalart.core.designsystem.generated.resources.bottomsheet_is_completed
import bandalart.core.designsystem.generated.resources.bottomsheet_title
import bandalart.core.designsystem.generated.resources.bottomsheet_title_placeholder
import bandalart.core.designsystem.generated.resources.edit_description
import bandalart.core.designsystem.generated.resources.empty_emoji_description
import bandalart.core.designsystem.generated.resources.ic_edit
import bandalart.core.designsystem.generated.resources.ic_empty_emoji
import bandalart.core.designsystem.generated.resources.routine_settings_daily_reset_description
import bandalart.core.designsystem.generated.resources.routine_settings_daily_reset_title
import bandalart.core.designsystem.generated.resources.routine_settings_title
import com.nexters.bandalart.core.ui.component.BandalartSheetContent
import com.nexters.bandalart.core.ui.component.bandalartSheetContainerColor
import com.nexters.bandalart.core.ui.component.bandalartSheetBackgroundColor
import com.nexters.bandalart.core.ui.component.bandalartSheetWindowInsets
import com.nexters.bandalart.core.common.extension.LocalDateTime
import com.nexters.bandalart.core.common.extension.noRippleClickable
import com.nexters.bandalart.core.common.extension.toLocalDateTime
import com.nexters.bandalart.core.common.extension.toStringLocalDateTime
import com.nexters.bandalart.core.common.getLocale
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.ui.ThemeColor
import com.nexters.bandalart.core.ui.component.emoji.BandalartEmoji
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartCellData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.ui.bottomSheetContentWindowInsets
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import zone.ien.hig.CupertinoSwitch
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAdaptiveApi::class)
@Composable
fun BandalartBottomSheet(
    cellType: CellType,
    isBlankCell: Boolean,
    bottomSheetData: HomeScreen.BottomSheetState.Cell,
    recentEmojis: List<String>,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val isCompleteButtonEnabled by remember(
        bottomSheetData.cellData.title,
        bottomSheetData.initialCellData,
        bottomSheetData.cellData,
        bottomSheetData.initialBandalartData,
        bottomSheetData.bandalartData,
    ) {
        derivedStateOf {
            val isTitleNotEmpty =
                bottomSheetData.cellData.title
                    ?.trim()
                    ?.isNotEmpty() == true
            val isCellDataChanged = bottomSheetData.initialCellData != bottomSheetData.cellData
            val isBandalartDataChanged = bottomSheetData.initialBandalartData != bottomSheetData.bandalartData

            isTitleNotEmpty && (isCellDataChanged || isBandalartDataChanged)
        }
    }

    val showTopGradient by remember(scrollState.value) {
        derivedStateOf { scrollState.value > 0 }
    }
    val showBottomGradient by remember(scrollState.value) {
        derivedStateOf { scrollState.value < scrollState.maxValue }
    }

    val titleTextFieldValue =
        remember {
            mutableStateOf(TextFieldValue(bottomSheetData.cellData.title ?: ""))
        }

    val descriptionTextFieldValue =
        remember {
            mutableStateOf(TextFieldValue(bottomSheetData.cellData.description ?: ""))
        }

    ModalBottomSheet(
        contentWindowInsets = { bandalartSheetWindowInsets(bottomSheetContentWindowInsets()) },
        onDismissRequest = {
            onHomeUiAction(HomeScreen.Event.DismissBottomSheet)
        },
        modifier =
            Modifier
                .wrapContentSize()
                .statusBarsPadding(),
        sheetState = bottomSheetState,
        containerColor = bandalartSheetContainerColor(),
        dragHandle = null,
    ) {
        BandalartSheetContent(insets = bottomSheetContentWindowInsets()) {
            Column(
                modifier =
                    Modifier
                        .background(bandalartSheetBackgroundColor())
                        .noRippleClickable { focusManager.clearFocus() },
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                BottomSheetTopBar(
                    cellType = cellType,
                    isBlankCell = isBlankCell,
                    onCloseClick = {
                        onHomeUiAction(HomeScreen.Event.DismissBottomSheet)
                    },
                )
                Box {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .verticalScroll(scrollState)
                                .padding(start = 20.dp, top = 40.dp, end = 20.dp),
                    ) {
                        BottomSheetSubTitleText(text = stringResource(Res.string.bottomsheet_title))
                        Spacer(modifier = Modifier.height(11.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            if (cellType == CellType.MAIN) {
                                Box(
                                    modifier =
                                        Modifier
                                            .align(Alignment.CenterVertically)
                                            .padding(end = 16.dp),
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .width(52.dp)
                                                    .aspectRatio(1f)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    .clickable {
                                                        onHomeUiAction(HomeScreen.Event.OpenEmojiPicker)
                                                    },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (bottomSheetData.bandalartData.profileEmoji.isNullOrEmpty()) {
                                                Icon(
                                                    imageVector = vectorResource(Res.drawable.ic_empty_emoji),
                                                    contentDescription = stringResource(Res.string.empty_emoji_description),
                                                    tint = Color.Unspecified,
                                                )
                                            } else {
                                                BandalartEmoji(
                                                    unicode = bottomSheetData.bandalartData.profileEmoji.orEmpty(),
                                                    contentDescription = stringResource(Res.string.edit_description),
                                                )
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = vectorResource(Res.drawable.ic_edit),
                                        contentDescription = stringResource(Res.string.edit_description),
                                        tint = Color.Unspecified,
                                        modifier =
                                            Modifier
                                                .align(Alignment.BottomEnd)
                                                .offset(x = 4.dp, y = 4.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                BandalartTextField(
                                    value = titleTextFieldValue.value,
                                    onValueChange = { title ->
                                        titleTextFieldValue.value = title
                                        onHomeUiAction(
                                            HomeScreen.Event.UpdateCellTitle(
                                                title = title.text,
                                                language = getLocale().language,
                                            ),
                                        )
                                    },
                                    placeholder = stringResource(Res.string.bottomsheet_title_placeholder),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(
                                    modifier = Modifier.fillMaxWidth(),
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                        }
                        AnimatedVisibility(visible = bottomSheetData.isEmojiPickerOpened) {
                            Column {
                                BandalartEmojiPicker(
                                    modifier =
                                        Modifier
                                            .padding(top = 4.dp)
                                            .animateContentSize(
                                                animationSpec =
                                                    tween(
                                                        durationMillis = 300,
                                                        easing = LinearOutSlowInEasing,
                                                    ),
                                            ),
                                    currentEmoji = bottomSheetData.bandalartData.profileEmoji,
                                    recentEmojis = recentEmojis,
                                    isBottomSheet = false,
                                    onEmojiSelect = { selectedEmoji ->
                                        onHomeUiAction(HomeScreen.Event.UpdateEmojiDraft(selectedEmoji))
                                    },
                                )
                            }
                        }
                        if (cellType == CellType.MAIN) {
                            Spacer(modifier = Modifier.height(22.dp))
                            BottomSheetSubTitleText(text = stringResource(Res.string.bottomsheet_color))
                            BandalartColorPicker(
                                initColor =
                                    ThemeColor(
                                        mainColor = bottomSheetData.bandalartData.mainColor,
                                        subColor = bottomSheetData.bandalartData.subColor,
                                    ),
                                onColorSelect = { themeColor ->
                                    onHomeUiAction(
                                        HomeScreen.Event.UpdateThemeColor(
                                            themeColor.mainColor,
                                            themeColor.subColor,
                                        ),
                                    )
                                },
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }
                        Spacer(modifier = Modifier.height(25.dp))
                        BottomSheetSubTitleText(text = stringResource(Res.string.bottomsheet_duedate))
                        Spacer(modifier = Modifier.height(12.dp))
                        Column {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(24.dp)
                                        .clickable {
                                            onHomeUiAction(HomeScreen.Event.OpenDatePicker)
                                        },
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (bottomSheetData.cellData.dueDate.isNullOrEmpty()) {
                                    BottomSheetContentPlaceholder(text = stringResource(Res.string.bottomsheet_duedate_placeholder))
                                } else {
                                    BottomSheetContentText(text = bottomSheetData.cellData.dueDate!!.toStringLocalDateTime(getLocale()))
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(Res.string.arrow_forward_description),
                                    modifier =
                                        Modifier
                                            .align(Alignment.CenterEnd)
                                            .size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        AnimatedVisibility(visible = bottomSheetData.isDatePickerOpened) {
                            BandalartDatePicker(
                                onDueDateSelect = { dueDateResult ->
                                    onHomeUiAction(HomeScreen.Event.UpdateDueDate(dueDateResult.toString()))
                                },
                                currentDueDate = bottomSheetData.cellData.dueDate?.toLocalDateTime() ?: LocalDateTime.now(),
                                draftKey = "${bottomSheetData.cellData.id}:${bottomSheetData.cellData.dueDate.orEmpty()}",
                            )
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                        BottomSheetSubTitleText(text = stringResource(Res.string.bottomsheet_description))
                        Spacer(modifier = Modifier.height(12.dp))
                        Column {
                            BandalartTextField(
                                value = descriptionTextFieldValue.value,
                                onValueChange = { description ->
                                    descriptionTextFieldValue.value = description
                                    onHomeUiAction(HomeScreen.Event.UpdateDescription(description.text))
                                },
                                placeholder = stringResource(Res.string.bottomsheet_description_placeholder),
                                maxLines = Int.MAX_VALUE,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        if (cellType == CellType.MAIN) {
                            Spacer(modifier = Modifier.height(28.dp))
                            BottomSheetSubTitleText(text = stringResource(Res.string.routine_settings_title))
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                BottomSheetContentText(
                                    modifier =
                                        Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(end = 68.dp),
                                    text = stringResource(Res.string.routine_settings_daily_reset_title),
                                )
                                AdaptiveWidget(
                                    material = {
                                        Switch(
                                            checked = bottomSheetData.bandalartData.dailyResetEnabled,
                                            onCheckedChange = { enabled ->
                                                onHomeUiAction(HomeScreen.Event.UpdateDailyResetDraft(enabled))
                                            },
                                            colors =
                                                SwitchDefaults.colors(
                                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                                                ),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .width(52.dp)
                                                    .height(28.dp),
                                        )
                                    },
                                    cupertino = {
                                        CupertinoSwitch(
                                            checked = bottomSheetData.bandalartData.dailyResetEnabled,
                                            onCheckedChange = { enabled ->
                                                onHomeUiAction(HomeScreen.Event.UpdateDailyResetDraft(enabled))
                                            },
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                        )
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(Res.string.routine_settings_daily_reset_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (cellType == CellType.TASK) {
                            Spacer(modifier = Modifier.height(28.dp))
                            BottomSheetSubTitleText(text = stringResource(Res.string.bottomsheet_is_completed))
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                BottomSheetContentText(
                                    modifier = Modifier.align(Alignment.CenterStart),
                                    text =
                                        if (bottomSheetData.cellData.isCompleted)
                                            stringResource(Res.string.bottomsheet_completed)
                                        else
                                            stringResource(Res.string.bottomsheet_in_completed),
                                )
                                AdaptiveWidget(
                                    material = {
                                        Switch(
                                            checked = bottomSheetData.cellData.isCompleted,
                                            onCheckedChange = { isCompleted ->
                                                onHomeUiAction(HomeScreen.Event.UpdateCompletion(isCompleted))
                                            },
                                            colors =
                                                SwitchDefaults.colors(
                                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                                    checkedBorderColor = MaterialTheme.colorScheme.primary,
                                                ),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .width(52.dp)
                                                    .height(28.dp),
                                        )
                                    },
                                    cupertino = {
                                        CupertinoSwitch(
                                            checked = bottomSheetData.cellData.isCompleted,
                                            onCheckedChange = { isCompleted ->
                                                onHomeUiAction(HomeScreen.Event.UpdateCompletion(isCompleted))
                                            },
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                        )
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                                    .padding(horizontal = 8.dp)
                                    .imePadding(),
                        ) {
                            if (!isBlankCell) {
                                BottomSheetDeleteButton(
                                    onClick = {
                                        onHomeUiAction(HomeScreen.Event.OpenCellDeleteDialog)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(9.dp))
                            }
                            BottomSheetCompleteButton(
                                isEnabled = isCompleteButtonEnabled,
                                onClick = {
                                    onHomeUiAction(HomeScreen.Event.SaveCell)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    if (showTopGradient) {
                        ScrollGradientOverlay(isTop = true)
                    }

                    if (showBottomGradient) {
                        ScrollGradientOverlay(
                            isTop = false,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartMainCellBottomSheetPreview() {
    BandalartTheme {
        BandalartBottomSheet(
            cellType = CellType.MAIN,
            isBlankCell = false,
            bottomSheetData =
                HomeScreen.BottomSheetState.Cell(
                    cellType = CellType.MAIN,
                    initialCellData = dummyBandalartCellData,
                    cellData = dummyBandalartCellData,
                    initialBandalartData = dummyBandalartData,
                    bandalartData = dummyBandalartData,
                ),
            recentEmojis = listOf("🎯", "🚀"),
            onHomeUiAction = {},
        )
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartSubCellBottomSheetPreview() {
    BandalartTheme {
        BandalartBottomSheet(
            cellType = CellType.SUB,
            isBlankCell = false,
            bottomSheetData =
                HomeScreen.BottomSheetState.Cell(
                    cellType = CellType.SUB,
                    initialCellData = dummyBandalartCellData,
                    cellData = dummyBandalartCellData,
                    initialBandalartData = dummyBandalartData,
                    bandalartData = dummyBandalartData,
                ),
            recentEmojis = listOf("🎯", "🚀"),
            onHomeUiAction = {},
        )
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartTaskCellBottomSheetPreview() {
    BandalartTheme {
        BandalartBottomSheet(
            cellType = CellType.TASK,
            isBlankCell = true,
            bottomSheetData =
                HomeScreen.BottomSheetState.Cell(
                    cellType = CellType.TASK,
                    initialCellData = dummyBandalartCellData,
                    cellData = dummyBandalartCellData,
                    initialBandalartData = dummyBandalartData,
                    bandalartData = dummyBandalartData,
                ),
            recentEmojis = listOf("🎯", "🚀"),
            onHomeUiAction = {},
        )
    }
}
