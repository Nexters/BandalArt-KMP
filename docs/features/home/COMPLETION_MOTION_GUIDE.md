# 완료 효과와 달성률 애니메이션 가이드

홈에서 목표를 완료할 때 나오는 애니메이션의 구현 방식과, 다른 화면에 비슷한 효과를 넣을 때 지킬 규칙을 정리한다.
외부 라이브러리 없이 Compose의 `Animatable`과 그리기 API만 쓰며, Android와 iOS가 `commonMain` 코드를 공유한다.

## 효과와 코드 위치

| 효과 | 동작 | 코드 |
| --- | --- | --- |
| 태스크 셀 채움 | 누른 자리에서 테마색이 퍼진 뒤 완료색으로 가라앉는다 | `CompletionMotion.kt`의 `drawTaskCompletion` |
| 메인·서브 셀 채움 | 글자가 묻히지 않도록 배경색만 서서히 바뀐다 | `drawSubCompletion` |
| 체크 표시 | 원이 튀어나온 뒤 체크 획이 그려진다 | `CompletionCheck` |
| 묶음 완료 물결 | 서브 목표가 완료되면 가까운 셀부터 최대 8% 커졌다 돌아온다 | `groupWaveScale`, `BandalartCellGrid.kt` |
| 헤더 달성률 | 숫자와 막대가 함께 움직이고, 오를 때만 막대가 잠깐 두꺼워진다 | `CompletionRatioProgressBar.kt` |

`CompletionMotion.kt`는 `feature/home/.../ui/bandalart/`, `CompletionRatioProgressBar.kt`는 `feature/home/.../ui/`에 있다.

## 시간표

완료로 바뀐 순간을 0ms로 본다. 값은 각 파일 위쪽 상수가 기준이다.

| 구간(ms) | 동작 | 곡선 |
| --- | --- | --- |
| 0~300 | 태스크 셀에 테마색이 퍼짐 | `EaseOutCubic` |
| 260~520 | 완료색으로 가라앉음, 체크 원이 튀어나옴 | 선형, `EaseOutBack` |
| 340~560 | 체크 획이 그려짐 | 선형 |
| 150~750 | 달성률 숫자와 막대가 움직임 | `LinearOutSlowInEasing` |
| 150~350~750 | 막대가 1.6배로 두꺼워졌다 돌아옴 | `tween` 기본값 |
| 300~780 | 물결. 서브 목표 셀에서 한 칸 멀어질 때마다 60ms 늦게 시작 | 사인 |

## 동작 방식

### 경과 시간 하나로 그린다

`rememberCompletionElapsed`는 `Animatable` 하나를 0에서 전체 길이까지 선형으로 움직인다.
채움, 체크, 물결은 각각 `phase(경과, 시작, 길이)`로 자기 구간의 0~1 값을 구한다.
효과마다 애니메이션을 따로 두지 않아 순서가 어긋나지 않고, 상수만 고쳐 타이밍을 바꿀 수 있다.

### 완료되는 순간에만 재생한다

- 직전 완료 여부를 `CompletionHistory`에 두고 미완료에서 완료로 바뀔 때만 0부터 시작한다.
- 첫 표시, 다른 셀로 바뀔 때, 완료 취소에는 끝난 상태로 바로 그린다.
- 전환을 `LaunchedEffect`가 아닌 컴포지션에서 판단한다. effect는 한 프레임 늦어 완료색이 먼저 번쩍인다.
- 완료하면 안내 툴팁이 다른 셀로 옮겨가 `BandalartCell`의 분기가 바뀐다. 효과 상태는 분기 밖에 둬야 도중에 초기화되지 않는다.

### 그리기 단계에서만 값을 읽는다

경과 시간은 `Float`가 아닌 `() -> Float`로 넘기고 `drawBehind`, `drawWithCache`, `graphicsLayer` 안에서 읽는다.
매 프레임 다시 그리기만 하고 셀 전체를 recomposition하지 않는다.
숫자 글자는 `derivedStateOf`로 정수가 바뀔 때만 갱신한다.

### 표 전체 완료와 이미지 저장

표를 모두 채우면 곧바로 완료 화면용 이미지를 찍는다. 효과 도중 모습이 찍히지 않도록 `BandalartChart`가 이때 셀 효과를 끈다.

### 접근성

- `isReduceMotionEnabled()`가 true면 모든 효과를 건너뛰고 최종 상태를 보여준다. Android는 애니메이션 배율 0, iOS는 동작 줄이기를 확인한다.
- 달성률이 올라가는 동안에도 스크린 리더에는 최종 값만 전달한다.

## 다른 곳에 넣을 때

1. 사용자가 방금 한 행동의 결과일 때만 재생한다. 화면을 열거나 목록을 스크롤할 때 재생하면 산만하고 의미가 흐려진다.
2. 켜짐·꺼짐이 바뀌는 순간의 효과는 `rememberCompletionElapsed`와 `phase` 구조를, 값이 오르내리는 효과는 `CompletionRatioMotion` 구조를 따른다.
3. 애니메이션 값은 람다로 넘겨 그리기 단계에서 읽는다.
4. 동작 줄이기에서 최종 상태가 바로 보이는지 확인한다.
5. 그 화면을 이미지로 저장하거나 공유한다면 효과 도중 모습이 찍히지 않게 한다.
6. 재생 조건은 순수 함수로 분리해 테스트한다. 예: `shouldPlayCompletion`, `isRatioIncreased`.

지금 함수는 모두 `feature:home`의 `internal`이다. 다른 모듈에서 실제로 필요해질 때 공용 모듈로 옮긴다.

## 검증

- 단위 테스트: `CompletionMotionTest`가 재생 조건, 물결 순서와 원래 크기 복귀, 막대 강조 조건을 확인한다.
- 실제 기기: 태스크 하나 완료, 서브 목표 묶음 완료, 완료 취소, 표 전환, 동작 줄이기를 확인한다.
- 햅틱은 별도 기능이다. [태스크 셀 햅틱 완료](TASK_CELL_HAPTIC_COMPLETION_STRATEGY.md)를 참고한다.
