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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.home_layout_id
import bandalart.core.designsystem.generated.resources.home_main_id
import com.nexters.bandalart.core.common.extension.toColor
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import com.nexters.bandalart.feature.home.HomeScreen
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun BandalartChart(
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    showTaskCompletionTooltip: Boolean = false,
    onTaskCompletionTooltipDismissed: () -> Unit = {},
    templateRevealEnabled: Boolean = false,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    maxBoardSize: Dp = Dp.Infinity,
) {
    val reduceMotion = isReduceMotionEnabled()
    // 표를 모두 채우면 곧바로 완료 화면용 이미지를 찍으므로, 효과 도중 모습이 찍히지 않게 최종 상태로 그린다.
    val completionMotionEnabled = !reduceMotion && !bandalartCellData.isCompleted
    val revealElapsed =
        rememberTemplateRevealElapsed(
            bandalartId = bandalartData.id,
            enabled = !reduceMotion && templateRevealEnabled && !bandalartCellData.isCompleted,
        )
    BoxWithConstraints {
        val paddedMaxWidth = remember(maxWidth, maxBoardSize) { min(maxWidth - (15.dp * 2), maxBoardSize) }
        val cellTextScale = cellTextScaleFor(paddedMaxWidth)
        val tooltipTaskCellId =
            remember(bandalartCellData, showTaskCompletionTooltip) {
                if (showTaskCompletionTooltip) {
                    bandalartCellData.firstIncompleteTaskCellId()
                } else {
                    null
                }
            }

        val subCellList =
            persistentListOf(
                SubCell(2, 3, 1, 1, bandalartCellData.children[0]),
                SubCell(3, 2, 1, 0, bandalartCellData.children[1]),
                SubCell(3, 2, 1, 1, bandalartCellData.children[2]),
                SubCell(2, 3, 0, 1, bandalartCellData.children[3]),
            )
        val subBoardOffsets =
            persistentListOf(
                0 to 0,
                0 to 3,
                2 to 0,
                3 to 2,
            )

        CompositionLocalProvider(LocalCellTextScale provides cellTextScale) {
            Layout(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                content = {
                    for (index in subCellList.indices) {
                        val (boardRowOffset, boardColOffset) = subBoardOffsets[index]
                        Box(
                            modifier =
                                Modifier
                                    .layoutId(stringResource(Res.string.home_layout_id, index + 1))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(color = MaterialTheme.colorScheme.surfaceContainer),
                        ) {
                            BandalartCellGrid(
                                bandalartData = bandalartData,
                                subCell = subCellList[index],
                                rows = subCellList[index].rowCnt,
                                cols = subCellList[index].colCnt,
                                tooltipTaskCellId = tooltipTaskCellId,
                                onTaskCompletionTooltipDismissed = onTaskCompletionTooltipDismissed,
                                completionMotionEnabled = completionMotionEnabled,
                                revealElapsed = revealElapsed,
                                boardRowOffset = boardRowOffset,
                                boardColOffset = boardColOffset,
                                onHomeUiAction = onHomeUiAction,
                            )
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .layoutId(stringResource(Res.string.home_main_id))
                                .graphicsLayer {
                                    val elapsed = revealElapsed()
                                    val revealScale = templateRevealScale(elapsed, distance = 0)
                                    alpha = templateRevealAlpha(elapsed, distance = 0)
                                    scaleX = revealScale
                                    scaleY = revealScale
                                }.clip(RoundedCornerShape(10.dp))
                                .background(color = bandalartData.mainColor.toColor()),
                    ) {
                        BandalartCell(
                            cellType = CellType.MAIN,
                            bandalartData = bandalartData,
                            cellData = bandalartCellData,
                            onHomeUiAction = onHomeUiAction,
                        )
                    }
                },
            ) { measurables, constraints ->
                val sub1 = measurables.first { it.layoutId == "Sub 1" }
                val sub2 = measurables.first { it.layoutId == "Sub 2" }
                val sub3 = measurables.first { it.layoutId == "Sub 3" }
                val sub4 = measurables.first { it.layoutId == "Sub 4" }
                val main = measurables.first { it.layoutId == "Main" }

                val chartWidth = paddedMaxWidth.roundToPx()
                val mainWidth = chartWidth / 5
                val padding = 1.dp.roundToPx()

                val mainConstraints = Constraints.fixed(width = mainWidth, height = mainWidth)
                val sub1Constraints = Constraints.fixed(width = mainWidth * 3 - padding, height = mainWidth * 2 - padding)
                val sub2Constraints = Constraints.fixed(width = mainWidth * 2 - padding, height = mainWidth * 3 - padding)
                val sub3Constraints = Constraints.fixed(width = mainWidth * 2 - padding, height = mainWidth * 3 - padding)
                val sub4Constraints = Constraints.fixed(width = mainWidth * 3 - padding, height = mainWidth * 2 - padding)

                val mainPlaceable = main.measure(mainConstraints)
                val sub1Placeable = sub1.measure(sub1Constraints)
                val sub2Placeable = sub2.measure(sub2Constraints)
                val sub3Placeable = sub3.measure(sub3Constraints)
                val sub4Placeable = sub4.measure(sub4Constraints)

                layout(width = chartWidth, height = chartWidth) {
                    mainPlaceable.place(x = mainWidth * 2, y = mainWidth * 2)
                    sub1Placeable.place(x = 0, y = 0)
                    sub2Placeable.place(x = mainWidth * 3 + padding, y = 0)
                    sub3Placeable.place(x = 0, y = mainWidth * 2 + padding)
                    sub4Placeable.place(x = mainWidth * 2 + padding, y = mainWidth * 3 + padding)
                }
            }
        }
    }
}

// 세로 휴대폰의 표 한 변(300~400dp)에서는 글자 크기를 바꾸지 않는다.
internal fun cellTextScaleFor(boardSize: Dp): Float =
    when {
        boardSize > 400.dp -> (boardSize / 400.dp).coerceAtMost(1.5f)
        boardSize < 300.dp -> (boardSize / 300.dp).coerceAtLeast(0.85f)
        else -> 1f
    }

internal fun BandalartCellEntity.firstIncompleteTaskCellId(): Long? =
    children
        .asSequence()
        .flatMap { subCell -> subCell.children.asSequence() }
        .firstOrNull { taskCell ->
            !taskCell.title.isNullOrBlank() && !taskCell.isCompleted
        }?.id

// @ComponentPreview
@Preview
@Composable
private fun BandalartChartPreview() {
    BandalartTheme {
        BandalartChart(
            bandalartCellData = dummyBandalartChartData,
            bandalartData =
                BandalartUiModel(
                    id = 0L,
                    mainColor = "#3FFFBA",
                    subColor = "#111827",
                ),
            onHomeUiAction = {},
        )
    }
}
