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

package com.nexters.bandalart.core.domain.template

enum class BandalartTemplateId(
    val storedValue: String,
    val mainColor: String,
    val defaultDailyResetEnabled: Boolean = false,
) {
    JOB_PREPARATION_V1("job_preparation_v1", mainColor = "#E3C08D"),
    WORKOUT_HABIT_V1("workout_habit_v1", mainColor = "#3FF3FF", defaultDailyResetEnabled = true),
    STUDY_PLAN_V1("study_plan_v1", mainColor = "#FFB423"),
    MONEY_HABIT_V1("money_habit_v1", mainColor = "#FBFF3F"),
    TRAVEL_PLAN_V1("travel_plan_v1", mainColor = "#B8E3FF"),
    NEW_YEAR_GOALS_V1("new_year_goals_v1", mainColor = "#3FFFBA"),
    HEALTHY_EATING_V1("healthy_eating_v1", mainColor = "#93FF3F", defaultDailyResetEnabled = true),
    READING_HABIT_V1("reading_habit_v1", mainColor = "#D6C8FF", defaultDailyResetEnabled = true),
    HOME_ORGANIZING_V1("home_organizing_v1", mainColor = "#FF9DF5"),
    DAILY_ROUTINE_V1("daily_routine_v1", mainColor = "#FFB3B3", defaultDailyResetEnabled = true),
    ;

    companion object {
        fun fromStoredValue(value: String?): BandalartTemplateId? = entries.firstOrNull { it.storedValue == value }
    }
}

enum class BandalartTemplateLanguage(
    val languageTag: String,
    val maxCellTitleLength: Int,
) {
    KOREAN("ko", 15),
    ENGLISH("en", 24),
    JAPANESE("ja", 15),
    CHINESE_TRADITIONAL("zh-Hant", 15),
    CHINESE_SIMPLIFIED("zh-Hans", 15),
    SPANISH("es", 24),
    GERMAN("de", 24),
    FRENCH("fr", 24),
    ;

    companion object {
        fun fromLanguageTag(tag: String?): BandalartTemplateLanguage =
            entries.firstOrNull { it.languageTag.equals(tag, ignoreCase = true) } ?: ENGLISH
    }
}

data class BandalartTemplate(
    val id: BandalartTemplateId,
    val title: String,
    val summary: String,
    val profileEmoji: String,
    val subGoals: List<BandalartTemplateSubGoal>,
    val dailyResetEnabled: Boolean = id.defaultDailyResetEnabled,
)

data class BandalartTemplateSubGoal(
    val title: String,
    val tasks: List<String>,
)

object BandalartTemplateCatalog {
    val templates: List<BandalartTemplate> = koreanTemplates

    fun templates(language: BandalartTemplateLanguage): List<BandalartTemplate> =
        when (language) {
            BandalartTemplateLanguage.KOREAN -> templates
            BandalartTemplateLanguage.ENGLISH -> englishTemplates
            BandalartTemplateLanguage.JAPANESE -> japaneseTemplates
            BandalartTemplateLanguage.CHINESE_TRADITIONAL -> traditionalChineseTemplates
            BandalartTemplateLanguage.CHINESE_SIMPLIFIED -> simplifiedChineseTemplates
            BandalartTemplateLanguage.SPANISH -> spanishTemplates
            BandalartTemplateLanguage.GERMAN -> germanTemplates
            BandalartTemplateLanguage.FRENCH -> frenchTemplates
        }

    fun find(
        id: BandalartTemplateId,
        language: BandalartTemplateLanguage = BandalartTemplateLanguage.KOREAN,
    ): BandalartTemplate = templates(language).first { it.id == id }
}

private val koreanTemplates: List<BandalartTemplate> =
    listOf(
        BandalartTemplate(
            id = BandalartTemplateId.NEW_YEAR_GOALS_V1,
            title = "새해 목표",
            summary = "건강·도전·관계·기록 골고루",
            profileEmoji = "🎯",
            subGoals =
                listOf(
                    subGoal("건강", "건강검진 받기", "치과 검진 받기", "나쁜 습관 하나 끊기"),
                    subGoal("도전", "버킷리스트 쓰기", "버킷리스트 하나 이루기", "새 취미 시작하기", "안 해본 일 해보기", "혼자 여행 가보기"),
                    subGoal("관계", "가족에게 연락하기", "친구와 약속 잡기", "고마운 마음 전하기", "손편지 한 통 쓰기"),
                    subGoal("기록", "올해의 단어 정하기", "매달 사진 남기기", "연말에 돌아보기", "1년 뒤 나에게 편지 쓰기"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.JOB_PREPARATION_V1,
            title = "취업 준비",
            summary = "지원 준비부터 면접까지",
            profileEmoji = "💼",
            subGoals =
                listOf(
                    subGoal("지원 전략", "희망 직무 정하기", "기업 목록 만들기", "지원 일정 정리하기"),
                    subGoal("서류 준비", "이력서 업데이트", "자기소개서 초안", "포트폴리오 점검"),
                    subGoal("실력 준비", "핵심 역량 공부", "예상 과제 연습", "경험 사례 정리"),
                    subGoal("면접 준비", "예상 질문 답변", "모의 면접", "회사별 질문 준비"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.WORKOUT_HABIT_V1,
            title = "운동 습관",
            summary = "운동·회복·기록을 꾸준하게",
            profileEmoji = "💪",
            subGoals =
                listOf(
                    subGoal("운동 계획", "주간 횟수 정하기", "운동 시간 확보", "운동복 미리 준비"),
                    subGoal("근력 운동", "하체 운동", "상체 운동", "코어 운동"),
                    subGoal("유산소", "걷기 또는 달리기", "심박수 기록", "주간 거리 확인"),
                    subGoal("회복 습관", "스트레칭", "수면 시간 지키기", "몸 상태 기록"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.STUDY_PLAN_V1,
            title = "공부 계획",
            summary = "목표부터 복습·실전까지",
            profileEmoji = "📚",
            subGoals =
                listOf(
                    subGoal("목표 설계", "시험일 확인", "학습 범위 나누기", "주간 목표 정하기"),
                    subGoal("개념 학습", "교재 1회독", "핵심 개념 정리", "모르는 내용 표시"),
                    subGoal("복습", "오답 노트", "주간 복습", "암기 내용 점검"),
                    subGoal("실전 연습", "기출 문제 풀기", "시간 재고 풀기", "약점 보완"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.MONEY_HABIT_V1,
            title = "재테크 습관",
            summary = "예산·저축·투자를 한눈에",
            profileEmoji = "💰",
            subGoals =
                listOf(
                    subGoal("예산 관리", "월 예산 정하기", "고정비 확인", "주간 지출 기록"),
                    subGoal("저축", "저축 목표 정하기", "자동 이체 설정", "비상금 만들기"),
                    subGoal("투자 공부", "투자 원칙 정리", "관심 자산 공부", "위험 수준 점검"),
                    subGoal("정기 점검", "월말 결산", "자산 현황 기록", "다음 달 계획 수정"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.TRAVEL_PLAN_V1,
            title = "여행 준비",
            summary = "일정·예약·짐·현지 준비",
            profileEmoji = "🧳",
            subGoals =
                listOf(
                    subGoal("일정 짜기", "여행 기간 정하기", "가고 싶은 곳 저장", "동선 정리"),
                    subGoal("예약", "교통편 예약", "숙소 예약", "입장권 확인"),
                    subGoal("짐 챙기기", "필수 서류", "의류와 세면도구", "충전기와 어댑터"),
                    subGoal("현지 준비", "예산과 환전", "교통 방법 확인", "비상 연락처 저장"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HEALTHY_EATING_V1,
            title = "건강한 식습관",
            summary = "식단·장보기·수분·기록",
            profileEmoji = "🥗",
            subGoals =
                listOf(
                    subGoal("식단 계획", "주간 식단 짜기", "끼니 시간 정하기", "외식 횟수 정하기"),
                    subGoal("장보기와 요리", "장보기 목록 쓰기", "채소 반찬 만들기", "도시락 준비"),
                    subGoal("줄이기", "단 음료 줄이기", "야식 줄이기", "배달 음식 줄이기"),
                    subGoal("꾸준한 관리", "물 자주 마시기", "먹은 음식 기록", "주간 식습관 점검"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.READING_HABIT_V1,
            title = "독서 습관",
            summary = "고르기부터 기록·나눔까지",
            profileEmoji = "📖",
            subGoals =
                listOf(
                    subGoal("책 고르기", "읽고 싶은 책 목록", "이달의 책 정하기", "도서관 방문하기"),
                    subGoal("읽는 시간", "하루 20분 읽기", "자기 전 읽기", "이동 중 읽기"),
                    subGoal("기록", "좋은 문장 적기", "한 줄 감상 쓰기", "완독 목록 채우기"),
                    subGoal("나눔", "책 추천하기", "독서 모임 참여", "감상 이야기하기"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.HOME_ORGANIZING_V1,
            title = "집 정리",
            summary = "비우기·수납·청소·유지",
            profileEmoji = "🧹",
            subGoals =
                listOf(
                    subGoal("비우기", "안 입는 옷 비우기", "유통기한 확인하기", "중고로 팔기"),
                    subGoal("수납", "물건 자리 정하기", "서랍 한 칸씩 정리", "이름표 붙이기"),
                    subGoal("청소", "욕실 청소", "냉장고 청소", "창틀 닦기"),
                    subGoal("유지하기", "하루 10분 치우기", "하나 사면 하나 비우기", "계절마다 점검"),
                ),
        ),
        BandalartTemplate(
            id = BandalartTemplateId.DAILY_ROUTINE_V1,
            title = "하루 루틴",
            summary = "아침부터 저녁까지 규칙적으로",
            profileEmoji = "⏰",
            subGoals =
                listOf(
                    subGoal("아침", "같은 시간에 일어나기", "이불 정리", "오늘 할 일 정하기"),
                    subGoal("낮", "중요한 일 먼저 하기", "점심 후 산책", "중간에 쉬어 가기"),
                    subGoal("저녁", "설거지 바로 하기", "내일 준비하기", "하루 돌아보기"),
                    subGoal("잠", "자기 전 폰 멀리하기", "침실 어둡게 하기", "따뜻한 물로 씻기"),
                ),
        ),
    )

internal fun subGoal(
    title: String,
    vararg tasks: String,
): BandalartTemplateSubGoal =
    BandalartTemplateSubGoal(
        title = title,
        tasks = tasks.toList(),
    )
