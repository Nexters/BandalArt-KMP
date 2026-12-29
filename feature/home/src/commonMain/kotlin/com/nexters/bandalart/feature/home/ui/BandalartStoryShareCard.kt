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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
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
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.ui.bandalart.BandalartChart
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal val STORY_SHARE_CARD_WIDTH = 360.dp
internal val STORY_SHARE_CARD_HEIGHT = 640.dp
private val STORY_SHARE_BOARD_SIZE = 330.dp
private const val STORY_SHARE_PROGRESS_MAX = 100f

/**
 * 9:16 인스타 스토리 비율의 공유 카드를 화면에 표시하지 않고 [graphicsLayer]에만 기록한다.
 * 뷰포트 크기가 좁거나 가로 화면이어도 항상 360dp x 640dp(9:16) 고정 크기로 렌더링한다.
 */
@Composable
internal fun OffscreenStoryShareCapture(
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
            BandalartStoryShareCard(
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
        val cardWidthPx = STORY_SHARE_CARD_WIDTH.roundToPx()
        val cardHeightPx = STORY_SHARE_CARD_HEIGHT.roundToPx()
        val placeable =
            measurables.first().measure(
                Constraints.fixed(width = cardWidthPx, height = cardHeightPx),
            )
        layout(width = 0, height = 0) {
            placeable.place(x = 0, y = 0)
        }
    }
}

@Composable
internal fun BandalartStoryShareCard(
    bandalartData: BandalartUiModel,
    bandalartCellData: BandalartCellEntity,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    val mainColor = bandalartData.mainColor.toColor()
    val progressFraction = (bandalartData.completionRatio / STORY_SHARE_PROGRESS_MAX).coerceIn(0f, 1f)

    Column(
        modifier =
            modifier
                .size(width = STORY_SHARE_CARD_WIDTH, height = STORY_SHARE_CARD_HEIGHT)
                .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(36.dp))
        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StoryShareEmojiBadge(profileEmoji = bandalartData.profileEmoji)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = bandalartData.titleText.ifEmpty { stringResource(Res.string.home_empty_title) },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.W700),
                color =
                    if (bandalartData.titleText.isEmpty()) {
                        MaterialTheme.colorScheme.outline
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            StoryShareMetaRow(
                completionRatio = bandalartData.completionRatio,
                dueDate = bandalartData.dueDate,
                completionStreak = completionStreak,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                if (progressFraction > 0f) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(mainColor),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        BandalartChart(
            bandalartData = bandalartData,
            bandalartCellData = bandalartCellData,
            showTaskCompletionTooltip = false,
            templateRevealEnabled = false,
            onHomeUiAction = {},
            maxBoardSize = STORY_SHARE_BOARD_SIZE,
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(12.dp))

        StoryShareWatermark(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StoryShareEmojiBadge(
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
private fun StoryShareMetaRow(
    completionRatio: Int,
    dueDate: String?,
    completionStreak: Int,
    modifier: Modifier = Modifier,
) {
    val metaItems =
        buildList {
            add(stringResource(Res.string.home_complete_ratio, completionRatio))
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
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun StoryShareWatermark(modifier: Modifier = Modifier) {
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 14.dp, vertical = 8.dp),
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
                    text = STORY_SHARE_BRAND_TAGLINE,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .size(STORY_SHARE_QR_SIZE)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_story_share_qr),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(STORY_SHARE_QR_SIZE),
            )
        }
    }
}

private const val STORY_SHARE_BRAND_TAGLINE = "5×5 Mandalart"
private val STORY_SHARE_QR_SIZE = 44.dp

@Preview
@Composable
private fun BandalartStoryShareCardLightPreview() {
    BandalartTheme(darkTheme = false) {
        BandalartStoryShareCard(
            bandalartData = dummyBandalartData,
            bandalartCellData = dummyBandalartChartData,
            completionStreak = 7,
        )
    }
}

@Preview
@Composable
private fun BandalartStoryShareCardDarkPreview() {
    BandalartTheme(darkTheme = true) {
        BandalartStoryShareCard(
            bandalartData = dummyBandalartData,
            bandalartCellData = dummyBandalartChartData,
            completionStreak = 7,
        )
    }
}
