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

package com.nexters.bandalart.feature.home.ui

import com.kyant.backdrop.Backdrop
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.check_description
import bandalart.core.designsystem.generated.resources.edit_description
import bandalart.core.designsystem.generated.resources.empty_emoji_description
import bandalart.core.designsystem.generated.resources.home_complete
import bandalart.core.designsystem.generated.resources.home_complete_ratio
import bandalart.core.designsystem.generated.resources.home_completion_streak
import bandalart.core.designsystem.generated.resources.home_completion_streak_empty
import bandalart.core.designsystem.generated.resources.home_daily_reset_badge
import bandalart.core.designsystem.generated.resources.home_empty_title
import bandalart.core.designsystem.generated.resources.home_routine_settings_tooltip
import bandalart.core.designsystem.generated.resources.ic_edit
import bandalart.core.designsystem.generated.resources.ic_empty_emoji
import bandalart.core.designsystem.generated.resources.ic_option
import bandalart.core.designsystem.generated.resources.option_description
import bandalart.core.designsystem.generated.resources.routine_settings_title
import bandalart.core.designsystem.generated.resources.settings_weekly_review_open
import com.nexters.bandalart.core.common.extension.toColor
import com.nexters.bandalart.core.common.extension.toFormatDate
import com.nexters.bandalart.core.common.getLocale
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.designsystem.theme.Gray900
import com.nexters.bandalart.core.domain.entity.BandalartCellEntity
import com.nexters.bandalart.core.ui.component.emoji.BandalartEmoji
import com.nexters.bandalart.core.ui.isReduceMotionEnabled
import com.nexters.bandalart.feature.home.model.BandalartUiModel
import com.nexters.bandalart.feature.home.model.CellType
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartCellData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.ui.bandalart.BandalartDropDownMenu
import com.nexters.bandalart.feature.home.HomeScreen
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import kotlin.math.roundToInt

@Composable
fun HomeHeader(
    bandalartData: BandalartUiModel,
    isDropDownMenuOpened: Boolean,
    cellData: BandalartCellEntity,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
    showRoutineSettingsTooltip: Boolean = false,
    onRoutineSettingsTooltipDismissed: () -> Unit = {},
    compact: Boolean = false,
    completionStreak: Int = 0,
    dropDownMenuBackdrop: Backdrop? = null,
) {
    val reduceMotion = isReduceMotionEnabled()
    val completionRatioMotion =
        rememberCompletionRatioMotion(
            bandalartId = bandalartData.id,
            completionRatio = bandalartData.completionRatio,
        )
    val streakHistory = remember { HeaderMotionHistory<Pair<Long, Int>?>(null) }
    val animateStreak =
        shouldAnimateStreakIncrease(
            previous = streakHistory.value,
            bandalartId = bandalartData.id,
            streak = completionStreak,
            enabled = !reduceMotion,
        )
    SideEffect { streakHistory.value = bandalartData.id to completionStreak }

    val completedHistory = remember { HeaderMotionHistory<Pair<Long, Boolean>?>(null) }
    val badgeProgress =
        remember(bandalartData.id, bandalartData.isCompleted) {
            Animatable(
                if (shouldPlayCompleteBadgePop(
                        previous = completedHistory.value,
                        bandalartId = bandalartData.id,
                        isCompleted = bandalartData.isCompleted,
                        enabled = !reduceMotion,
                    )
                ) {
                    0f
                } else {
                    1f
                },
            )
        }
    SideEffect { completedHistory.value = bandalartData.id to bandalartData.isCompleted }
    LaunchedEffect(badgeProgress) {
        if (badgeProgress.value < 1f) {
            badgeProgress.animateTo(1f, tween(BADGE_POP_MILLIS, easing = EaseOutBack))
        }
    }
    Column(modifier.padding(horizontal = 16.dp)) {
        if (compact) {
            // 휴대폰 가로처럼 높이가 낮은 화면에서는 이모지와 제목을 한 줄에 둔다.
            Row(verticalAlignment = Alignment.CenterVertically) {
                HomeProfileEmoji(bandalartData = bandalartData, onHomeUiAction = onHomeUiAction)
                Spacer(modifier = Modifier.width(12.dp))
                HomeTitle(
                    bandalartData = bandalartData,
                    cellData = cellData,
                    isDropDownMenuOpened = isDropDownMenuOpened,
                    showRoutineSettingsTooltip = showRoutineSettingsTooltip,
                    onRoutineSettingsTooltipDismissed = onRoutineSettingsTooltipDismissed,
                    onHomeUiAction = onHomeUiAction,
                    dropDownMenuBackdrop = dropDownMenuBackdrop,
                    textAlignment = Alignment.CenterStart,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            Spacer(modifier = Modifier.height(24.dp))
            Column {
                HomeProfileEmoji(
                    bandalartData = bandalartData,
                    onHomeUiAction = onHomeUiAction,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(12.dp))
                HomeTitle(
                    bandalartData = bandalartData,
                    cellData = cellData,
                    isDropDownMenuOpened = isDropDownMenuOpened,
                    showRoutineSettingsTooltip = showRoutineSettingsTooltip,
                    onRoutineSettingsTooltipDismissed = onRoutineSettingsTooltipDismissed,
                    onHomeUiAction = onHomeUiAction,
                    dropDownMenuBackdrop = dropDownMenuBackdrop,
                    textAlignment = Alignment.Center,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 폭이 좁으면 항목을 글자 단위로 줄바꿈하지 않고 통째로 다음 줄로 내린다.
            HomeHeaderInfoLine(
                modifier = Modifier.weight(1f),
                items =
                    buildList {
                        add {
                            val shownRatio by remember(completionRatioMotion) {
                                derivedStateOf { completionRatioMotion.ratio.roundToInt() }
                            }
                            // 숫자가 올라가는 동안에도 스크린 리더에는 최종 달성률만 알린다.
                            val finalText =
                                stringResource(Res.string.home_complete_ratio, bandalartData.completionRatio)
                            Text(
                                text = stringResource(Res.string.home_complete_ratio, shownRatio),
                                modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(finalText) },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.W500,
                                letterSpacing = (-0.24).sp,
                            )
                        }
                        if (!bandalartData.dueDate.isNullOrEmpty()) {
                            add {
                                Text(
                                    text = bandalartData.dueDate.toFormatDate(getLocale()),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.W500,
                                    letterSpacing = (-0.24).sp,
                                )
                            }
                        }
                        add {
                            val streakDescription =
                                if (completionStreak > 0) {
                                    stringResource(Res.string.home_completion_streak, completionStreak)
                                } else {
                                    stringResource(Res.string.home_completion_streak_empty)
                                }
                            AnimatedContent(
                                targetState = completionStreak,
                                transitionSpec = {
                                    if (animateStreak) {
                                        (
                                            slideInVertically(
                                                tween(STREAK_ROLL_MILLIS, easing = LinearOutSlowInEasing),
                                            ) { it / 2 } + fadeIn(tween(STREAK_FADE_IN_MILLIS))
                                        ) togetherWith
                                            (
                                                slideOutVertically(
                                                    tween(STREAK_ROLL_MILLIS, easing = LinearOutSlowInEasing),
                                                ) { -it / 2 } + fadeOut(tween(STREAK_FADE_OUT_MILLIS))
                                            )
                                    } else {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    }
                                },
                                modifier =
                                    Modifier
                                        .clickable(
                                            onClickLabel = stringResource(Res.string.settings_weekly_review_open),
                                            role = Role.Button,
                                            onClick = { onHomeUiAction(HomeScreen.Event.OpenWeeklyReview) },
                                        ).clearAndSetSemantics {
                                            text = AnnotatedString(streakDescription)
                                        },
                                label = "completionStreakRoll",
                            ) { shownStreak ->
                                Text(
                                    text =
                                        if (shownStreak > 0) {
                                            stringResource(Res.string.home_completion_streak, shownStreak)
                                        } else {
                                            stringResource(Res.string.home_completion_streak_empty)
                                        },
                                    color =
                                        if (shownStreak > 0) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.W500,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    letterSpacing = (-0.24).sp,
                                )
                            }
                        }
                    },
            )
            if (bandalartData.dailyResetEnabled) {
                val dailyResetLabel = stringResource(Res.string.home_daily_reset_badge)
                Box(
                    modifier =
                        Modifier
                            .padding(end = if (bandalartData.isCompleted) 6.dp else 0.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(24.dp),
                            ).clickable(
                                onClickLabel = stringResource(Res.string.routine_settings_title),
                                role = Role.Button,
                                onClick = { onHomeUiAction(HomeScreen.Event.OpenRoutineSettings) },
                            ).clearAndSetSemantics {
                                text = AnnotatedString(dailyResetLabel)
                            },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = dailyResetLabel,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.W600,
                            modifier = Modifier.padding(start = 2.dp),
                            letterSpacing = (-0.2).sp,
                        )
                    }
                }
            }
            if (bandalartData.isCompleted) {
                Box(
                    modifier
                        .graphicsLayer {
                            val progress = if (reduceMotion) 1f else badgeProgress.value
                            val badgeScale = BADGE_START_SCALE + (1f - BADGE_START_SCALE) * progress
                            scaleX = badgeScale
                            scaleY = badgeScale
                            alpha = progress.coerceIn(0f, 1f)
                        }.clip(RoundedCornerShape(24.dp))
                        .background(color = bandalartData.mainColor.toColor()),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(Res.string.check_description),
                            tint = Gray900,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(Res.string.home_complete),
                            color = Gray900,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.W600,
                            modifier = Modifier.padding(start = 2.dp),
                            letterSpacing = (-0.2).sp,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        CompletionRatioProgressBar(
            motion = completionRatioMotion,
            progressColor = bandalartData.mainColor.toColor(),
        )
        if (!compact) {
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

/**
 * 홈 헤더의 달성률·마감일·연속 달성 줄.
 * 항목 사이에 구분선을 두고, 다음 항목이 남은 폭에 들어가지 않으면 그 항목을 구분선 없이 다음 줄 맨 앞에 둔다.
 */
@Composable
private fun HomeHeaderInfoLine(
    items: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
) {
    Layout(
        modifier = modifier,
        content = {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    VerticalDivider(
                        modifier =
                            Modifier
                                .padding(horizontal = 6.dp)
                                .height(8.dp),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                Box { item() }
            }
        },
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(looseConstraints) }
        val maxWidth = constraints.maxWidth
        // 줄마다 (placeable, x) 목록. 항목은 짝수, 구분선은 홀수 index에 있다.
        val lines = mutableListOf(mutableListOf<Pair<Placeable, Int>>())
        var x = 0
        for (itemIndex in 0 until (placeables.size + 1) / 2) {
            val item = placeables[itemIndex * 2]
            if (itemIndex == 0) {
                lines.last() += item to 0
                x = item.width
                continue
            }
            val divider = placeables[itemIndex * 2 - 1]
            if (x + divider.width + item.width <= maxWidth) {
                lines.last() += divider to x
                lines.last() += item to x + divider.width
                x += divider.width + item.width
            } else {
                lines += mutableListOf(item to 0)
                x = item.width
            }
        }
        val lineHeights = lines.map { line -> line.maxOf { (placeable, _) -> placeable.height } }
        val width = if (constraints.hasBoundedWidth) maxWidth else lines.maxOf { line -> line.maxOf { (p, px) -> px + p.width } }
        layout(width, lineHeights.sum()) {
            var y = 0
            lines.forEachIndexed { lineIndex, line ->
                val lineHeight = lineHeights[lineIndex]
                line.forEach { (placeable, px) ->
                    placeable.placeRelative(px, y + (lineHeight - placeable.height) / 2)
                }
                y += lineHeight
            }
        }
    }
}

@Composable
private fun HomeProfileEmoji(
    bandalartData: BandalartUiModel,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = isReduceMotionEnabled()
    val emojiHistory = remember { HeaderMotionHistory<Pair<Long, String?>?>(null) }
    val emojiProgress =
        remember(bandalartData.id, bandalartData.profileEmoji) {
            Animatable(
                if (shouldPlayEmojiPop(
                        previous = emojiHistory.value,
                        bandalartId = bandalartData.id,
                        emoji = bandalartData.profileEmoji,
                        enabled = !reduceMotion,
                    )
                ) {
                    0f
                } else {
                    1f
                },
            )
        }
    SideEffect { emojiHistory.value = bandalartData.id to bandalartData.profileEmoji }
    LaunchedEffect(emojiProgress) {
        if (emojiProgress.value < 1f) {
            emojiProgress.animateTo(1f, tween(EMOJI_POP_MILLIS, easing = EaseOutBack))
        }
    }

    Box(modifier = modifier) {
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
                            onHomeUiAction(HomeScreen.Event.OpenEmoji)
                        },
                contentAlignment = Alignment.Center,
            ) {
                if (bandalartData.profileEmoji.isNullOrEmpty()) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.ic_empty_emoji),
                        contentDescription = stringResource(Res.string.empty_emoji_description),
                        tint = Color.Unspecified,
                    )
                } else {
                    Box(
                        modifier =
                            Modifier.graphicsLayer {
                                val progress = if (reduceMotion) 1f else emojiProgress.value
                                val emojiScale = EMOJI_START_SCALE + (1f - EMOJI_START_SCALE) * progress
                                scaleX = emojiScale
                                scaleY = emojiScale
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        BandalartEmoji(
                            unicode = bandalartData.profileEmoji.orEmpty(),
                            contentDescription = stringResource(Res.string.edit_description),
                            size = 36.dp,
                        )
                    }
                }
            }
        }
        if (bandalartData.profileEmoji.isNullOrEmpty()) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_edit),
                contentDescription = stringResource(Res.string.edit_description),
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp),
                tint = Color.Unspecified,
            )
        }
    }
}

@Composable
private fun HomeTitle(
    bandalartData: BandalartUiModel,
    cellData: BandalartCellEntity,
    isDropDownMenuOpened: Boolean,
    showRoutineSettingsTooltip: Boolean,
    onRoutineSettingsTooltipDismissed: () -> Unit,
    onHomeUiAction: (HomeScreen.Event) -> Unit,
    dropDownMenuBackdrop: Backdrop?,
    textAlignment: Alignment,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .wrapContentHeight(),
    ) {
        Text(
            text = bandalartData.titleText.ifEmpty { stringResource(Res.string.home_empty_title) },
            color =
                if (bandalartData.titleText.isEmpty()) {
                    MaterialTheme.colorScheme.outline
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
            fontSize = 20.sp,
            fontWeight = FontWeight.W700,
            modifier =
                Modifier
                    .align(textAlignment)
                    .clickable {
                        onHomeUiAction(HomeScreen.Event.OpenCell(CellType.MAIN, bandalartData.titleText.isEmpty(), cellData))
                    },
            letterSpacing = (-0.4).sp,
        )
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            if (showRoutineSettingsTooltip) {
                RoutineSettingsTooltip(
                    anchorKey = bandalartData.id,
                    onDismiss = onRoutineSettingsTooltipDismissed,
                ) {
                    RoutineSettingsMenuAnchor(onHomeUiAction)
                }
            } else {
                RoutineSettingsMenuAnchor(onHomeUiAction)
            }
        }
        BandalartDropDownMenu(
            isDropDownMenuOpened = isDropDownMenuOpened,
            onAction = onHomeUiAction,
            backdrop = dropDownMenuBackdrop,
        )
    }
}

@Composable
private fun RoutineSettingsMenuAnchor(onHomeUiAction: (HomeScreen.Event) -> Unit) {
    Icon(
        imageVector = vectorResource(Res.drawable.ic_option),
        contentDescription = stringResource(Res.string.option_description),
        modifier = Modifier.clickable { onHomeUiAction(HomeScreen.Event.OpenDropDownMenu) },
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun RoutineSettingsTooltip(
    anchorKey: Long,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    HomeBalloonTooltip(
        anchorKey = anchorKey,
        text = stringResource(Res.string.home_routine_settings_tooltip),
        alignTop = false,
        onDismiss = onDismiss,
        content = content,
    )
}

private const val STREAK_ROLL_MILLIS = 280
private const val STREAK_FADE_IN_MILLIS = 220
private const val STREAK_FADE_OUT_MILLIS = 180
private const val BADGE_POP_MILLIS = 320
private const val BADGE_START_SCALE = 0.6f
private const val EMOJI_POP_MILLIS = 300
private const val EMOJI_START_SCALE = 0.65f

private class HeaderMotionHistory<T>(
    var value: T,
)

/** 같은 표에서 연속 달성 일수가 증가했을 때만 true. 첫 표시와 표 전환은 재생하지 않는다. */
internal fun shouldAnimateStreakIncrease(
    previous: Pair<Long, Int>?,
    bandalartId: Long,
    streak: Int,
    enabled: Boolean,
): Boolean = enabled && previous != null && previous.first == bandalartId && streak > previous.second

/** 같은 표에서 미완료 -> 완료로 바뀐 순간에만 완료 배지 팝을 재생한다. */
internal fun shouldPlayCompleteBadgePop(
    previous: Pair<Long, Boolean>?,
    bandalartId: Long,
    isCompleted: Boolean,
    enabled: Boolean,
): Boolean = enabled && previous != null && previous.first == bandalartId && !previous.second && isCompleted

/** 같은 표에서 이모지가 다른 값으로 바뀐 순간에만 팝을 재생한다. */
internal fun shouldPlayEmojiPop(
    previous: Pair<Long, String?>?,
    bandalartId: Long,
    emoji: String?,
    enabled: Boolean,
): Boolean = enabled && previous != null && previous.first == bandalartId && previous.second != emoji && !emoji.isNullOrEmpty()

// @ComponentPreview
@Preview
@Composable
private fun HomeHeaderPreview() {
    BandalartTheme {
        HomeHeader(
            bandalartData = dummyBandalartData,
            isDropDownMenuOpened = false,
            cellData = dummyBandalartCellData,
            onHomeUiAction = {},
        )
    }
}
