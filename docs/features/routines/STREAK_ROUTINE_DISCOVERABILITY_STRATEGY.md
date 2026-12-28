# 스트릭 및 매일 반복(루틴) 목표 기능 인지 개선 전략

- 관련 이슈: #575 (후속: #574 인앱 리뷰 2단계 트리거 검토)
- 흡수 대상: #465 / PR #469 (루틴 발견성 개선)
- 기준 브랜치: `feat/streak-routine-discoverability` (`main`에서 분기)

## 배경과 가정

- 현재 앱은 연속 달성(스트릭)과 반다라트별 매일 초기화(`dailyResetEnabled`)를 지원한다.
- 그러나 홈 헤더(`HomeHeader.kt`)는 `completionStreak > 0`일 때만 스트릭을 표시하고, 루틴 설정은 `⋮` overflow 메뉴와 1회성 Balloon 안에 숨겨져 있어 첫 완료 전이나 일반 사용 흐름에서 기능을 인지하기 어렵다.
- **핵심 구조 결정**: `dailyResetEnabled`는 Room DB(`bandalarts` 테이블), Supabase 백업, 매일 초기화 로직 모두 **반다라트(표) 단위**다. 또한 마감일(`dueDate`)과는 상호 배타가 아니라 독립 속성(예: *100일 챌린지 + 매일 반복*)이다. 따라서 DB·백업 스키마 변경 없이 표 단위 루틴 구조를 유지하면서, 목표 생성·편집·완료 흐름 안에서 자연스럽게 발견(Show, don't tell)되도록 개선한다.

## 개선 범위 (4가지)

### 1. 습관형 템플릿에 `dailyResetEnabled = true` 기본 적용
- `BandalartTemplate`에 `dailyResetEnabled: Boolean = false` 필드를 추가한다.
- 매일 반복 성격이 명확한 4개 템플릿에 `dailyResetEnabled = true`를 기본 설정한다.
  - `DAILY_ROUTINE_V1` (데일리 루틴)
  - `WORKOUT_HABIT_V1` (운동 습관)
  - `READING_HABIT_V1` (독서 습관)
  - `HEALTHY_EATING_V1` (건강한 식습관)
- `CreateBandalartDto`와 `BandalartDao`(`createBandalartTree`, `applyTemplateToBandalart`)가 `dailyResetEnabled`와 `lastDailyResetDate`(오늘 날짜 anchor)를 함께 저장하도록 확장한다.
- 새 반다라트 만들기 시트(`BandalartListBottomSheet`)의 템플릿 카드에서 `dailyResetEnabled == true`인 템플릿에 `매일 반복` 배지를 표시한다.

### 2. 홈 헤더 스트릭 0일 은은한 배지 + 첫 완료 체감 스낵바
- `HomeHeader` 정보 줄에서 `completionStreak == 0`일 때도 숨기지 않고 은은한 텍스트 버튼(`오늘 첫 기록`)을 노출한다. 탭하면 기존과 동일하게 `OpenWeeklyReview`(주간 회고·히트맵 시트)를 연다.
- `completionStreak == 0` 상태에서 사용자가 태스크를 처음 완료하면(셀 편집 시트 또는 테이블 롱클릭), DataStore 1회성 플래그(`first_streak_guide_shown_v1`)를 확인해 1회만 상단 스낵바를 노출한다.
  - 문구(ko): `오늘 첫 기록! 내일도 하나 완료하면 연속 기록이 쌓여요`

### 3. 메인 목표 편집 시트 루틴 스위치 + 홈 헤더 상태 칩 (PR #469 흡수)
- **홈 헤더 상태 칩**: `bandalartData.dailyResetEnabled == true`일 때 진행률 줄 오른쪽(`달성 완료!` 배지 앞)에 `↻ 매일 반복` pill 칩을 노출한다. 탭하면 `OpenRoutineSettings`로 루틴 설정 바텀시트를 연다.
- **메인 목표 편집 시트(`BandalartBottomSheet`, `CellType.MAIN`)**: 메모 아래에 `루틴 설정` 섹션과 `매일 새로 시작하기` 스위치, 설명 문구를 배치한다.
  - 마감일(`dueDate`)과 독립된 속성이므로 스위치를 켜도 마감일을 비활성화하지 않는다.
  - 시트의 다른 필드와 동일하게 draft(`HomeScreen.Event.UpdateDailyResetDraft`)로 관리하고 `완료` 저장 시 값이 바뀐 경우에만 `setDailyResetEnabled`를 호출한다.

### 4. 루틴 표 최초 완료 1회성 스낵바
- `dailyResetEnabled == true`인 표에서 태스크를 처음 완료할 때 DataStore 1회성 플래그(`first_routine_completion_guide_shown_v1`)를 확인해 1회만 상단 스낵바를 노출한다.
  - 문구(ko): `오늘 완료! 내일 다시 체크할 수 있어요`
- **충돌 우선순위**: 첫 스트릭 안내와 루틴 첫 완료 안내가 같은 태스크 완료 순간에 동시에 조건을 만족하면, 첫 스트릭 안내를 우선 1개만 노출하고 루틴 안내는 플래그를 소비하지 않아 다음 루틴 태스크 완료 시 자연스럽게 노출한다.

## 스타일 기준 (`new-screen-style`)
- **글꼴**: `MaterialTheme.typography` 상속 (`labelSmall` / `titleSmall` / `bodySmall`, Pretendard).
- **색 역할**: 기본 텍스트 `onSurface`, 보조 텍스트 `onSurfaceVariant`, 루틴 배지/칩은 `primary`/`surfaceVariant`/`outlineVariant` 역할 사용(임의 HEX 금지).
- **간격**: 템플릿 카드 내부 `16dp/14dp`, 배지와 제목 간격 `6dp`, 메인 편집 시트 섹션 간격 `28dp`·제목-본문 `12dp`로 기존 기준선 유지.

## 성공 기준 및 검증
- DB schema, Supabase backup schema 변경 없음.
- 단위 테스트:
  - `BandalartTemplateCatalogTest`: 습관형 4개 템플릿 `dailyResetEnabled == true`, 나머지 `false` 검증(전 언어 동일).
  - `BandalartDaoTest` / `BandalartRepositoryTest`: 루틴 템플릿 생성 및 적용 시 `dailyResetEnabled == true`와 `lastDailyResetDate == today` 저장 검증.
  - `BandalartDataStoreTest` / `SettingsRepositoryTest`: 신규 1회성 안내 플래그 2종 저장·조회 검증.
  - `HomePresenterTest`: 메인 시트 루틴 스위치 draft/저장/미변경 시 미호출, 첫 스트릭 안내 1회성, 루틴 표 첫 완료 안내 1회성, 동시 충족 시 우선순위 검증.
- 정적 검사 및 멀티플랫폼 컴파일: `detekt`, `spotlessCheck`, `:androidApp:compileDebugKotlin`, `:composeApp:compileKotlinIosSimulatorArm64`, `:appsInTossApp:compileKotlinWasmJs`.
