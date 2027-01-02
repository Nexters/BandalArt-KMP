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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.add_description
import bandalart.core.designsystem.generated.resources.back_description
import bandalart.core.designsystem.generated.resources.bandalart_create_direct_summary
import bandalart.core.designsystem.generated.resources.bandalart_create_direct_title
import bandalart.core.designsystem.generated.resources.bandalart_create_template_request
import bandalart.core.designsystem.generated.resources.bandalart_create_template_section
import bandalart.core.designsystem.generated.resources.bandalart_create_title
import bandalart.core.designsystem.generated.resources.bandalart_list_add
import bandalart.core.designsystem.generated.resources.bandalart_list_title
import bandalart.core.designsystem.generated.resources.clear_description
import bandalart.core.designsystem.generated.resources.home_daily_reset_badge
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.BandalartGlassIconButton
import com.nexters.bandalart.core.ui.component.BandalartSheetContent
import com.nexters.bandalart.core.ui.component.bandalartSheetContainerColor
import com.nexters.bandalart.core.ui.component.bandalartSheetBackgroundColor
import com.nexters.bandalart.core.ui.component.bandalartSheetTintColor
import com.nexters.bandalart.core.ui.component.bandalartSheetWindowInsets
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.common.getLocale
import com.nexters.bandalart.core.common.extension.toColor
import com.nexters.bandalart.core.domain.template.BandalartTemplate
import com.nexters.bandalart.core.domain.template.BandalartTemplateCatalog
import com.nexters.bandalart.core.domain.template.BandalartTemplateLanguage
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartList
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.ui.bottomSheetContentWindowInsets
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import zone.ien.hig.adaptive.AdaptiveTextButton
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import androidx.compose.ui.tooling.preview.Preview
import com.nexters.bandalart.core.ui.LocalPlatformFeatures

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAdaptiveApi::class)
@Composable
fun BandalartListBottomSheet(
    bandalartList: ImmutableList<BandalartUiModel>,
    currentBandalartId: Long,
    isCreationOptionsVisible: Boolean,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    isBackButtonVisible: Boolean = isCreationOptionsVisible,
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                        .background(bandalartSheetBackgroundColor()),
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                ) {
                    if (isBackButtonVisible) {
                        val backIcon: @Composable () -> Unit = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back_description),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        AdaptiveWidget(
                            material = {
                                IconButton(
                                    modifier =
                                        Modifier
                                            .align(Alignment.CenterStart)
                                            .size(48.dp),
                                    onClick = {
                                        onHomeUiAction(HomeScreen.Event.CloseBandalartCreationOptions)
                                    },
                                    content = backIcon,
                                )
                            },
                            cupertino = {
                                BandalartGlassIconButton(
                                    onClick = {
                                        onHomeUiAction(HomeScreen.Event.CloseBandalartCreationOptions)
                                    },
                                    modifier = Modifier.align(Alignment.CenterStart),
                                    size = 48.dp,
                                    hazeState = null,
                                    content = backIcon,
                                )
                            },
                        )
                    }
                    Text(
                        text =
                            stringResource(
                                if (isCreationOptionsVisible) {
                                    Res.string.bandalart_create_title
                                } else {
                                    Res.string.bandalart_list_title
                                },
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W700,
                        modifier =
                            modifier
                                .align(Alignment.Center)
                                .fillMaxWidth()
                                .padding(horizontal = 48.dp),
                        textAlign = TextAlign.Center,
                    )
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
                                modifier =
                                    Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(48.dp),
                                onClick = {
                                    onHomeUiAction(HomeScreen.Event.DismissBottomSheet)
                                },
                                content = closeIcon,
                            )
                        },
                        cupertino = {
                            BandalartGlassIconButton(
                                onClick = {
                                    onHomeUiAction(HomeScreen.Event.DismissBottomSheet)
                                },
                                modifier = Modifier.align(Alignment.CenterEnd),
                                size = 48.dp,
                                hazeState = null,
                                content = closeIcon,
                            )
                        },
                    )
                }
                Spacer(modifier = Modifier.height(if (isCreationOptionsVisible) 24.dp else 40.dp))
                if (isCreationOptionsVisible) {
                    BandalartCreationOptions(
                        onHomeUiAction = onHomeUiAction,
                    )
                } else {
                    BandalartList(
                        bandalartList = bandalartList,
                        currentBandalartId = currentBandalartId,
                        onHomeUiAction = onHomeUiAction,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun BandalartList(
    bandalartList: ImmutableList<BandalartUiModel>,
    currentBandalartId: Long,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        items(
            count = bandalartList.size,
            key = { index -> bandalartList[index].id },
        ) { index ->
            val bandalartItem = bandalartList[index]
            BandalartListItem(
                bandalartItem = bandalartItem,
                currentBandalartId = currentBandalartId,
                onClick = { key ->
                    onHomeUiAction(HomeScreen.Event.SelectBandalart(key))
                },
            )
        }
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row {
                val addButtonContent: @Composable (Color) -> Unit = { labelColor ->
                    Row {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(Res.string.add_description),
                            tint = labelColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.padding(start = 4.dp))
                        Text(
                            text = stringResource(Res.string.bandalart_list_add),
                            color = labelColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.W600,
                        )
                    }
                }
                AdaptiveWidget(
                    material = {
                        Button(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .padding(horizontal = 24.dp),
                            onClick = {
                                onHomeUiAction(HomeScreen.Event.OpenBandalartCreationOptions)
                            },
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                        ) {
                            addButtonContent(MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    cupertino = {
                        BandalartGlassButton(
                            onClick = {
                                onHomeUiAction(HomeScreen.Event.OpenBandalartCreationOptions)
                            },
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .padding(horizontal = 24.dp),
                            hazeState = null,
                        ) {
                            addButtonContent(LocalContentColor.current)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun BandalartCreationOptions(onHomeUiAction: (HomeScreen.Event) -> Unit) {
    val isContactVisible = LocalPlatformFeatures.current.isContactVisible
    LazyColumn(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            CreationOptionRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                title = stringResource(Res.string.bandalart_create_direct_title),
                summary = stringResource(Res.string.bandalart_create_direct_summary),
                onClick = { onHomeUiAction(HomeScreen.Event.AddBandalart) },
            )
        }
        item {
            Text(
                text = stringResource(Res.string.bandalart_create_template_section),
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.W700,
            )
        }
        items(
            items =
                BandalartTemplateCatalog.templates(
                    BandalartTemplateLanguage.fromLanguageTag(getLocale().language.languageTag),
                ),
            key = { template -> template.id.storedValue },
        ) { template ->
            TemplateOptionRow(
                template = template,
                onClick = {
                    onHomeUiAction(HomeScreen.Event.CreateBandalartFromTemplate(template.id))
                },
            )
        }
        if (isContactVisible) {
            item {
                AdaptiveTextButton(
                    onClick = { onHomeUiAction(HomeScreen.Event.ContactSupport) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    adaptation = {
                        // AdaptiveTextButton의 Material 기본값은 Button 기준이라 TextButton 기본값으로 되돌린다.
                        material {
                            elevation = null
                            shape = ButtonDefaults.textShape
                            contentPadding = ButtonDefaults.TextButtonContentPadding
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = stringResource(Res.string.bandalart_create_template_request))
                }
            }
        }
    }
}

@Composable
private fun TemplateOptionRow(
    template: BandalartTemplate,
    onClick: () -> Unit,
) {
    CreationOptionRow(
        icon = {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            color = template.id.mainColor.toColor(),
                            shape = RoundedCornerShape(12.dp),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = template.profileEmoji,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                )
            }
        },
        title = template.title,
        summary = template.summary,
        badgeText = if (template.dailyResetEnabled) stringResource(Res.string.home_daily_reset_badge) else null,
        onClick = onClick,
    )
}

@Composable
private fun CreationOptionRow(
    icon: @Composable () -> Unit,
    title: String,
    summary: String,
    onClick: () -> Unit,
    badgeText: String? = null,
) {
    Surface(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { role = Role.Button },
        shape = MaterialTheme.shapes.large,
        color = bandalartSheetTintColor(MaterialTheme.colorScheme.surfaceVariant),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Spacer(modifier = Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.W700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (badgeText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.W600,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartListBottomSheetPreview() {
    BandalartTheme {
        BandalartListBottomSheet(
            bandalartList = dummyBandalartList.toImmutableList(),
            currentBandalartId = 0L,
            isCreationOptionsVisible = false,
            onHomeUiAction = {},
        )
    }
}
