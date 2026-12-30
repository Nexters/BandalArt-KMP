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

package com.nexters.bandalart.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_share
import bandalart.core.designsystem.generated.resources.clear_description
import bandalart.core.designsystem.generated.resources.share_preview_description
import bandalart.core.designsystem.generated.resources.share_sheet_title
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.BandalartGlassIconButton
import com.nexters.bandalart.core.ui.component.BandalartSheetContent
import com.nexters.bandalart.core.ui.component.bandalartSheetContainerColor
import com.nexters.bandalart.core.ui.component.bandalartSheetTintColor
import com.nexters.bandalart.core.ui.component.bandalartSheetWindowInsets
import com.nexters.bandalart.feature.home.HomeScreen
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.ShareRatio
import org.jetbrains.compose.resources.stringResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import kotlin.math.roundToInt

/** 공유 이미지의 비율을 미리 보며 고르는 시트. 실제 캡처는 시트를 닫은 뒤 홈에서 같은 카드로 한다. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShareBottomSheet(
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    completionStreak: Int,
    onAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRatio by rememberSaveable { mutableStateOf(ShareRatio.STORY) }

    ModalBottomSheet(
        contentWindowInsets = { bandalartSheetWindowInsets(bottomSheetContentWindowInsets()) },
        onDismissRequest = { onAction(HomeScreen.Event.DismissBottomSheet) },
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = bandalartSheetContainerColor(),
        dragHandle = null,
    ) {
        BandalartSheetContent(insets = bottomSheetContentWindowInsets()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp),
            ) {
                ShareSheetHeader(onCloseClick = { onAction(HomeScreen.Event.DismissBottomSheet) })
                ShareRatioSelector(
                    selectedRatio = selectedRatio,
                    onSelect = { selectedRatio = it },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
                // 가로 화면처럼 높이가 부족하면 공유 버튼 대신 미리보기를 줄인다.
                SharePreview(
                    ratio = selectedRatio,
                    bandalartData = bandalartData,
                    bandalartCellData = bandalartCellData,
                    completionStreak = completionStreak,
                    modifier =
                        Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 360.dp)
                            .padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
                ShareConfirmButton(
                    onClick = { onAction(HomeScreen.Event.RequestShare(selectedRatio)) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(56.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun ShareSheetHeader(onCloseClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.share_sheet_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.W700),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        val closeIcon: @Composable () -> Unit = {
            Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = stringResource(Res.string.clear_description),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        AdaptiveWidget(
            material = { IconButton(onClick = onCloseClick, content = closeIcon) },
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
private fun ShareRatioSelector(
    selectedRatio: ShareRatio,
    onSelect: (ShareRatio) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ShareRatio.entries.forEach { ratio ->
            val selected = ratio == selectedRatio
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                bandalartSheetTintColor(MaterialTheme.colorScheme.surfaceVariant)
                            },
                        ).selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(ratio) },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = ratio.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.W600),
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SharePreview(
    ratio: ShareRatio,
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    val previewDescription = stringResource(Res.string.share_preview_description)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(bandalartSheetTintColor(MaterialTheme.colorScheme.surfaceVariant))
                .padding(12.dp)
                .clearAndSetSemantics { contentDescription = "$previewDescription ${ratio.label}" },
    ) {
        ScaleToFit {
            BandalartShareCard(
                ratio = ratio,
                bandalartData = bandalartData,
                bandalartCellData = bandalartCellData,
                completionStreak = completionStreak,
            )
        }
        // 미리보기 표의 칸이 눌리지 않도록 터치를 대신 받는다.
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {},
        )
    }
}

/** [content]를 원래 크기로 측정한 뒤 비율을 유지한 채 축소해 가운데에 놓는다. */
@Composable
private fun ScaleToFit(content: @Composable () -> Unit) {
    Layout(content = content) { measurables, constraints ->
        val placeable = measurables.single().measure(Constraints())
        val scale =
            minOf(
                1f,
                constraints.maxWidth / placeable.width.toFloat(),
                constraints.maxHeight / placeable.height.toFloat(),
            )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.placeWithLayer(
                x = ((constraints.maxWidth - placeable.width * scale) / 2).roundToInt(),
                y = ((constraints.maxHeight - placeable.height * scale) / 2).roundToInt(),
            ) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            }
        }
    }
}

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
private fun ShareConfirmButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label: @Composable () -> Unit = {
        Text(
            text = stringResource(Res.string.action_share),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.W600),
        )
    }
    AdaptiveWidget(
        material = {
            Button(onClick = onClick, modifier = modifier) { label() }
        },
        cupertino = {
            BandalartGlassButton(
                onClick = onClick,
                modifier = modifier,
                hazeState = null,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) { label() }
        },
    )
}
