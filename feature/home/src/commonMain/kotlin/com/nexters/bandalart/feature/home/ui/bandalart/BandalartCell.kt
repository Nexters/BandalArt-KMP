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

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.add_description
import bandalart.core.designsystem.generated.resources.complete_description
import bandalart.core.designsystem.generated.resources.home_main_cell
import bandalart.core.designsystem.generated.resources.home_task_completion_tooltip
import bandalart.core.designsystem.generated.resources.home_complete_task_long_click
import bandalart.core.designsystem.generated.resources.home_uncomplete_task_long_click
import bandalart.core.designsystem.generated.resources.home_sub_cell
import com.nexters.bandalart.core.common.extension.toColor
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.HomeScreen
import com.skydoves.balloon.ArrowPositionRules
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.rememberBalloonBuilder
import com.skydoves.balloon.rememberBalloonState
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview

data class CellInfo(
    val isSubCell: Boolean = false,
    val colIndex: Int = 2,
    val rowIndex: Int = 2,
    val colCnt: Int = 1,
    val rowCnt: Int = 1,
    // TODO 상위 셀 정보 추가 필요(서브 목표가 비어 있을 경우, 태스크 셀을 먼저 작성할 수 없도록 validation)
    val parentCell: BandalartCellEntity? = null,
)

data class SubCell(
    val rowCnt: Int,
    val colCnt: Int,
    val subCellRowIndex: Int,
    val subCellColIndex: Int,
    val subCellData: BandalartCellEntity?,
)

@Composable
fun BandalartCell(
    bandalartData: BandalartUiModel,
    cellType: CellType,
    cellData: BandalartCellEntity,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    cellInfo: CellInfo = CellInfo(),
    outerPadding: Dp = 3.dp,
    innerPadding: Dp = 2.dp,
    mainCellPadding: Dp = 1.dp,
    showTaskCompletionTooltip: Boolean = false,
    onTaskCompletionTooltipDismissed: () -> Unit = {},
    completionMotionEnabled: Boolean = false,
) {
    // 완료하면 안내 툴팁이 다른 셀로 옮겨가 아래 분기가 바뀌므로, 효과 상태는 분기 밖에 둔다.
    val completionElapsed =
        rememberCompletionElapsed(
            cellId = cellData.id,
            isCompleted = cellData.isCompleted,
            enabled = completionMotionEnabled,
            durationMillis = CELL_COMPLETION_MILLIS,
        )
    val interactionSource = remember { MutableInteractionSource() }
    var pressPosition by remember(cellData.id) { mutableStateOf<Offset?>(null) }
    LaunchedEffect(interactionSource, cellData.id) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) pressPosition = interaction.pressPosition
        }
    }
    if (showTaskCompletionTooltip) {
        TaskCompletionTooltip(
            anchorKey = cellData.id,
            onDismiss = onTaskCompletionTooltipDismissed,
            modifier = modifier,
        ) {
            BandalartCellAnchor(
                bandalartData = bandalartData,
                cellType = cellType,
                cellData = cellData,
                onHomeUiAction = onHomeUiAction,
                cellInfo = cellInfo,
                outerPadding = outerPadding,
                innerPadding = innerPadding,
                mainCellPadding = mainCellPadding,
                completionElapsed = completionElapsed,
                interactionSource = interactionSource,
                pressPosition = { pressPosition },
            )
        }
    } else {
        BandalartCellAnchor(
            bandalartData = bandalartData,
            cellType = cellType,
            cellData = cellData,
            onHomeUiAction = onHomeUiAction,
            modifier = modifier,
            cellInfo = cellInfo,
            outerPadding = outerPadding,
            innerPadding = innerPadding,
            mainCellPadding = mainCellPadding,
            completionElapsed = completionElapsed,
            interactionSource = interactionSource,
            pressPosition = { pressPosition },
        )
    }
}

@Composable
private fun TaskCompletionTooltip(
    anchorKey: Long,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val backgroundColor = MaterialTheme.colorScheme.inverseSurface
    val contentColor = MaterialTheme.colorScheme.inverseOnSurface
    val style =
        rememberBalloonBuilder(key = backgroundColor) {
            setArrowSize(10.dp)
            setArrowPositionRules(ArrowPositionRules.ALIGN_ANCHOR)
            setBackgroundColor(backgroundColor)
            setCornerRadius(8.dp)
            setPadding(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 10.dp)
            setMargin(8.dp)
            setMaxWidth(280.dp)
            setDismissWhenClicked(true)
            setDismissWhenTouchOutside(true)
            setDismissWhenBackPressed(true)
            setAutoDismissDuration(0L)
        }
    val balloonState = rememberBalloonState(style = style, key = anchorKey)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    DisposableEffect(balloonState) {
        balloonState.onDismiss = { currentOnDismiss() }
        onDispose {
            balloonState.dismiss()
            balloonState.onDismiss = null
        }
    }
    LaunchedEffect(balloonState) {
        withFrameNanos { }
        balloonState.showAlignTop()
    }

    Balloon(
        state = balloonState,
        modifier = modifier,
        key = anchorKey,
        balloonContent = {
            Text(
                text = stringResource(Res.string.home_task_completion_tooltip),
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        content = content,
    )
}

@Composable
private fun BandalartCellAnchor(
    bandalartData: BandalartUiModel,
    cellType: CellType,
    cellData: BandalartCellEntity,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    cellInfo: CellInfo,
    outerPadding: Dp,
    innerPadding: Dp,
    mainCellPadding: Dp,
    completionElapsed: () -> Float,
    interactionSource: MutableInteractionSource,
    pressPosition: () -> Offset?,
) {
    val backgroundColor = getCellBackgroundColor(bandalartData, cellType, cellData)
    val incompleteColor = getCellBackgroundColor(bandalartData, cellType, cellData.copy(isCompleted = false))
    val accentColor = bandalartData.mainColor.toColor()
    val onLongClick =
        if (
            cellType == CellType.TASK &&
            !cellData.title.isNullOrBlank()
        ) {
            { onHomeUiAction(HomeScreen.Event.ToggleTaskCompletion(cellData)) }
        } else {
            null
        }
    val onLongClickLabel =
        if (onLongClick != null) {
            stringResource(
                if (cellData.isCompleted) {
                    Res.string.home_uncomplete_task_long_click
                } else {
                    Res.string.home_complete_task_long_click
                },
            )
        } else {
            null
        }

    Box(
        modifier =
            modifier
                .padding(
                    start =
                        if (cellType == CellType.MAIN)
                            mainCellPadding
                        else if (cellInfo.colIndex == 0)
                            outerPadding
                        else
                            innerPadding,
                    end =
                        if (cellType ==
                            CellType.MAIN)
                            mainCellPadding else if (cellInfo.colIndex == cellInfo.colCnt - 1)
                            outerPadding
                        else
                            innerPadding,
                    top =
                        if (cellType == CellType.MAIN)
                            mainCellPadding
                        else if (cellInfo.rowIndex == 0)
                            outerPadding
                        else
                            innerPadding,
                    bottom =
                        if (cellType ==
                            CellType.MAIN)
                            mainCellPadding else if (cellInfo.rowIndex == cellInfo.rowCnt - 1)
                            outerPadding
                        else
                            innerPadding,
                ).aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .drawBehind {
                    val elapsed = completionElapsed()
                    when {
                        elapsed >= CELL_COMPLETION_MILLIS -> drawRect(backgroundColor)
                        cellType == CellType.TASK ->
                            drawTaskCompletion(elapsed, pressPosition(), incompleteColor, accentColor, backgroundColor)
                        else -> drawSubCompletion(elapsed, incompleteColor, backgroundColor)
                    }
                }.combinedClickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = {
                        when (cellType) {
                            CellType.MAIN -> onHomeUiAction(HomeScreen.Event.OpenCell(CellType.MAIN, bandalartData.titleText.isEmpty(), cellData))
                            CellType.SUB -> onHomeUiAction(HomeScreen.Event.OpenCell(CellType.SUB, bandalartData.titleText.isEmpty(), cellData))
                            else -> onHomeUiAction(HomeScreen.Event.OpenCell(CellType.TASK, bandalartData.titleText.isEmpty(), cellData))
                        }
                    },
                    onLongClickLabel = onLongClickLabel,
                    onLongClick = onLongClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        CellContent(
            cellType = cellType,
            cellData = cellData,
            bandalartData = bandalartData,
            completionElapsed = completionElapsed,
        )
    }
}

@Composable
private fun CellContent(
    cellType: CellType,
    cellData: BandalartCellEntity,
    bandalartData: BandalartUiModel,
    completionElapsed: () -> Float,
) {
    when (cellType) {
        CellType.MAIN -> MainCellContent(cellData, bandalartData, completionElapsed)
        CellType.SUB -> SubCellContent(cellData, bandalartData, completionElapsed)
        else -> TaskCellContent(cellData, completionElapsed)
    }
}

@Composable
private fun MainCellContent(
    cellData: BandalartCellEntity,
    bandalartData: BandalartUiModel,
    completionElapsed: () -> Float,
) {
    val cellTextColor = bandalartData.subColor.toColor()

    if (cellData.title.isNullOrEmpty()) {
        EmptyMainCellContent(cellTextColor)
    } else {
        FilledCellContent(
            title = cellData.title!!,
            isCompleted = cellData.isCompleted,
            completionElapsed = completionElapsed,
            textColor = cellTextColor,
            fontWeight = FontWeight.W700,
        )
    }
}

@Composable
private fun SubCellContent(
    cellData: BandalartCellEntity,
    bandalartData: BandalartUiModel,
    completionElapsed: () -> Float,
) {
    val cellTextColor = bandalartData.mainColor.toColor()

    if (cellData.title.isNullOrEmpty()) {
        EmptySubCellContent(cellTextColor)
    } else {
        FilledCellContent(
            title = cellData.title!!,
            isCompleted = cellData.isCompleted,
            completionElapsed = completionElapsed,
            textColor = cellTextColor,
            fontWeight = FontWeight.W700,
        )
    }
}

@Composable
private fun TaskCellContent(
    cellData: BandalartCellEntity,
    completionElapsed: () -> Float,
) {
    val cellTextColor =
        if (cellData.isCompleted) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurface
        }

    if (cellData.title.isNullOrEmpty()) {
        EmptyTaskContent()
    } else {
        FilledCellContent(
            title = cellData.title!!,
            isCompleted = cellData.isCompleted,
            completionElapsed = completionElapsed,
            textColor = cellTextColor,
            fontWeight = FontWeight.W500,
        )
    }
}

@Composable
private fun EmptyMainCellContent(textColor: Color) {
    Box(contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CellText(
                cellText = stringResource(Res.string.home_main_cell),
                cellTextColor = textColor,
                fontWeight = FontWeight.W700,
            )
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(Res.string.add_description),
                tint = textColor,
                modifier =
                    Modifier
                        .size(20.dp)
                        .offset(y = (-4).dp),
            )
        }
    }
}

@Composable
private fun EmptySubCellContent(textColor: Color) {
    Box(contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CellText(
                cellText = stringResource(Res.string.home_sub_cell),
                cellTextColor = textColor,
                fontWeight = FontWeight.W700,
            )
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(Res.string.add_description),
                tint = textColor,
                modifier =
                    Modifier
                        .size(20.dp)
                        .offset(y = (-4).dp),
            )
        }
    }
}

@Composable
private fun EmptyTaskContent() {
    Icon(
        imageVector = Icons.Default.Add,
        contentDescription = stringResource(Res.string.add_description),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

@Composable
private fun FilledCellContent(
    title: String,
    isCompleted: Boolean,
    completionElapsed: () -> Float,
    textColor: Color,
    fontWeight: FontWeight,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CellText(
            cellText = title,
            cellTextColor = textColor,
            fontWeight = fontWeight,
            textAlpha = if (isCompleted) 0.6f else 1f,
        )

        if (isCompleted) {
            CompletionCheck(
                elapsedMillis = completionElapsed,
                contentDescription = stringResource(Res.string.complete_description),
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp),
            )
        }
    }
}

@Composable
private fun getCellBackgroundColor(
    bandalartData: BandalartUiModel,
    cellType: CellType,
    cellData: BandalartCellEntity,
): Color =
    when {
        // 메인 목표 달성
        cellType == CellType.MAIN && cellData.isCompleted -> bandalartData.mainColor.toColor().copy(alpha = 0.6f)
        // 메인 목표 미달성
        cellType == CellType.MAIN -> bandalartData.mainColor.toColor()
        // 서브 목표 달성
        cellType == CellType.SUB && cellData.isCompleted -> bandalartData.subColor.toColor().copy(alpha = 0.6f)
        // 서브 목표 미달성
        cellType == CellType.SUB -> bandalartData.subColor.toColor()
        // 태스크 목표 달성
        cellData.isCompleted -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.surface
    }

// @ComponentPreview
@Preview
@Composable
private fun BandalartCellPreview() {
    BandalartTheme {
        BandalartCell(
            bandalartData =
                BandalartUiModel(
                    id = 0L,
                    mainColor = "#FF3FFFBA",
                    subColor = "#FF111827",
                ),
            cellType = CellType.MAIN,
            cellData =
                BandalartCellEntity(
                    title = "메인 목표",
                    isCompleted = false,
                ),
            onHomeUiAction = {},
        )
    }
}
