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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.app_name
import bandalart.core.designsystem.generated.resources.home_complete_ratio
import bandalart.core.designsystem.generated.resources.home_completion_streak
import bandalart.core.designsystem.generated.resources.home_empty_title
import bandalart.core.designsystem.generated.resources.ic_app
import bandalart.core.designsystem.generated.resources.ic_empty_emoji
import bandalart.core.designsystem.generated.resources.ic_story_share_qr
import com.nexters.bandalart.core.common.extension.recordOnlyToGraphicsLayer
import com.nexters.bandalart.core.common.extension.toColor
import com.nexters.bandalart.core.common.extension.toFormatDate
import com.nexters.bandalart.core.common.getLocale
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.ui.component.emoji.BandalartEmoji
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.ShareRatio
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.ui.bandalart.BandalartChart
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

// 칸에 글자 세 줄이 잘리지 않고 들어가는 크기.
private val SHARE_BOARD_SIZE = 330.dp

// BandalartChart가 좌우 15dp를 스스로 빼므로 표를 담는 칸은 그만큼 넓어야 한다.
private val SHARE_BOARD_SLOT_WIDTH = SHARE_BOARD_SIZE + 30.dp
private const val SHARE_PROGRESS_MAX = 100f

/** 선택한 비율의 공유 카드를 화면에 표시하지 않고 [graphicsLayer]에만 기록한다. */
@Composable
internal fun OffscreenShareCapture(
    ratio: ShareRatio,
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    completionStreak: Int,
    graphicsLayer: GraphicsLayer,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = MaterialTheme.colorScheme.background

    Layout(
        modifier = modifier.clearAndSetSemantics {},
        content = {
            BandalartShareCard(
                ratio = ratio,
                bandalartData = bandalartData,
                bandalartCellData = bandalartCellData,
                completionStreak = completionStreak,
                modifier =
                    Modifier.recordOnlyToGraphicsLayer(
                        graphicsLayer = graphicsLayer,
                        captureBackgroundColor = backgroundColor,
                    ),
            )
        },
    ) { measurables, _ ->
        val placeable = measurables.first().measure(Constraints())
        layout(width = 0, height = 0) {
            placeable.place(x = 0, y = 0)
        }
    }
}

/** 기기 밀도와 글자 크기 설정에 상관없이 [ShareRatio]의 픽셀 크기로 그리는 공유 카드. */
@Composable
internal fun BandalartShareCard(
    ratio: ShareRatio,
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    val board: @Composable () -> Unit = {
        BandalartChart(
            bandalartData = bandalartData,
            bandalartCellData = bandalartCellData,
            showTaskCompletionTooltip = false,
            templateRevealEnabled = false,
            onHomeUiAction = {},
            maxBoardSize = SHARE_BOARD_SIZE,
        )
    }

    CompositionLocalProvider(LocalDensity provides Density(ratio.density, fontScale = 1f)) {
        Box(
            modifier =
                modifier
                    .size(ratio.size)
                    .background(MaterialTheme.colorScheme.background),
        ) {
            when (ratio) {
                ShareRatio.STORY -> StoryShareLayout(bandalartData, completionStreak, board)
                ShareRatio.PORTRAIT, ShareRatio.SQUARE -> FeedShareLayout(bandalartData, completionStreak, board)
                ShareRatio.WIDE -> WideShareLayout(bandalartData, completionStreak, board)
            }
        }
    }
}

@Composable
private fun StoryShareLayout(
    bandalartData: BandalartUiModel,
    completionStreak: Int,
    board: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Spacer(modifier = Modifier.weight(1f))
        ShareCenteredSummary(
            bandalartData = bandalartData,
            completionStreak = completionStreak,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        board()
        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(12.dp))
        ShareWatermark(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun FeedShareLayout(
    bandalartData: BandalartUiModel,
    completionStreak: Int,
    board: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShareEmojiBadge(profileEmoji = bandalartData.profileEmoji)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    ShareTitle(bandalartData = bandalartData, textAlign = TextAlign.Start, maxLines = 1)
                    ShareMetaText(bandalartData = bandalartData, completionStreak = completionStreak)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            ShareProgressBar(bandalartData = bandalartData)
        }
        board()
        // 4:5와 1:1은 캔버스가 커서 같은 dp의 QR이 더 작게 찍히므로 키운다.
        ShareWatermark(
            modifier = Modifier.fillMaxWidth(),
            qrSize = 72.dp,
        )
    }
}

@Composable
private fun WideShareLayout(
    bandalartData: BandalartUiModel,
    completionStreak: Int,
    board: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(start = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .height(SHARE_BOARD_SIZE),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            ShareCenteredSummary(
                bandalartData = bandalartData,
                completionStreak = completionStreak,
            )
            Spacer(modifier = Modifier.weight(1f))
            ShareWatermark(modifier = Modifier.fillMaxWidth())
        }
        Box(modifier = Modifier.width(SHARE_BOARD_SLOT_WIDTH)) {
            board()
        }
    }
}

@Composable
private fun ShareCenteredSummary(
    bandalartData: BandalartUiModel,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ShareEmojiBadge(profileEmoji = bandalartData.profileEmoji)
        Spacer(modifier = Modifier.height(12.dp))
        ShareTitle(bandalartData = bandalartData, textAlign = TextAlign.Center, maxLines = 2)
        Spacer(modifier = Modifier.height(12.dp))
        ShareMetaText(bandalartData = bandalartData, completionStreak = completionStreak)
        Spacer(modifier = Modifier.height(8.dp))
        ShareProgressBar(bandalartData = bandalartData)
    }
}

@Composable
private fun ShareTitle(
    bandalartData: BandalartUiModel,
    textAlign: TextAlign,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = bandalartData.titleText.ifEmpty { stringResource(Res.string.home_empty_title) },
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.W700),
        color =
            if (bandalartData.titleText.isEmpty()) {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun ShareProgressBar(
    bandalartData: BandalartUiModel,
    modifier: Modifier = Modifier,
) {
    val progressFraction = (bandalartData.completionRatio / SHARE_PROGRESS_MAX).coerceIn(0f, 1f)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        if (progressFraction > 0f) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progressFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(bandalartData.mainColor.toColor()),
            )
        }
    }
}

@Composable
private fun ShareEmojiBadge(
    profileEmoji: String?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (profileEmoji.isNullOrEmpty()) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_empty_emoji),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(28.dp),
                )
            } else {
                BandalartEmoji(
                    unicode = profileEmoji,
                    contentDescription = null,
                    size = 32.dp,
                )
            }
        }
    }
}

@Composable
private fun ShareMetaText(
    bandalartData: BandalartUiModel,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    val metaItems =
        buildList {
            add(stringResource(Res.string.home_complete_ratio, bandalartData.completionRatio))
            val dueDate = bandalartData.dueDate
            if (!dueDate.isNullOrEmpty()) {
                add(dueDate.toFormatDate(getLocale()))
            }
            if (completionStreak > 0) {
                add(stringResource(Res.string.home_completion_streak, completionStreak))
            }
        }

    Text(
        text = metaItems.joinToString(separator = " · "),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun ShareWatermark(
    modifier: Modifier = Modifier,
    qrSize: Dp = 60.dp,
) {
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_app),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(width = 14.dp, height = 16.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.W700),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = SHARE_BRAND_TAGLINE,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .size(qrSize)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_story_share_qr),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(qrSize),
            )
        }
    }
}

private const val SHARE_BRAND_TAGLINE = "5×5 Mandalart"

@Preview
@Composable
private fun BandalartShareCardLightPreview() {
    BandalartTheme(darkTheme = false) {
        Column {
            ShareRatio.entries.forEach { ratio ->
                BandalartShareCard(
                    ratio = ratio,
                    bandalartData = dummyBandalartData,
                    bandalartCellData = dummyBandalartChartData,
                    completionStreak = 7,
                )
            }
        }
    }
}

@Preview
@Composable
private fun BandalartShareCardDarkPreview() {
    BandalartTheme(darkTheme = true) {
        Column {
            ShareRatio.entries.forEach { ratio ->
                BandalartShareCard(
                    ratio = ratio,
                    bandalartData = dummyBandalartData,
                    bandalartCellData = dummyBandalartChartData,
                    completionStreak = 7,
                )
            }
        }
    }
}
