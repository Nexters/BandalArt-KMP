# Haze 2 기반 Liquid Glass 이전 전략

- 작성일: 2026-12-29
- 선행 문서: [hig-adaptive 기반 Liquid Glass 적용 전략](HIG_ADAPTIVE_LIQUID_GLASS_STRATEGY.md)
- 대상 라이브러리: `dev.chrisbanes.haze` `2.3.0` (`haze`, `haze-glass`, 선택적 `haze-glass-material3`)
- 유지 라이브러리: `zone.ien.hig` `27.3.0` (`hig`, `hig-adaptive`) — 비-글래스 Cupertino 위젯 전용

> 표기: **[소스]** Maven Central 메타데이터·Haze 2.3.0 소스/문서 확인, **[코드]** 현재 저장소 감사 결과, **[미확인]** 시뮬레이터·기기 실행 후 확인 필요.

## 결정

| 항목 | 결정 |
|---|---|
| 역할 분리 | **유리 효과 렌더링은 Haze 2 (`haze-glass` 2.3.0)**로 일원화하고, **비-글래스 Cupertino 위젯**(`AdaptiveTheme`, `AdaptiveSwitch`/`CupertinoSwitch`, `AdaptiveCircularProgressIndicator`, `CupertinoTimePicker`, `Accessibility.isReduceTransparencyEnabled`, `CupertinoColors.systemRed`)은 **`compose-hig`를 유지**한다 |
| 적용 플랫폼 | **iOS(Cupertino) 전용** 유지. Android는 기존 Material3 화면과 **변화 없음**을 합격 기준으로 한다 |
| 의존성 호환 | **[소스]** Haze `2.3.0`은 CMP `1.13.0`·Kotlin `2.4.21` 기반이며 `iosArm64`·`iosSimulatorArm64`를 모두 배포한다. 프로젝트(Kotlin `2.5.0`, CMP `1.13.0`, `minSdk` 29, `compileSdk` 37.2)와 추가 SDK 상향 없이 호환된다 |
| `com.kyant.backdrop` 제거 | 이전 완료 시 `com.kyant.backdrop` 직접 import와 `LayerBackdrop`·`rememberCombinedBackdrop` 이중 기록을 모두 제거하고 `HazeState` 단일 기록으로 통일한다 |
| `com.kyant.capsule` 정리 | `BandalartSheetGlass.kt`, `BandalartDialogSurface.kt`의 `ContinuousRoundedRectangle`(3곳)은 Haze 2의 `ContinuousRoundedCornerShape`로 교체한다. `compose-hig`가 전이 의존성으로 `zone.ien.capsule`을 유지하므로 `KmpAndroidPlugin.kt`의 테스트 JVM 21 설정은 그대로 둔다 |
| "리퀴드 글래스" 토글·접근성 | **[소스]** iOS(Skiko 풀 렌더러)에서 `GlassAccessibilitySettings(reduceTransparency = true)`는 불투명 면이 아니라 **강한 블러**를 그린다. 따라서 앱 설정 토글 OFF 또는 시스템 "투명도 줄이기" ON일 때는 `Modifier.hazeGlass`를 적용하지 않고 기존 불투명 면/버튼으로 분기한다 |
| 인앱 다크/라이트 테마 대응 | **[소스]** `GlassStyle.regular`는 `MaterialTheme`이 아니라 호스트 시스템 테마(`LocalSystemTheme`)를 읽는다. 앱 설정 `ThemeMode`(라이트/다크/시스템)가 시스템과 다를 때도 일관된 유리 재질이 나오도록 `CupertinoTheme.colorScheme.isDark` 기반 명시적 라이트/다크 `GlassStyle`을 `core/ui`에서 제공한다 |
| 창 경계(시트·다이얼로그·메뉴) 샘플링 | `HazeInput.Sources(hazeState)`를 사용한다. `HazeSourceSelection.Behind`와 `zIndex`(`home = 0f`, `sheet = 1f`)로 "홈 + 시트" 합성 배경을 단일 `HazeState`로 처리한다 |
| 작업 실행 방식 | `gemini-4-agents-guide` 원칙에 따라 메인(Neon)이 단계별 계획·검증(Pass/Revise)을 담당하고, 모듈별 독립 파일 수정은 범위와 검증 명령이 고정된 Hydrogen 워커로 위임한다 |

## 배경과 동기

- 현재 Liquid Glass는 `compose-hig` 내부의 `com.kyant.backdrop`(`LayerBackdrop` + `drawBackdrop(blur, lens)`)과 `CupertinoLiquidButton`/`CupertinoLiquidIconButton`으로 구현되어 있다.
- Haze 2(`2.3.0`)의 `haze-glass` 모듈은 iOS 27 Liquid Glass에서 영감을 받은 굴절(`RefractionProfile.Edge`), 가장자리 하이라이트(`rimHighlight`), 외곽선(`edgeOutline`), 연속 곡률(`ContinuousRoundedCornerShape`), 터치 반응(`pressed { scale(...) }`·포인터 추종 광원), 인접 유리 병합(`hazeGlassContainer`)을 Compose Multiplatform 네이티브로 제공한다.
- 기존 `compose-hig`의 비-글래스 위젯(`CupertinoSwitch`, `CupertinoTimePicker`, `AdaptiveCircularProgressIndicator`, `AdaptiveTheme`)은 Haze 2가 제공하지 않으므로 유지하되, 유리 표면과 유리 버튼·메뉴만 Haze 2로 이전해 시각 품질과 유지보수성을 높인다.

## 현재 사용처 감사 및 이전 매핑

### 1. 유리 표면 (Surface)

| 분류 | 현재 구현 (`[코드]`) | Haze 2 이전 방식 | 비고 |
|---|---|---|---|
| 공통 유리 재질 | `core/ui/.../BandalartGlassMaterial.kt` (`bandalartGlassSurface`, `dimAndSaturateFilter`, `rememberBandalartMenuBackdrop`) | `core/ui/.../BandalartGlassMaterial.kt`를 Haze 2 `GlassStyle` + `Modifier.bandalartGlassSurface(hazeState, shape, ...)`로 재작성 | UIKit 광고 배너 빈 자리 처리는 `GlassStyle { backgroundColor(bandalartFullHeightSheetColor()) }`로 대체 |
| 바텀 시트 (6곳) | `BandalartSheetGlass.kt` (`LocalSheetBackdrop`, `LocalSheetLayer`, `ContinuousRoundedRectangle`) | `LocalHomeHazeState` 단일 `CompositionLocal` 사용. 중간 높이(<85%)는 `hazeGlass(Sources(state, selection = homeOnly))` + `hazeSource(state, zIndex = 1f)`. 최대 높이(>=85%)는 기존 불투명 면 + `hazeSource(state, zIndex = 1f)` | `FloatingSheetShape`, `FullHeightSheetShape`를 `ContinuousRoundedCornerShape`로 교체. 6개 시트 호출부 시그니처는 유지 |
| 알림 다이얼로그 (4곳) | `BandalartDialogSurface.kt` (`LocalDialogBackdrop`, `rememberCombinedBackdrop(glassBackdrop, sheetLayer)`) | `LocalHomeHazeState`에서 `HazeInput.Sources(state)`로 샘플링 (`zIndex` 0f 홈 + 열려 있는 1f 시트 자동 합성) | `GlassDialogShape = ContinuousRoundedCornerShape(34.dp)`. `NetworkErrorAlertDialog`·`ServerErrorAlertDialog`는 기존처럼 Material `White` 유지 |
| 홈 드롭다운 메뉴 | `BandalartDropDownMenu.kt` (`CupertinoDropdownMenu` + `rememberBandalartMenuBackdrop`) | iOS 전용 Haze 2 `Popup` + `Modifier.bandalartGlassSurface(hazeState, MenuShape)` 메뉴로 교체 | `CupertinoDropdownMenu`를 유지하면 `Home.kt`에 `LayerBackdrop`과 `HazeState`를 동시에 기록해야 해 비용이 2배가 되므로 함께 이전한다 |

### 2. 유리 인터랙티브 버튼·컨트롤

`core/ui`에 공통 유리 버튼 래퍼(`BandalartGlassButton`, `BandalartGlassIconButton`)를 두고, iOS에서 `isBandalartGlassEnabled()`가 true면 `Modifier.hazeGlass(..., interactionSource)` + `pressed { scale(...) }`를, false면 불투명 Cupertino/Surface 폴백을, Android는 기존 Material/`Box`를 그대로 그리도록 구성한다.

| 모듈 | 파일 | 대상 컨트롤 (`[코드]`) | Haze 2 배경 소스 | 스타일 |
|---|---|---|---|---|
| `feature/home` | `HomeTopBar.kt` | 설정 아이콘 버튼, 목록/추가 버튼 | `homeHazeState` (`zIndex = 0f` 뒤 샘플링) | 표준 유리 + `hazeGlassContainer` 검토 |
| `feature/home` | `HomeShareButton.kt` | 홈 공유 버튼 | `homeHazeState` | 표준 유리 + press scale |
| `feature/home` | `BottomSheetTopBar.kt` | 시트 닫기 아이콘 버튼 | 시트 내부(자기 기록 방지용 `HazeInput.Content` 또는 틴트 유리) | 표준 유리 (48dp 원형) |
| `feature/home` | `BottomSheetButton.kt` | `BottomSheetDeleteButton`, `BottomSheetCompleteButton` | 시트 내부 | Delete: 표준 유리 / Complete: Primary 강조 유리 |
| `feature/home` | `RoutineSettingsBottomSheet.kt` | 닫기(`AdaptiveIconButton`), 지금 초기화(`AdaptiveButton`) | 시트 내부 | 닫기: 표준 / 초기화: Primary 강조 유리 |
| `feature/home` | `BandalartListBottomSheet.kt` | 뒤로/닫기(`AdaptiveIconButton`), 추가(`AdaptiveButton`), 템플릿 요청(`AdaptiveTextButton`) | 시트 내부 | 표준 유리 / 텍스트 버튼은 기존 유지 검토 |
| `feature/home` | `SettingsBottomSheet.kt`, `WeeklyReviewBottomSheet.kt` | 닫기(`AdaptiveIconButton`) | 시트 내부 | 표준 유리 |
| `feature/home` | 다이얼로그 4곳 (`AdTrackingGuide`, `BandalartDelete`, `BandalartAction`, `ResetCompletions`) | 확인/취소/삭제(`AdaptiveButton`) | 다이얼로그 내부 | 회색 표준 유리 (삭제·초기화 글자색 `CupertinoColors.systemRed` 유지) |
| `core/ui` | `NetworkErrorAlertDialog.kt`, `ServerErrorAlertDialog.kt` | 다시 시도(`AdaptiveButton`) | 불투명 다이얼로그 위 | 강조 유리(`Gray900`) 또는 기존 유지 |
| `feature/complete` | `CompleteTopBar.kt` | 뒤로 가기 아이콘 버튼 | 완료 화면 로컬 `HazeState` (`hazeSource`) | 표준 유리 (48dp 원형) |
| `feature/backup` | `CloudBackupScreenUi.kt` | 뒤로(`AdaptiveIconButton`), 백업 생성(`AdaptiveButton`), 복원(`CupertinoLiquidButton`), 새로 시작(`AdaptiveTextButton`) | 백업 화면 로컬 `HazeState` (`hazeSource`) | 생성: Primary 강조 유리 / 복원·뒤로: 표준 유리 |

### 3. 유지하는 비-글래스 `compose-hig` 사용처

- `core/designsystem/.../Theme.kt`: `AdaptiveTheme`, `CupertinoThemeSpec`, `MaterialThemeSpec`, `LocalCupertinoReduceTransparency`
- 플랫폼·접근성 판별: `currentTheme == Theme.Cupertino`, `AdaptiveWidget`, `CupertinoTheme.colorScheme.isDark`, `Accessibility.isReduceTransparencyEnabled`
- 색상: `CupertinoColors.systemRed`
- 위젯: `AdaptiveSwitch` (`SettingsBottomSheet`, `RoutineSettingsBottomSheet`), `CupertinoSwitch` (`BandalartBottomSheet`), `AdaptiveCircularProgressIndicator` (`CloudBackupScreenUi`), `CupertinoTimePicker` (`DeadlineReminderTimePicker.ios.kt`)

## 핵심 기술 설계

### 1. 단일 `HazeState`와 `zIndex` 계층

```text
HomeContent (Modifier.hazeSource(homeHazeState, zIndex = 0f, key = "home"))
 ├── HomeTopBar / HomeShareButton / BandalartDropDownMenu
 │     └── HazeInput.Sources(homeHazeState)  -> 홈 콘텐츠만 샘플링
 ├── BandalartSheetContent (ModalBottomSheet)
 │     ├── 표면: HazeInput.Sources(homeHazeState, selection = HomeOnlySelection)  // zIndex < 1f
 │     └── 기록: Modifier.hazeSource(homeHazeState, zIndex = 1f, key = "sheet")
 └── BandalartDialogSurface (Dialog)
       └── 표면: HazeInput.Sources(homeHazeState)  // 시트 열림 시 홈(0f)+시트(1f) 자동 합성
```

- `HomeOnlySelection`은 `HazeSourceSelection.Behind.where { it.zIndex < 1f }`를 최상위 `val`로 고정해 매 컴포지션마다 람다 인스턴스가 바뀌지 않도록 한다(**[소스]** `where`는 람다 동일성으로 비교).
- 시트가 닫히면 `BandalartSheetContent`가 컴포지션에서 제거되므로 `sheet` 소스가 자동으로 빠져, 기존 `if (state.bottomSheet != null)` 분기나 `rememberCombinedBackdrop`이 필요 없다.
- 휴대폰 가로 홈(`ShortWideHomeContent`)은 기존과 동일하게 `hazeSource`를 걸지 않거나 별도 검증 후 적용 여부를 결정한다.
- 시트·다이얼로그 내부 버튼이 자기 자신을 포함하는 `hazeSource`를 샘플링하지 않도록 `HazeSourceSelection.Behind` 규칙과 소스 배치를 엄격히 분리한다.

### 2. 인앱 테마(`ThemeMode`)와 유리 재질

- `GlassStyle.regular`는 호스트 시스템 테마를 읽으므로, 사용자가 앱 설정에서 시스템과 반대 테마를 고른 경우 라이트/다크가 어긋날 수 있다.
- `core/ui`의 `rememberBandalartGlassStyle(isDark: Boolean, ...)`에서 `GlassStyle.regular`를 기반으로 `isDark`에 따른 `backgroundColor`, `tint`, `edgeOutline`, `rimHighlight`, `specularIntensity`, `edgeShadow`, `ambientResponse`를 명시적으로 지정한다.
- UIKit 광고 배너 영역의 투명 빈 자리는 `backgroundColor(bandalartFullHeightSheetColor())`로 채워 뒤 배너가 굴절 면 너머로 비치지 않게 한다.

### 3. "리퀴드 글래스" 설정 토글 및 접근성

- `isBandalartGlassEnabled()` 판별 기준은 그대로 유지한다:
  `currentTheme == Theme.Cupertino && !(LocalCupertinoReduceTransparency.current ?: Accessibility.isReduceTransparencyEnabled)`
- `isBandalartGlassEnabled() == false`일 때는 `Modifier.hazeGlass`를 적용하지 않고 불투명 면/버튼을 그린다(Haze 2의 `reduceTransparency = true`에 의존하지 않음).

## 단계별 실행 계획

각 단계는 독립 검증 가능하도록 나누며, PR 단위도 단계에 맞춰 분리한다.

| 단계 | 목표 | 주요 수정 대상 | 담당(가이드 기준) | 완료 검증 |
|---|---|---|---|---|
| **1단계: 의존성 및 `core/ui` 유리 기반 구축** | Haze `2.3.0` 카탈로그 추가, `BandalartGlassMaterial`·`BandalartSheetGlass`·`BandalartDialogSurface` 및 공통 유리 버튼 래퍼(`BandalartGlassButton`/`IconButton`) 구현 | `gradle/libs.versions.toml`, `core/ui/build.gradle.kts`, `core/ui/.../BandalartGlassMaterial.kt`, `BandalartSheetGlass.kt`, `BandalartDialogSurface.kt`, `BandalartGlassButton.kt`(신규) | Neon 설계 + Hydrogen 워커 | `:core:ui:compileKotlinMetadata`, `:core:ui:testAndroidHostTest`, `ktlintCheck`/`detekt` |
| **2단계: 홈 화면·드롭다운 메뉴 이전** | `Home.kt`에서 `LayerBackdrop`/`rememberCombinedBackdrop` 제거 → `HazeState` 단일화, `HomeTopBar`·`HomeShareButton`·`BandalartDropDownMenu` Haze 2 이전 (`HomeTopBar` `hazeGlassContainer` 적용 검토) | `feature/home/build.gradle.kts`, `Home.kt`, `HomeTopBar.kt`, `HomeShareButton.kt`, `BandalartDropDownMenu.kt` | Hydrogen 워커 | `:feature:home:testAndroidHostTest`, iOS 시뮬레이터 홈(라이트/다크/세로/가로/공유 이미지 캡처 미포함) 확인 |
| **3단계: 시트·다이얼로그 내부 버튼 이전** | 시트 5종(`BottomSheetTopBar`, `BottomSheetButton`, `RoutineSettings`, `BandalartList`, `Settings`, `WeeklyReview`)과 다이얼로그 6종의 `CupertinoLiquid*`/`AdaptiveButton` 유리 경로를 `BandalartGlassButton`/`IconButton`으로 통일 | `feature/home/.../ui/bandalart/*`, `SettingsBottomSheet.kt`, `WeeklyReviewBottomSheet.kt`, `core/ui/.../NetworkErrorAlertDialog.kt`, `ServerErrorAlertDialog.kt` | Hydrogen 워커 (파일 그룹 분할) | `:feature:home:testAndroidHostTest`, iOS 시뮬레이터 시트(중간/최대 높이) + 시트 위 다이얼로그 합성 배경 확인 |
| **4단계: 완료·클라우드 백업 화면 이전** | `feature/complete`와 `feature/backup`에 로컬 `HazeState` 도입 및 버튼 이전 | `feature/complete/build.gradle.kts`, `CompleteTopBar.kt`, `feature/backup/build.gradle.kts`, `CloudBackupScreenUi.kt` | Hydrogen 워커 (병렬) | `:feature:complete:testAndroidHostTest`, `:feature:backup:testAndroidHostTest`, iOS 시뮬레이터 화면 확인 |
| **5단계: 정리 및 전체 검증** | `com.kyant.backdrop` / `com.kyant.capsule` 잔여 import 0건 확인, 불필요해진 코드 정리, Android/iOS 전 화면·릴리즈 크기·성능 검증 | 잔여 정리 파일, `docs/` 결과 기록 갱신 | Neon 최종 검증 | `./gradlew check` / `allTests`, Android debug·release 빌드 및 홈 회귀 확인, iOS 시뮬레이터(iPhone/iPad, 라이트·다크·토글 OFF·접근성 투명도 줄이기) 확인 |

## 확인이 필요한 가정과 리스크

1. **Cross-window 재캡처 성능 (`[소스]`)**: Haze 2 문서상 `Dialog`/`ModalBottomSheet`에서 `HazeInput.Sources`를 쓰면 앱 내 스냅샷 상태가 변할 때마다 프레임당 1회 재캡처가 일어난다. 시트·다이얼로그 열림 중 스크롤/애니메이션 프레임 드롭 여부를 2~3단계에서 iOS 시뮬레이터/실기기로 확인해야 한다 **`[미확인]`**.
2. **인앱 테마 오버라이드 시각 일치**: `GlassStyle.regular`의 내부 다크/라이트 톤 커브는 호스트 `LocalSystemTheme`을 따른다. 시스템=라이트 + 앱=다크(및 반대) 조합에서 `GlassStyle` 명시 오버라이드만으로 충분한지, `iosMain`에서 `LocalSystemTheme` 보조가 필요한지 2단계에서 실물로 확인한다 **`[미확인]`**.
3. **Android APK 크기 변화**: `haze` + `haze-glass`가 `commonMain`에 들어가므로 1~2단계 이후 `:androidApp:assembleRelease` R8 크기 증가량을 측정해 기록한다(Android 코드 경로에서 `hazeGlass`를 호출하지 않더라도 분기 조건에 따라 R8 제거 여부가 달라질 수 있음) **`[미확인]`**.
4. **공유 이미지 캡처 제외**: `Home.kt`의 `homeGraphicsLayer`, `Complete`의 `completeGraphicsLayer`에 `hazeGlass` 컨트롤이 섞이지 않는지 2·4단계에서 확인한다 **`[미확인]`**.
5. **드롭다운 메뉴 제스처·포커스**: `CupertinoDropdownMenu`를 Haze 2 `Popup`으로 바꿀 때 바깥 탭 닫기, 위치 정렬(오른쪽/아래 여백), iPad 팝오버 위치를 기존과 동일하게 맞춰야 한다 **`[미확인]`**.

## 검증 체크리스트

- [x] **Android 빌드·테스트 통과**: `:androidApp:assembleDebug`, `:core:ui`/`:feature:home`/`:feature:complete`/`:feature:backup` 단위 테스트 및 `detekt` 통과.
- [x] **iOS 실기기 유리 표시 (`iPhone 13 mini`)**: 홈 상단 바·공유 버튼·드롭다운 메뉴·중간/최대 높이 시트·시트 위 다이얼로그·완료/백업 화면 버튼 정상 표시 확인.
- [x] **다크 모드 비활성 버튼 가독성 보정**: 비활성 시 전체 `.alpha()`와 강조 `primary` 틴트를 제거하고 중립 유리 위 `White @ 55%`(다크) / `Black @ 45%`(라이트) 텍스트 적용.
- [x] **리퀴드 글래스 토글 깜빡임 제거 및 점진적 전환**: 루트 `staticCompositionLocalOf`(`LocalCupertinoReduceTransparency`) 대신 일반 `compositionLocalOf`(`LocalBandalartLiquidGlassEnabled`)를 사용하고 시트 컴포지션 트리를 고정. 토글 전환 시 버튼·시트 유리 알파와 시트 여백(`0dp ↔ 8dp`)을 360ms 보간(동작 줄이기 시 즉시 전환).
- [x] **정리 확인**: 프로젝트 전체에 `com.kyant.backdrop`, `com.kyant.capsule`, `CupertinoLiquid*`, `CupertinoDropdownMenu`, `rememberDefaultBackdrop`, `AdaptiveButton`, `AdaptiveIconButton` import 0건.
