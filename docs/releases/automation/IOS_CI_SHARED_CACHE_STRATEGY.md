# iOS CI 공유 캐시 전략

## 1. 배경

PR #398은 동일 PR 재실행에서 iOS 빌드 단계를 32분 33초에서 15분 54초로 줄였다. 하지만 `pull_request` 실행이 저장한 GitHub Actions 캐시는 `refs/pull/.../merge` 범위에 묶여 다른 PR이 사용할 수 없다. 이후 PR #404와 #405에서는 `Reuse cached Kotlin frameworks` 단계가 건너뛰어졌고 iOS job이 다시 30~40분대까지 증가했다.

GitHub는 기본 브랜치 캐시를 신뢰 가능한 `push` workflow에서 유지하고, PR workflow는 그 캐시를 복원하는 구성을 권장한다.

- [GitHub Actions dependency caching reference](https://docs.github.com/en/actions/reference/workflows-and-actions/dependency-caching)
- 관련 이슈: #407

## 2. 목표

- `main`의 최신 iOS simulator 산출물을 기본 브랜치 캐시로 유지한다.
- Kotlin/Native framework와 Xcode DerivedData의 무효화 기준을 분리한다.
- Swift·Xcode project만 바뀐 PR에서는 캐시된 KMP framework를 재사용한다.
- Kotlin 또는 Gradle 입력이 바뀌면 기존 Gradle build phase로 안전하게 fallback한다.

## 3. 비범위

- TestFlight device archive 캐시 구조 변경
- untrusted PR cache를 `main` 범위로 복사하거나 승격하는 처리
- 로컬 iOS 전체 빌드
- Xcode Cloud 또는 self-hosted macOS runner 도입

## 4. 캐시 구조

### 4.1 Dependency cache

`~/.konan`과 Swift Package `SourcePackages`를 보관한다. Xcode, Gradle wrapper와 dependency 선언이 바뀌면 새 키를 사용한다.

### 4.2 KMP framework cache

아래 simulator framework의 Gradle 실산출물과 DerivedData product link를 함께 별도 캐시한다. DerivedData의 framework는 `composeApp/build/xcode-frameworks/Debug` 또는 `iosWidgetShared/build/xcode-frameworks/Debug`를 가리키는 link이므로 link만 저장하면 새 runner에서 재사용할 수 없다.

- `ComposeApp.framework`
- `IosWidgetShared.framework`

키에는 Kotlin/Native 결과에 영향을 주는 공통 source, Gradle build logic, version catalog, Gradle 설정과 Xcode 버전을 포함한다. Swift source와 Xcode project 파일은 키에서 제외한다.

정확한 KMP 키가 일치할 때만 Xcode의 Gradle framework build phase를 건너뛴다. framework directory가 누락되면 runtime guard가 기존 Gradle task를 실행한다.

### 4.3 Xcode DerivedData cache

Xcode Build, ModuleCache와 SDKStatCaches를 보관한다. iOS·KMP 전체 입력을 키로 사용하되, 정확한 키가 없으면 같은 Xcode 버전의 최신 `main` cache를 fallback으로 복원해 증분 빌드에 사용한다.

## 5. Workflow

### main cache seed

별도 `iOS Cache Seed` workflow를 `main`의 iOS 관련 변경과 수동 실행에 연결한다. 신뢰 가능한 기본 브랜치 실행만 cache를 저장하며 simulator를 부팅하거나 앱을 실행하지 않고 generic simulator Debug build로 산출물을 만든다. PR CI와 같은 구성이어야 PR이 seed cache를 재사용할 수 있다.

동시 merge가 발생하면 이전 seed를 취소하고 최신 `main`만 남긴다.

### PR CI

PR workflow는 dependency, Xcode, KMP cache 순서로 복원한다. KMP exact hit이면 framework 재사용 guard와 Xcode build setting을 활성화한다. miss이면 지금과 동일하게 Gradle task를 실행한다.

## 6. 검증 기준

- actionlint가 PR, seed, release workflow를 모두 통과한다.
- 계약 테스트가 `main` push trigger, KMP 전용 키와 exact-hit guard 연결을 확인한다.
- cache miss에서 기존 Gradle build phase가 보존된다.
- PR 필수 CI가 모두 통과한다.
- 머지 후 `main` seed workflow가 성공하고 기본 브랜치 cache를 저장한다.
- 후속 iOS PR에서 `KMP frameworks: exact hit`와 단축된 시간을 기록한다.

## 7. PR CI Debug 전환 (2026-10-16)

### 측정

PR #455 iOS job 41분 중 `Build iOS host app` 단계가 35분 21초였다. 그 안에서 Gradle이 `composeApp` Release framework를 26분 31초, `iosWidgetShared` Release framework를 5분 19초 동안 만들었다. 모듈 `compileKotlinIosSimulatorArm64`는 9개가 이미 Gradle build cache(`FROM-CACHE`)를 썼으므로, 남은 시간은 대부분 Kotlin/Native Release 링크다.

앱 코드 PR은 `core/`, `feature/`, `composeApp/` 중 하나를 바꾸므로 KMP framework cache(4.2)가 거의 항상 miss다. 바뀐 코드의 Release 링크는 캐시로 줄일 수 없다.

### 결정

- PR CI와 main seed의 simulator 빌드를 `-configuration Debug`로 바꾼다. Debug 링크는 최적화를 하지 않고 의존성 Kotlin/Native 컴파일러 캐시를 쓴다.
- Release 빌드는 Release CD(TestFlight archive)에서만 한다.
- 시뮬레이터 부팅을 빌드 전에 시작만 하고, 완료 대기(`bootstatus`)는 앱 실행 직전에 한다.
- 캐시 키 버전을 올린다: dependency v1→v2(Release CD 포함, Debug 컴파일러 캐시를 `~/.konan`에 새로 저장), DerivedData v2→v3, KMP framework v2→v3.

### 포기하는 것

Kotlin/Native Release 최적화·링크에서만 생기는 실패는 PR에서 잡지 못하고 main 머지 후 Release CD에서 처음 드러난다. Release CD는 출시 경로라 이때 실패하면 main을 고친 뒤 다시 실행해야 한다.

### 확인

- 첫 Debug 실행은 캐시가 비어 있어 대표값이 아니다. 두 번째 실행 또는 다음 PR의 `Build iOS host app` 시간을 41분 기준과 비교해 기록한다.
- 머지 후 seed workflow가 Debug 산출물을 저장하는지 확인한다.

## 8. xcode-27 시뮬레이터 병렬 부팅 제거·캐시 유지·Gradle 데몬 재사용 (2026-12-18)

### 측정

11월 16일~12월 18일 `Android CI`와 `iOS Cache Seed` 로그를 대조한 결과, 동일한 `xcode-27`(Xcode 27.1) 러너에서도 시뮬레이터 부팅 여부에 따라 큰 시간 차이가 발생했다.

- `macos-latest`(Xcode 26.6, Nov 16 `43792000798`): KMP miss 포함 `Build iOS host app` **3m 49s**
- `xcode-27` PR CI(빌드 전 `xcrun simctl boot` 병렬 실행):
  - KMP exact hit에서도 `PhaseScriptExecution`이 **1.1s**인데 `Build iOS host app` 전체가 **14m 04s**(Nov 18 `44248280924`) — `xcodebuild`가 `DVTiPhoneSimulator.m:661` 경고와 함께 `Command line invocation:` 전에 **6분 14초** 지연, `SwiftCompile` **118s**, `CompileAssetCatalogVariant` **91s**
  - warm cache KMP miss: **25m 29s**(Nov 30 `46341829479`, `Command line invocation:` 전 **7분 12초** 지연 + `PhaseScriptExecution` 770s)
  - 11월 30일~12월 18일(18일간) `main` push 부재로 GitHub Actions 7일 캐시 만료 후 cold run(Dec 18 PR #540·#541·#542·#544·#545): **60분 timeout 취소**(#545는 SwiftPM `grpc.zip` 타임아웃 38m 46s 후 시뮬레이터 잔류로 post-job cleanup에 추가 12분 소요)
- `xcode-27` `iOS Cache Seed`(시뮬레이터 부팅 없음, `-destination "generic/platform=iOS Simulator"`, `ONLY_ACTIVE_ARCH=YES`):
  - 100% cold run(`50240973196`): `Build iOS cache seed` **20m 36s**(job 전체 **23m 18s**)
  - warm run(`50246932703`, `50252343452`): `Build iOS cache seed` **6m 08s** / **4m 09s**(job 전체 **9m 40s** / **~8m**)

### 결정

1. **빌드 전 시뮬레이터 부팅 제거 및 빌드 옵션 통일(`android-ci.yml`)**: `Start iOS simulator boot`를 제거하고 `Build iOS host app`은 `ios-cache-seed.yml`과 동일하게 `-destination "generic/platform=iOS Simulator"` + `ONLY_ACTIVE_ARCH=YES`로 빌드한다. 시뮬레이터 부팅(`Boot iOS simulator`)은 `Verify notification localizations` 이후 실행하고, `Launch iOS app` 직후 `Shutdown iOS simulator`(`if: always()`)로 종료해 캐시 저장 및 job cleanup 지연을 없앤다.
2. **주 2회 캐시 시드 스케줄 추가(`ios-cache-seed.yml`)**: `schedule`(`cron: "0 18 * * 1,4"`, KST 화·금 새벽 3시)을 추가해 장기간 `main` push가 없어도 7일 캐시 만료로 cold build가 발생하지 않게 한다.
3. **iOS 빌드 중 Gradle 데몬 재사용(`android-ci.yml` `ios` job, `ios-cache-seed.yml`)**: `GRADLE_OPTS: "-Dorg.gradle.daemon=true"`로 설정해 `:iosWidgetShared`와 `:composeApp` 두 Gradle 호출이 같은 데몬을 재사용하고, 빌드 직후 `Stop Gradle daemon`(`if: always()`)으로 정리한다. (Note: `gradle.properties`의 `-Xmx4096m`이 데몬 메모리를 지정한다.)
4. **캐시 복원·모듈별 KMP 빌드 시간 계측**: `prepare_cached_kmp_frameworks.rb --timing`과 `Report iOS cache restore results`를 통해 `xcodebuild` 시작 전 캐시 hit 상태와 타임아웃·실패 시 모듈별(`iosWidgetShared`, `composeApp`) `KMP_TIMING`을 step summary에 남긴다.

### 확인

- `actionlint`, `fastlane/test/*.rb`, `scripts.tests.*`, `fastlane lanes`, `iosApp.xcscheme` XML 검증 통과
- PR 머지·실행 시 warm PR iOS job ~10–12분, KMP exact hit ~5–6분, cold build ~25분 이내 완료 여부를 기록한다.
