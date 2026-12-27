# 반다라트는 토스 앱 안에서 어떻게 실행될까?

확인일: 2026-12-28 · 코드 기준: [`a566530c`](https://github.com/Nexters/BandalArt-KMP/tree/a566530c) · 관련 [#562](https://github.com/Nexters/BandalArt-KMP/issues/562), [#553](https://github.com/Nexters/BandalArt-KMP/issues/553)

기존 [이식 전략](APPS_IN_TOSS_PORTING_STRATEGY.md)은 도입 당시의 계획이다. 여기서는 현재 코드, 실제 웹 빌드 산출물, 설치된 SDK 소스를 대조하여 실행 구조와 선택 이유를 설명한다. 추후 기술 블로그 작성의 근거로 사용한다.

## 1. 같은 Kotlin 소스, 다른 실행 환경

**Android나 iOS 바이너리를 토스에 올리는 것이 아니다.** 공통 Kotlin·Compose 소스에서 각각의 플랫폼에 맞는 실행 파일을 만든다. 앱인토스는 세 번째 배포 경로이며 반다라트 웹 화면과 토스가 제공하는 네이티브 UI가 함께 보인다.

![공통 Kotlin·Compose에서 Android AAB, iOS IPA, 앱인토스 AIT를 만들고 웹 실행 대상을 선택하는 구조](diagrams/apps-in-toss-runtime.svg)

| 배포 경로 | 컴파일 및 실행 | UI 진입점 |
| --- | --- | --- |
| Google Play | Kotlin/JVM → Android 앱(AAB) | `MainActivity` → `BandalartApp` |
| App Store | Kotlin/Native → iOS 바이너리(IPA) | `MainViewController` → `BandalartApp` |
| 앱인토스 | Kotlin/Wasm 또는 Kotlin/JS → 정적 웹 번들(.ait) | `ComposeViewport` → `BandalartApp` |

공통 UI, Circuit 화면 및 Presenter, Metro 그래프, 도메인·데이터 로직은 `composeApp/commonMain`, `feature/*/commonMain`, `core/*/commonMain`에 있다. 각 플랫폼은 같은 `createAppGraph(PlatformBindings)`를 호출하지만 DB·광고·알림 등 실제 시스템 API의 구현은 따로 주입한다.

근거: [Android MainActivity](../../../androidApp/src/main/kotlin/com/nexters/bandalart/MainActivity.kt), [iOS MainViewController](../../../composeApp/src/iosMain/kotlin/com/nexters/bandalart/MainViewController.kt), [공통 AppGraph](../../../composeApp/src/commonMain/kotlin/com/nexters/bandalart/di/metro/AppGraph.kt), [웹 Main](../../../appsInTossApp/src/webMain/kotlin/com/nexters/bandalart/appsintoss/Main.kt).

## 2. Wasm을 별도로 지원한 이유

Kotlin/Wasm은 Kotlin 코드 자체를 브라우저에서 실행 가능한 WebAssembly 모듈로 컴파일한다. Compose Multiplatform UI를 웹에서도 재사용하면서 브라우저에서 실행하는 데 적합한 방식이다. Kotlin/JVM 또는 Kotlin/Native 산출물을 변환하는 기능이 아니다.

다만 Kotlin/Wasm은 일반 Wasm보다 최신 기능(WasmGC, 예외 처리 등)을 요구한다. [WebKit 공식 발표](https://webkit.org/blog/16301/webkit-features-in-safari-18-2/) 기준 WasmGC는 Safari/iOS 18.2부터 지원된다. 앱인토스의 [기존 샌드박스 지원 OS 표](https://developers-apps-in-toss.toss.im/development/test/sandbox.md)는 iOS 16 및 Android 7로 기재되어 있다. SDK 3.x는 샌드박스 앱 대신 Devtools를 사용하므로 해당 표를 3.x 실제 서비스의 지원 보장으로 해석하지 않는다. 구형 WebView에서도 동작할 가능성을 넓히기 위해 `js`도 함께 빌드한다.

빌드 스크립트 [appsInTossApp/build.gradle.kts](../../../appsInTossApp/build.gradle.kts)에 `js { browser(); binaries.executable() }`와 `wasmJs { browser(); binaries.executable() }` 두 타깃이 있고, 두 타깃의 공통 구현은 `webMain`에 둔다. 실제 버전 카탈로그의 Kotlin은 2.5.0, Compose Multiplatform은 1.13.0이다.

### 실제 빌드와 런타임 선택

`npm run build` → [build.mjs](../../../appsInTossApp/scripts/build.mjs):

1. Gradle `composeCompatibilityBrowserDistribution`으로 두 타깃을 컴파일하고 `prepareAppsInTossBridge`로 SDK 브리지 리소스를 푼다.
2. 호환성 배포 디렉터리를 `dist/web`으로 복사하고 폰트 리소스, JavaScript 브리지, SQLite 워커와 SQLite Wasm을 묶는다.
3. `index.html`의 head에 브리지를 먼저 로드하도록 추가하고 공식 CLI의 `ait build`로 패키징한다.
4. 콘솔에서 `.ait` 업로드·토스 앱 테스트·검토 요청을 진행한다. Android AAB, iOS IPA와 독립적인 산출물이다.

실제로 12월 28일 03:25 KST 빌드된 `dist/web/appsInTossApp.js`에서 확인한 분기를 의미상 축약한 예시다.

```js
const supported =
  typeof WebAssembly !== "undefined" &&
  typeof WebAssembly.validate === "function" &&
  WebAssembly.validate(simpleWasmModule);

const script = document.createElement("script");
script.src = supported
  ? "originWasmAppsInTossApp.js"
  : "originJsAppsInTossApp.js";
document.body.appendChild(script);
```

`simpleWasmModule`은 Compose 호환성 빌드가 생성한 작은 기능 테스트 바이너리다. OS 버전이나 User-Agent 문자열로 분기하지 않는다. **초기 검출에서 실패하면 JS를 선택하는 구조**이며 Wasm 앱을 선택한 뒤 DB/그래픽 초기화에서 오류가 나면 자동 재실행하는 복구 로직은 아니다.

| Wasm 경로 | JS 경로 |
| --- | --- |
| Kotlin/Wasm 애플리케이션 코드 + Wasm 모듈 | Kotlin/JS 애플리케이션 코드 |
| 현대 Wasm 기능을 지원해야 함 | Kotlin/Wasm의 현대 Wasm 기능 요구는 피함 |
| Compose 웹 그래픽 사용 | Compose 웹 그래픽 사용 |

JS 경로도 일반 WebAssembly를 쓴다. 실제 번들에는 `skiko.wasm`과 `sqlite3.wasm`이 함께 들어 있으므로 JS 폴백이 Wasm 자체, Worker, OPFS 미지원 기기까지 해결한다는 의미는 아니다. Compose Web은 화면을 canvas에 렌더링하는 방식이며, 모든 구성 요소를 DOM이나 UIKit/Android View로 재작성하지 않았다. 두 경로의 기기별 성능 비교는 아직 실측하지 않았다.

공식 근거: [Compose 호환성 배포](https://kotlinlang.org/docs/multiplatform/build-and-run-kmp.html#compatibility-mode-for-web-targets), [Kotlin/Wasm FAQ](https://kotlinlang.org/docs/wasm-faq.html), [WebView SDK 연동](https://developers-apps-in-toss.toss.im/ai-vibe-coding/tutorials/webview.md).

## 3. 토스 네이티브 UI와 SDK 브리지

우리가 쓰는 SDK는 두 층이다.

- 공식 `@apps-in-toss/web-framework` 3.13.0: 토스 호스트와 연결되는 JavaScript SDK. [공식 구조](https://developers-apps-in-toss.toss.im/documentation/integration/getting-started)에서 클라이언트 SDK와 서버 API의 역할을 구분한다.
- 커뮤니티 `io.github.l2hyunwoo:apps-in-toss-sdk:1.0.0`: JS/Wasm용 Kotlin 인터페이스와 `web-resources.jar`에 들어 있는 JS 어댑터를 제공한다. 공식 SDK 자체라고 소개하지 않는다. [SDK v1.0.0](https://github.com/l2hyunwoo/apps-in-toss-cmp-sdk/releases/tag/v1.0.0).

`prepareAppsInTossBridge`가 JAR의 `ait-cmp-bridge/index.mjs`를 꺼내고 esbuild가 이를 `ait-bridge.js`로 묶는다. 실제 JAR 소스에서 `index.mjs`는 공식 웹 SDK를 import하고 `createBridge(sdk)`를 전역 `aitCmpBridge`로 등록한다. `core.mjs`는 환경을 toss/sandbox/browser로 판별하고, 기능의 존재 및 지원 여부를 확인하며, JSON 요청·결과/이벤트를 Kotlin 쪽에 전달한다. 무관한 외부 코드를 실행하는 방식이 아니다.

| 영역 | 실제 동작 및 근거 |
| --- | --- |
| 토스 상단 내비게이션 바 | [apps-in-toss.config.ts](../../../appsInTossApp/apps-in-toss.config.ts)의 light 테마와 back/home 설정. WebView 내용과 다른 호스트 UI다. |
| 뒤로가기 | SDK `features/host.mjs`의 `graniteEvent` 구독 → `HostEvent.Back` → [Main.kt](../../../appsInTossApp/src/webMain/kotlin/com/nexters/bandalart/appsintoss/Main.kt)의 `DirectNavigationEventInput`. 열린 화면·시트를 먼저 닫고 최상위에서 `client.screen.close()` 호출. Home 이벤트는 앱에서 별도로 처리하지 않음. |
| Safe area | SDK의 `SafeArea.get/subscribe`로 받은 값을 좌/우/하단 여백에 반영. 토스 바가 이미 위에 있으므로 상단 여백 중복 없음. |
| 파일 저장 | `WebPlatformBindings.savePng`에서 호스트라면 `client.file.saveBase64` → 공식 `File.saveBase64` 호출. 일반 브라우저에서는 파일 다운로드. **현재 이미지 공유 메뉴는 숨겨져 있으므로 사용자가 이 경로를 실제로 쓴다고 표현하지 않는다.** |
| 햅틱 | SDK 어댑터에는 `Device.triggerHaptic` 기능이 있으나 반다라트의 [웹 햅틱 actual](../../../core/ui/src/webMain/kotlin/com/nexters/bandalart/core/ui/PlatformHaptic.web.kt)은 no-op이다. |
| 알림 동의 UI | SDK `features/notification.mjs`가 공식 `Notification.requestAgreement`를 감싸지만 반다라트에서는 아직 연결하지 않았다. |

SDK가 제공하는 UI와 자체 공통 Compose UI를 구분해야 한다. 브리지 지원 자체는 해당 기능 사용 구현이나 실기기 동작의 증거가 아니다.

## 4. Room 3 데이터와 플랫폼 분기

Room 3를 세 플랫폼에서 공통으로 사용한다. 앱인토스의 두 웹 진입점은 모두 `WebWorkerSQLiteDriver` → `sqlite-worker.js` → SQLite Wasm → OPFS SAH Pool 경로로 연결한다. 워커의 `installOpfsSAHPoolVfs({preserveOnInitFailure: true})`는 초기화 실패 시 저장 파일 삭제를 피하고, 영속 저장소를 열지 못할 경우 성공인 것처럼 메모리 DB로 대체하지 않는다. OPFS SAH Pool은 COOP/COEP를 설정할 수 없는 환경에서도 고려할 수 있지만 저장소 지원, origin, 동시 접근, 앱 재실행은 실제 호스트에서 검증해야 한다. 설정 DataStore는 `WebLocalStorage`를 쓴다.

근거: [Room 3 이전 전략](ROOM3_MIGRATION_STRATEGY.md), [SQLite worker](../../../appsInTossApp/worker/sqlite-worker.js), [JS driver](../../../appsInTossApp/src/jsMain/kotlin/com/nexters/bandalart/appsintoss/SQLiteDriver.js.kt), [Wasm driver](../../../appsInTossApp/src/wasmJsMain/kotlin/com/nexters/bandalart/appsintoss/SQLiteDriver.wasmJs.kt), [Web DataStore](../../../core/datastore/src/webMain/kotlin/com/nexters/bandalart/core/datastore/BandalartDataStoreFactory.web.kt), [SQLite 공식 OPFS 설명](https://sqlite.org/wasm/doc/trunk/persistence.md).

플랫폼별로 삭제된 소스를 여러 벌 복제하는 대신 [WebPlatformBindings.kt](../../../appsInTossApp/src/webMain/kotlin/com/nexters/bandalart/appsintoss/WebPlatformBindings.kt)의 `PlatformFeatures` 및 대체 구현으로 차이를 둔다.

| 기능 | 앱인토스 현재 상태 |
| --- | --- |
| 반다라트 생성·편집 | 공통 UI·로직 사용, 추가 표 생성에 광고 요구하지 않음 |
| 테마 | 라이트 고정, 선택 메뉴 미노출 |
| 광고·추적 권한 | NoOp |
| 백업 | 빈 API 설정 + 메뉴 미노출 |
| 마감·주간 회고 알림 | NoOp, 권한 상태 UNSUPPORTED로 UI 숨김 |
| 위젯·메일 문의·이미지 공유 | 위젯 미지원, 문의·공유 메뉴 미노출 |
| 화면 뒤로가기 | 호스트 내비게이션과 자체 화면 뒤로가기 중복 방지 |
| 인앱 업데이트·분석·햅틱 | 웹에서 비활성 또는 no-op |

정책상 가능한 기능도 첫 출시 범위에서는 비활성화할 수 있다. 네이티브 앱의 광고·로컬 알림·저장소와 별도 구현이며 스토어 데이터를 토스로 자동 이전하거나 공유하지 않는다.

## 5. 알림은 왜 네이티브와 같은 코드로 예약하지 않을까?

설치형 Android/iOS 앱은 운영체제 로컬 알림 예약 구현을 갖는다. 앱인토스의 웹 클라이언트는 토스 앱 안의 일시적 실행 환경이므로 WebView 타이머를 백그라운드 예약 전달로 사용하지 않는다.

![앱인토스에서 사용자 선택과 템플릿 동의, 서버 예약과 토스 푸시 전달을 분리하는 미래 설계](diagrams/apps-in-toss-notifications.svg)

**아래는 기능 도입 시 가능한 설계이며 현재 미구현이다.** 실제 발송 문구·사용자가 요청한 정보의 성격에 대한 승인도 받지 않았다.

1. 사용자가 마감일과 알림을 직접 선택할 때, 사전에 검수된 템플릿에 대응하는 SDK `Notification.requestAgreement`로 동의를 받는다. SDK 동의 결과와 로컬 예약 설정은 별개다.
2. 개인별 마감 시각을 저장·예약하기 위한 파트너 서버가 필요하다. 토스 로그인 `userKey` 또는 익명 식별키 `anonKey`를 사용하되 서버와 연결할 때는 공식 식별 검증 절차를 적용한다. 단순 식별키 발급만으로 인증·권한이 보장되지는 않는다.
3. 파트너 서버가 시간·완료/취소·동의 상태를 관리하고 중복 발송을 억제한다. 승인된 템플릿과 필요한 최소 데이터만 사용해 공식 푸시 API를 mTLS로 호출한다. 서버용 인증서/비밀키는 웹 번들에 넣지 않는다.
4. 토스가 OS 푸시 또는 토스 앱의 알림함으로 전달한다. 알림 클릭 이동, 시각 변경, 완료/삭제, 동의 철회 시 남은 예약 취소까지 검증한다.

토스 콘솔에서 승인된 단건·정기 발송을 요청하는 별도 방식도 있다. 서버 없이 설정할 수 있으나, 개인마다 다른 로컬 DB의 마감일과 완료 상태를 알 수 없으므로 반다라트의 개인별 마감 알림과 동일한 용도로 보지 않는다.

2026-12-28 공식 문서 기준 푸시는 기능성 메시지에 한정된다. 사용자 선택으로 받는 마감 알림은 기능성 후보이며 검수 후 제공 여부를 결정한다. 주간 회고가 재방문을 권하는 문구라면 제공하지 않는다. 검수 통과 전에는 앱에 알림 메뉴를 노출하거나 발송하지 않는다.

공식 근거: [푸시알림 콘솔 가이드](https://developers-apps-in-toss.toss.im/guide/marketing/smart-message), [기능성 발송 API](https://developers-apps-in-toss.toss.im/documentation/common/growth/smart-message), [SDK 알림 동의](https://developers-apps-in-toss.toss.im/documentation/sdk/domains-api/notification/notification.requestagreement), [사용자 식별키](https://developers-apps-in-toss.toss.im/guide/authentication/anon-key), [사용자 식별키 인증 코드](https://developers-apps-in-toss.toss.im/guide/authentication/anonymous-key-auth-code).

## 6. 실제 검증과 남은 제약

- 확인: 위 기준 코드, SDK v1.0.0 JAR 내 `ait-cmp-bridge` 소스, 실제 생성된 03:25 웹 로더 및 JS/Wasm/SQLite 산출물.
- 12월 28일 첫 번들 검토에서 외부 코드 실행용 `eval` 지적을 받았다. [비게임 심사 체크리스트](https://developers-apps-in-toss.toss.im/checklist/app-nongame)는 외부에서 받은 코드를 실행하는 기능을 금지한다. HTML이 열리는 것과 의존성을 포함한 전체 배포 번들이 정책을 만족하는 것은 별개다. 동적 실행 경로를 실제 제거하는 별도 수정 및 재검증을 진행한다(이 문서는 수정 완료/심사 승인 증거가 아니다).
- 미확인: Android/iOS 실기기에서 선택된 실행 타깃(화면만으로 판별할 수 없음), 구형 iOS JS 경로, 장기 OPFS 영속성, 프레임 시간·첫 화면 시간·메모리, 새 번들 재검토 승인.
- 후속 테스트는 QR로 실제 호스트 접속, 실행 타깃 확인, 첫 화면·한글 입력·생성/수정·닫고 재접속한 데이터·뒤로가기·저장소 초기화 실패를 분리하여 기록한다.

블로그 핵심: **KMP는 코드 공유, Wasm/JS는 웹 컴파일 및 호환성, 토스 SDK는 호스트 기능 연결, Room 3의 워커는 웹 저장소 연결**이다. 네 가지 역할을 구분하면 네이티브 앱을 웹으로 변환했다는 오해나 Wasm 폴백으로 모든 호환성 문제가 풀린다는 과장을 피할 수 있다.
