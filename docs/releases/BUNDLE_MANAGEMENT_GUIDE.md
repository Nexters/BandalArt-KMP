# 스토어 번들과 앱인토스 번들 관리 가이드

Google Play·App Store용 번들과 앱인토스용 번들을 한 저장소에서 따로 만들고 배포하는 방법을 정리한다. 버전을 올리거나 배포하기 전, 플랫폼 분기를 추가할 때 확인한다.

- 확인일: 2026-12-27
- 플랫폼별로 넣을 수 있는 기능은 [플랫폼별 기능 허용 범위 가이드](../architecture/kmp/PLATFORM_FEATURE_POLICY_GUIDE.md)를 따른다.

## 한눈에 보기

화면과 데이터 처리 코드는 `:composeApp`, `feature/*`, `core/*`를 함께 쓴다. 앱을 시작하는 모듈, 버전, 빌드와 배포 경로는 플랫폼마다 다르다.

| 구분 | Google Play | App Store | 앱인토스 |
| --- | --- | --- | --- |
| 시작 모듈 | `androidApp/` | `iosApp/` (Xcode) | `appsInTossApp/` |
| 식별자 | `com.nexters.bandalart` | `com.nexters.bandalart.iosApp` | `bandalart` |
| 산출물 | AAB | IPA | `appsInTossApp/bandalart.ait` |
| 실행 형태 | Android 네이티브 앱 | iOS 네이티브 앱 | 토스 앱 WebView 안의 웹 화면 (Wasm, 미지원 기기는 JS) |
| 버전 위치 | `gradle/libs.versions.toml` | `iosApp/iosApp/Info.plist` | `WebPlatformBindings.kt`의 `WEB_APP_VERSION` |
| 빌드 | GitHub Actions `Release CD` | GitHub Actions `Release CD` | 로컬 `npm run build` |
| 업로드 | fastlane → Internal Testing | fastlane → TestFlight | 앱인토스 콘솔에서 직접 업로드 |
| 사용자 데이터 | 앱 내부 저장소 | 앱 내부 저장소 | WebView 저장소 (OPFS, localStorage) |

스토어 앱과 앱인토스 앱의 데이터는 서로 이어지지 않는다.

## 버전

세 플랫폼의 버전은 따로 올린다. 한쪽을 배포한다고 다른 쪽을 맞춰 올릴 필요는 없다.

- **Android**: `majorVersion`, `minorVersion`, `patchVersion`을 올린다. versionCode는 `major × 10000 + minor × 100 + patch + androidVersionCodeOffset`으로 계산된다.
- **iOS**: `Info.plist`의 `CFBundleShortVersionString`을 올린다. 빌드 번호는 fastlane이 TestFlight의 최신 번호에 1을 더해 정한다. `project.pbxproj`의 `MARKETING_VERSION`은 배포 때 이 값으로 덮어쓰므로 기준으로 삼지 않는다.
- **앱인토스**: `WEB_APP_VERSION`을 직접 고친다. Android 버전과 자동으로 연결되지 않는다.

## 스토어 번들 배포

`main`에 병합한 뒤 `Release CD`를 수동으로 실행한다. `target`으로 `android`, `ios`, `both`를 고른다. 자세한 절차는 [Fastlane CD 파일 가이드](automation/FASTLANE_CD_FILE_GUIDE.md)를 따른다. 이 workflow는 앱인토스 번들을 만들지 않는다.

## 앱인토스 번들 배포

Node.js 24 이상과 JDK 21이 필요하다.

```sh
cd appsInTossApp
npm ci
npm run build
```

1. `npm run build`가 Wasm과 JS 빌드, 토스 SDK 브리지, SQLite 워커를 묶어 `bandalart.ait`를 만든다.
2. 앱인토스 콘솔에 `.ait`를 올리고 QR로 토스 앱에서 실행해 본다.
3. 토스 앱 테스트를 마친 번들로 검토를 요청한다.

`.ait`, `dist/`, `node_modules/`는 Git에 넣지 않는다.

PR의 Android CI는 `allTests`에서 웹 코드도 컴파일한다. `.ait`를 만드는 `npm run build`는 CI에 없으므로 배포 전에 로컬에서 직접 실행한다.

## 플랫폼 차이를 두는 위치

| 차이 | 두는 위치 | 예 |
| --- | --- | --- |
| 화면에서 기능을 보이거나 숨김 | `PlatformFeatures` | 테마 설정, 클라우드 백업, 메일 문의, 추가 표 광고 |
| 같은 기능의 플랫폼별 구현 | `PlatformBindings` | 앱 버전, 광고, 알림 |
| 플랫폼 API 호출 | `expect`/`actual` | 언어, 햅틱, 동작 줄이기 |
| 웹 페이지와 토스 설정 | `appsInTossApp/` | `index.html`, `apps-in-toss.config.ts` |

- 공통 화면에서 플랫폼 이름으로 분기하지 않고 `PlatformFeatures` 값을 추가한다. 기본값은 스토어 앱 동작이고 앱인토스에서만 끈다.
- 앱인토스에서 지원하지 않는 기능은 안내 문구 없이 메뉴째 숨긴다.
- AdMob, Firebase 같은 네이티브 SDK는 `webMain`이 참조하는 공통 소스에 넣지 않는다.
- 새 `expect`를 추가하면 `webMain` 구현도 함께 추가한다.

## 배포 전 확인

| 바꾼 곳 | 확인할 번들 |
| --- | --- |
| `commonMain`, 공유 리소스 | Android, iOS, 앱인토스 |
| `androidMain`, `androidApp/` | Android |
| `iosMain`, `iosApp/` | iOS |
| `webMain`, `appsInTossApp/` | 앱인토스 |
