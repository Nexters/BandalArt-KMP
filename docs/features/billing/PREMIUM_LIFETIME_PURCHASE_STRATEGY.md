# 평생권 단건 결제 전략

이슈: [#367](https://github.com/Nexters/BandalArt-KMP/issues/367)

## 배경

무료 사용자는 반다라트 1개를 기본으로 만들고, 보상형 광고를 볼 때마다 영구 슬롯을 1개씩 늘린다(`FREE_BANDALART_SLOT_COUNT = 1`). 홈에는 배너, Android 종료 다이얼로그에는 네이티브 광고, 클라우드 백업에는 보상형 광고가 붙어 있다.

광고를 원하지 않는 사용자가 한 번 결제로 광고를 영구 제거하고, 반다라트를 제한 없이 만들고, 클라우드 백업·복원을 광고 없이 쓸 수 있는 평생권을 제공한다. 상품 형태와 가격대는 2027-01-01 마케팅 진단(#5) 반영 댓글을 따른다.

## 확정 사항

- 상품: 단건 비소모성 평생권 1개. Android one-time product, iOS non-consumable.
- 혜택: 모든 광고 영구 제거, 반다라트 무제한 생성, 광고 없는 클라우드 백업·복원. 복원은 무료 사용자에게도 광고가 없으므로 상품 문구에는 백업만 적는다. 백업의 크기·빈도·보관 정책은 무료와 같다.
- 가격: 스토어 가격 등급으로 ₩3,900~₩4,900 사이에서 정한다. 앱은 스토어가 돌려준 현지화 가격만 표시한다.
- 검증: 서버 없이 플랫폼별 클라이언트 검증. Android는 Play Billing Library, iOS는 StoreKit 2. RevenueCat은 쓰지 않는다.
- 구매 귀속: 플랫폼별 스토어 계정. Android와 iOS 사이 구매 공유는 v1 범위 밖이다.
- 앱인토스: 결제를 제공하지 않는다. 평생권 진입 UI도 보이지 않는다.

## 설계

### 공통 계약

판단 로직은 KMP 공통 모듈에 두고, 플랫폼은 스토어 호출만 하는 얇은 gateway를 구현한다.

- `core/domain` `premium` 패키지
  - `PremiumStatus`: `UNKNOWN`(확인 전), `FREE`, `PREMIUM`
  - `PremiumPurchaseResult`: `PURCHASED`, `PENDING`, `CANCELLED`, `FAILED`. 이미 보유한 구매는 gateway가 `PURCHASED`로 돌려준다.
  - `PremiumPurchaseGateway`: `storeStatus: StateFlow<PremiumStatus>`, `productPrice()`, `purchase()`, `restore()`. 스토어 재조회는 gateway가 앱 시작·foreground 복귀 때 스스로 한다.
  - `resolvePremiumStatus(storeStatus, lastVerifiedPremium)`: 스토어 상태가 확정되면 그 값을, `UNKNOWN`이면 cache 값을 쓴다.
  - `PremiumStatus.showsPassiveAds`: `FREE`일 때만 true
  - `NoOpPremiumPurchaseGateway`: 항상 `FREE`, 가격 없음, 구매는 `FAILED`. 앱인토스와 Preview, 2·3단계 전까지 Android·iOS에서 쓴다.
- `core/domain` `PremiumRepository`와 `core/data` `DefaultPremiumRepository`: gateway 상태와 cache를 합쳐 화면에 `status`를 내보내고, 확정된 스토어 상태를 cache에 기록한다.

gateway는 `PlatformBindings`에 추가하고, Android는 `createAndroidAppGraph`, iOS는 `IosPlatformBindings`에서 주입한다.

### 로컬 cache

- 마지막으로 검증된 상태를 DataStore `last_verified_premium` 키에 저장한다.
- 앱 시작 시 cache 값으로 `status`를 먼저 채우고, 스토어 조회가 끝나면 덮어쓴다. cache가 없으면 `Unknown`으로 시작한다.
- 스토어 조회가 실패하면(오프라인, 스토어 일시 장애) cache 값을 유지한다.
- cache는 백업 snapshot(`createBackupPreferences`)에 넣지 않는다. 복원한 백업으로 premium이 생기지 않게 하기 위해서다.
- 기존 `maxBandalartSlots`에는 premium을 기록하지 않는다.

### 광고 우회

| 광고 | premium일 때 | `Unknown`일 때 |
| --- | --- | --- |
| 홈 배너 | 숨김 | 숨김(flicker 방지) |
| 보상형 생성 | 요구하지 않고 바로 생성 | cache 없음 = 무료 정책 적용 |
| 클라우드 백업 보상형 | 요구하지 않고 바로 백업 | 무료 정책 적용 |
| Android 종료 다이얼로그 네이티브 광고 | 숨김 | 숨김 |

- 광고 SDK 초기화와 UMP 동의 흐름은 v1에서 그대로 둔다. 노출만 막는다. premium 사용자에게 동의 팝업을 생략하는 것은 후속 검토로 남긴다.
- 홈 배너는 `showsPassiveAds`가 false면 `NoOpBannerAdHost`로 바꾼다. iOS 배너는 `visible=false`여도 공간을 차지하고 광고를 불러오기 때문이다.
- 구매 UI(설정 행, 생성 다이얼로그의 구매 버튼)는 스토어 가격을 받은 경우에만 보인다. NoOp gateway는 가격이 없으므로 1단계 빌드에서는 구매 UI가 나타나지 않는다.

### 슬롯 정책

- `HomePresenter`의 생성 판단을 `!isAdRequiredForExtraSlot || isPremium || size < maxSlots`로 바꾼다.
- premium 사용자의 생성은 `maxBandalartSlots`를 늘리지 않는다.
- 환불·revocation 뒤 `Free`로 돌아오면 기존 반다라트는 그대로 두고, 추가 생성만 현재 `maxBandalartSlots`로 판단한다. `resolveMaxBandalartSlots(count) = max(1, count)`라서 개수가 줄거나 데이터가 지워지지 않는다.

### Android

- `libs.versions.toml`에 Play Billing Library(`com.android.billingclient:billing-ktx`) 최신 안정판을 추가한다.
- `androidApp`에 `AndroidPremiumPurchaseGateway`를 둔다. resumed `Activity`는 `AndroidInAppReviewGateway`처럼 `ActivityLifecycleCallbacks`로 추적한다.
- 구매 흐름
  - `PURCHASED` 상태이고 상품 ID가 맞는 구매만 premium으로 인정한다.
  - `PENDING`은 premium을 주지 않고 acknowledge하지 않는다. 사용자에게 결제 대기 안내를 보여 준다.
  - premium 반영 직후 `acknowledgePurchase()`를 호출한다. 실패하면 다음 재조회 때 미확인 구매를 다시 acknowledge해서 3일 자동 환불을 막는다.
- 앱 시작과 foreground 복귀, 구매 복원 때 `queryPurchasesAsync()`로 다시 조회한다.
- `enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())`를 설정한다.

### iOS

- StoreKit 2 API는 Swift async라서 Kotlin/Native에서 직접 부르지 않는다. 기존 `IosAdsBridge`처럼 Kotlin 인터페이스 `IosPurchaseBridge`를 `composeApp` iosMain에 두고, Swift `IosPurchaseBridgeImpl.swift`가 구현한다.
- `VerificationResult.verified`이고 `revocationDate == nil`인 transaction만 premium으로 인정한다.
- 앱 시작과 foreground 복귀 때 `Transaction.currentEntitlements`, 실행 중에는 `Transaction.updates`를 관찰한다. 환불은 updates로 반영한다.
- 구매 복원은 `AppStore.sync()` 뒤 `currentEntitlements`를 다시 조회한다.
- 로컬 테스트용 `.storekit` 설정 파일을 Xcode scheme에 연결한다. 배포 빌드에는 영향이 없다.

### 상품 ID

- 두 스토어 모두 `bandalart_premium`을 쓴다. 한 번 만든 상품 ID는 바꾸거나 다시 쓸 수 없다.
- 구독이 없는 앱이라 `lifetime`은 구분 의미가 없고, 광고 제거와 무제한 슬롯을 묶은 상품이며 혜택이 늘어도 맞는 이름이라 `premium`을 골랐다. `remove_ads`는 무제한 슬롯이 드러나지 않아 버렸다.

## UI

- 설정 바텀시트: "광고 제거 평생권" 행을 추가한다. `Free`면 가격과 구매 버튼, `Premium`이면 "이용 중" 표시. 아래에 "구매 복원" 행을 둔다.
- 생성 제한 다이얼로그(`RewardedCreate`): 기존 "광고 보고 추가하기" 옆에 "평생권으로 광고 없이 쓰기" 진입을 추가한다.
- 구매 결과 안내: 성공, 결제 대기, 취소(안내 없음), 실패, 이미 구매함(복원 처리) 문구를 Snackbar로 보여 준다.
- 한국어, 영어, 일본어 리소스를 함께 제공한다.
- 화면을 바꾸기 전에 `new-screen-style` 스킬로 기존 타이포그래피·색 역할·간격을 확인한다.

## 작업 순서

1. 공통 계약, cache, 광고 우회, 슬롯 정책, UI를 fake gateway로 구현하고 테스트한다. 플랫폼은 NoOp으로 둔다.
2. Android Play Billing gateway를 구현한다.
3. iOS StoreKit 2 bridge를 구현한다.
4. 스토어 상품 등록, 결제 프로필·Paid Apps Agreement 연결 뒤 license tester와 sandbox/TestFlight에서 실제 흐름을 확인한다.

1~3은 코드 작업이라 지금 진행할 수 있다. 4는 개인사업자 등록증 발급(2027-01-04 이후)과 통신판매업 신고가 끝나야 한다.

## 검증

- premium이면 배너·종료 다이얼로그 광고가 보이지 않고, 보상형 광고 없이 생성·백업된다.
- `Unknown` 상태에서 배너가 잠깐 보이지 않는다.
- 무료 사용자의 1개 기본 슬롯과 보상형 확장 흐름이 그대로다.
- 환불 뒤 기존 반다라트가 남고 추가 생성만 무료 정책을 따른다.
- 백업 복원으로 premium이 생기지 않는다.
- Android: 성공·대기·취소·실패·acknowledge 재시도를 host test로 확인한다.
- `feature:home`, `feature:backup`, `core:datastore` host test와 Android lint, iOS 컴파일을 통과한다.

## 비범위

- 구독, 페이월 A/B, 크로스플랫폼 구매 공유
- 서버 측 영수증 검증
- premium 전용 추가 혜택
- premium 사용자의 광고 SDK 초기화·UMP 동의 생략
