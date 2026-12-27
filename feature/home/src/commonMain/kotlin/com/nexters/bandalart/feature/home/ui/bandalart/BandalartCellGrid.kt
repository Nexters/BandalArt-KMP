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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.feature.home.HomeScreen
import kotlinx.collections.immutable.persistentListOf
import androidx.compose.ui.tooling.preview.Preview
import kotlin.math.abs

@Composable
fun BandalartCellGrid(
    bandalartData: BandalartUiModel,
    subCell: SubCell,
    rows: Int,
    cols: Int,
    tooltipTaskCellId: Long? = null,
    onTaskCompletionTooltipDismissed: () -> Unit = {},
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    completionMotionEnabled: Boolean = false,
    revealElapsed: () -> Float = { TEMPLATE_REVEAL_MILLIS.toFloat() },
    boardRowOffset: Int = 0,
    boardColOffset: Int = 0,
) {
    val waveElapsed =
        rememberCompletionElapsed(
            cellId = subCell.subCellData!!.id,
            isCompleted = subCell.subCellData.isCompleted,
            enabled = completionMotionEnabled,
            durationMillis = GROUP_WAVE_MILLIS,
        )
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        var taskIndex = 0
        repeat(rows) { rowIndex ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                repeat(cols) { colIndex ->
                    val isSubCell = rowIndex == subCell.subCellRowIndex && colIndex == subCell.subCellColIndex
                    val cellData =
                        if (isSubCell) {
                            subCell.subCellData
                        } else {
                            subCell.subCellData.children[taskIndex++]
                        }
                    val distance = abs(rowIndex - subCell.subCellRowIndex) + abs(colIndex - subCell.subCellColIndex)
                    val revealDistance = templateBoardDistance(boardRowOffset + rowIndex, boardColOffset + colIndex)
                    BandalartCell(
                        modifier =
                            Modifier.weight(1f).graphicsLayer {
                                val elapsed = revealElapsed()
                                val scale =
                                    groupWaveScale(waveElapsed(), distance) *
                                        templateRevealScale(elapsed, revealDistance)
                                alpha = templateRevealAlpha(elapsed, revealDistance)
                                scaleX = scale
                                scaleY = scale
                            },
                        bandalartData = bandalartData,
                        cellType = if (isSubCell) CellType.SUB else CellType.TASK,
                        cellInfo =
                            CellInfo(
                                isSubCell = isSubCell,
                                colIndex = colIndex,
                                rowIndex = rowIndex,
                                colCnt = cols,
                                rowCnt = rows,
                            ),
                        cellData = cellData,
                        showTaskCompletionTooltip = cellData.id == tooltipTaskCellId,
                        onTaskCompletionTooltipDismissed = onTaskCompletionTooltipDismissed,
                        completionMotionEnabled = completionMotionEnabled,
                        onHomeUiAction = onHomeUiAction,
                    )
                }
            }
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartCellGridPreview() {
    val subCellList =
        persistentListOf(
            SubCell(2, 3, 1, 1, dummyBandalartChartData.children[0]),
            SubCell(3, 2, 1, 0, dummyBandalartChartData.children[1]),
            SubCell(3, 2, 1, 1, dummyBandalartChartData.children[2]),
            SubCell(2, 3, 0, 1, dummyBandalartChartData.children[3]),
        )

    BandalartTheme {
        BandalartCellGrid(
            bandalartData =
                BandalartUiModel(
                    id = 0L,
                    mainColor = "#3FFFBA",
                    subColor = "#111827",
                ),
            subCell = subCellList[1],
            rows = subCellList[1].rowCnt,
            cols = subCellList[1].colCnt,
            onHomeUiAction = {},
        )
    }
}
