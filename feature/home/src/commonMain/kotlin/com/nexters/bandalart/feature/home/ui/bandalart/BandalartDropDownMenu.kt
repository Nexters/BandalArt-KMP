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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_delete
import bandalart.core.designsystem.generated.resources.action_save
import bandalart.core.designsystem.generated.resources.delete_description
import bandalart.core.designsystem.generated.resources.ic_gallery
import bandalart.core.designsystem.generated.resources.ic_trash
import bandalart.core.designsystem.generated.resources.routine_settings_title
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.designsystem.theme.Error
import com.nexters.bandalart.core.ui.component.LocalHomeHazeState
import com.nexters.bandalart.core.ui.component.bandalartFullHeightSheetColor
import com.nexters.bandalart.core.ui.component.bandalartHazeGlassSurface
import com.nexters.bandalart.core.ui.component.isBandalartGlassEnabled
import com.nexters.bandalart.feature.home.HomeScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi

private val MenuGlassShape = ContinuousRoundedCornerShape(22.dp)

/**
 * iOS(Cupertino)는 Haze 2 Liquid Glass 메뉴, 그 외는 기존 Material 드롭다운으로 그린다.
 * [hazeState]가 있으면 iOS 메뉴 면에 그 화면 기록이 비친다.
 */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun BandalartDropDownMenu(
    isDropDownMenuOpened: Boolean,
    onAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHomeHazeState.current,
) {
    val onDismissRequest = { onAction(HomeScreen.Event.DismissDropDownMenu) }
    AdaptiveWidget(
        material = {
            DropdownMenu(
                modifier =
                    modifier
                        .wrapContentSize()
                        .background(MaterialTheme.colorScheme.surface),
                expanded = isDropDownMenuOpened,
                onDismissRequest = onDismissRequest,
                offset =
                    DpOffset(
                        x = (-18).dp,
                        y = 0.dp,
                    ),
                shape = RoundedCornerShape(12.dp),
            ) {
                DropdownMenuItem(
                    modifier =
                        Modifier
                            .wrapContentSize()
                            .padding(horizontal = 7.dp),
                    text = {
                        Row {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_gallery),
                                contentDescription = "Gallery Icon",
                                modifier =
                                    Modifier
                                        .size(24.dp)
                                        .align(CenterVertically),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.action_save),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .padding(start = 13.dp)
                                        .align(CenterVertically),
                            )
                        }
                    },
                    onClick = {
                        onAction(HomeScreen.Event.RequestSave)
                    },
                )
                Spacer(modifier = Modifier.height(2.dp))
                DropdownMenuItem(
                    modifier =
                        Modifier
                            .wrapContentSize()
                            .padding(horizontal = 7.dp),
                    text = {
                        Row {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .size(24.dp)
                                        .align(CenterVertically),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.routine_settings_title),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .padding(start = 13.dp)
                                        .align(CenterVertically),
                            )
                        }
                    },
                    onClick = {
                        onAction(HomeScreen.Event.OpenRoutineSettings)
                    },
                )
                Spacer(modifier = Modifier.height(2.dp))
                DropdownMenuItem(
                    modifier =
                        Modifier
                            .wrapContentSize()
                            .padding(horizontal = 7.dp),
                    text = {
                        Row {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_trash),
                                contentDescription = stringResource(Res.string.delete_description),
                                modifier =
                                    Modifier
                                        .size(24.dp)
                                        .align(CenterVertically),
                                tint = Color.Unspecified,
                            )
                            Text(
                                text = stringResource(Res.string.action_delete),
                                color = Error,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .padding(start = 13.dp)
                                        .align(CenterVertically),
                            )
                        }
                    },
                    onClick = {
                        onAction(HomeScreen.Event.OpenBandalartDeleteDialog)
                    },
                )
            }
        },
        cupertino = {
            if (isDropDownMenuOpened) {
                val density = LocalDensity.current
                val offset = with(density) { IntOffset(x = 0, y = 32.dp.roundToPx()) }
                val glassEnabled = isBandalartGlassEnabled()
                val surfaceModifier =
                    if (glassEnabled && hazeState != null) {
                        Modifier.bandalartHazeGlassSurface(hazeState = hazeState, shape = MenuGlassShape)
                    } else {
                        Modifier
                            .shadow(elevation = 8.dp, shape = MenuGlassShape)
                            .background(bandalartFullHeightSheetColor(), MenuGlassShape)
                    }

                Popup(
                    alignment = Alignment.TopEnd,
                    offset = offset,
                    onDismissRequest = onDismissRequest,
                    properties = PopupProperties(focusable = true),
                ) {
                    // iOS 메뉴 관례대로 아이콘은 제목 오른쪽에 둔다.
                    Column(
                        modifier =
                            modifier
                                .width(IntrinsicSize.Max)
                                .widthIn(min = 200.dp)
                                .then(surfaceModifier)
                                .clip(MenuGlassShape)
                                .padding(vertical = 4.dp),
                    ) {
                        GlassMenuActionRow(
                            title = stringResource(Res.string.action_save),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onClick = { onAction(HomeScreen.Event.RequestSave) },
                            trailingIcon = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.ic_gallery),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        )
                        GlassMenuActionRow(
                            title = stringResource(Res.string.routine_settings_title),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onClick = { onAction(HomeScreen.Event.OpenRoutineSettings) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                        )
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        )
                        GlassMenuActionRow(
                            title = stringResource(Res.string.action_delete),
                            contentColor = Error,
                            onClick = { onAction(HomeScreen.Event.OpenBandalartDeleteDialog) },
                            trailingIcon = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.ic_trash),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun GlassMenuActionRow(
    title: String,
    contentColor: Color,
    onClick: () -> Unit,
    trailingIcon: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = CenterVertically,
    ) {
        Text(
            text = title,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.W500),
            modifier = Modifier.weight(1f),
        )
        trailingIcon()
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartDropDownMenuPreview() {
    BandalartTheme {
        BandalartDropDownMenu(
            isDropDownMenuOpened = true,
            onAction = {},
        )
    }
}
