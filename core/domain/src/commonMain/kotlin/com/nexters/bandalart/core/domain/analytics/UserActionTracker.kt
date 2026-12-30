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

package com.nexters.bandalart.core.domain.analytics

import com.nexters.bandalart.core.domain.template.BandalartTemplateId

/** 사용자가 앱에서 한 행동을 기록한다. */
fun interface UserActionTracker {
    fun track(action: UserAction)
}

object NoOpUserActionTracker : UserActionTracker {
    override fun track(action: UserAction) = Unit
}

/**
 * 기록하는 행동과 함께 보내는 값.
 *
 * 목표·메모처럼 사용자가 적은 내용이 섞이지 않도록 문자열 대신 정해진 종류만 받는다.
 */
sealed class UserAction(
    val name: String,
    val params: Map<String, String> = emptyMap(),
) {
    /** 표를 만들었다. [templateId]가 null이면 빈 표다. */
    data class CreateBandalart(
        val templateId: BandalartTemplateId?,
        val isRewarded: Boolean,
    ) : UserAction(
            name = "create_bandalart",
            params =
                mapOf(
                    "template" to (templateId?.storedValue ?: "blank"),
                    "slot" to if (isRewarded) "rewarded" else "free",
                ),
        )

    data class CompleteTask(
        val source: TaskSource,
    ) : UserAction("complete_task", mapOf("source" to source.value))

    /** 표를 더 만들려면 광고가 필요하다는 안내를 봤다. */
    data object ShowRewardedCreatePrompt : UserAction("rewarded_create_prompt")

    /** 안내에서 광고 보기를 골랐다. */
    data object StartRewardedCreateAd : UserAction("rewarded_create_start")

    data class FinishRewardedCreateAd(
        val result: AdResult,
    ) : UserAction("rewarded_create_result", mapOf("result" to result.value))

    /** 홈에서 공유 이미지의 비율을 고르는 시트를 열었다. */
    data object OpenShareSheet : UserAction("open_share_sheet")

    /** 이미지를 공유했다. 비율을 고르지 않는 화면에서는 [ratio]가 null이다. */
    data class ShareImage(
        val source: ImageSource,
        val ratio: ImageRatio? = null,
    ) : UserAction(
            name = "share_image",
            params =
                buildMap {
                    put("source", source.value)
                    ratio?.let { put("ratio", it.value) }
                },
        )

    data class SaveImage(
        val source: ImageSource,
    ) : UserAction("save_image", mapOf("source" to source.value))

    data class EnableReminder(
        val reminder: Reminder,
    ) : UserAction("enable_reminder", mapOf("reminder" to reminder.value))

    enum class TaskSource(
        val value: String,
    ) {
        TABLE("table"),
        CELL_SHEET("cell_sheet"),
    }

    enum class AdResult(
        val value: String,
    ) {
        REWARDED("rewarded"),
        DISMISSED("dismissed"),
        FAILED("failed"),
    }

    enum class ImageSource(
        val value: String,
    ) {
        HOME("home"),
        COMPLETE("complete"),
    }

    enum class ImageRatio(
        val value: String,
    ) {
        STORY("9:16"),
        PORTRAIT("4:5"),
        SQUARE("1:1"),
        WIDE("16:9"),
    }

    enum class Reminder(
        val value: String,
    ) {
        DEADLINE("deadline"),
        WEEKLY_REVIEW("weekly_review"),
    }
}
