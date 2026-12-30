# BandalArt 배포 플로우 가이드

- 갱신일: 2026-12-28
- 관련 가이드: [Fastlane CD 파일 가이드](FASTLANE_CD_FILE_GUIDE.md), [스토어 번들과 앱인토스 번들 관리 가이드](../BUNDLE_MANAGEMENT_GUIDE.md), [스토어 등록정보 분리 전략](../STORE_LISTING_METADATA.md)

BandalArt는 **Google Play(Android)**, **App Store(iOS)**, **앱인토스(Web)** 세 플랫폼을 한 저장소에서 관리한다. Android와 iOS 바이너리 배포는 **GitHub Actions(`release-cd.yml`) + Fastlane(`fastlane/Fastfile`)**으로 자동화되어 있고, 스토어 등록정보·스크린샷은 바이너리 배포와 분리해 관리한다.

---

## 1. 전체 배포 지도

![반다라트 배포 흐름: Android/iOS 바이너리, 스토어 등록정보, 앱인토스의 독립 배포 경로](diagrams/release-deployment-flow.svg)

정적 SVG는 모바일에서도 전체 흐름을 볼 수 있도록 세로로 구성했다. [편집용 HTML 원본](diagrams/release-deployment-flow.html)은 네트워크 없이 렌더링할 수 있다. 아래 Mermaid는 연결과 세부 실행 조건을 함께 확인하는 소스다.

```mermaid
flowchart TD
    Main["main 브랜치 (PR 머지 완료)"]

    subgraph StoreBinary["스토어 바이너리 배포 (GitHub Actions + Fastlane)"]
        ReleaseCD["release-cd.yml (workflow_dispatch)"]
        Guard["guard: main 검증 + confirm_release 확인"]
        AndroidJob["android job (ubuntu-latest / android-internal)"]
        IosJob["ios job (xcode-27 / ios-testflight)"]
        PlayInternal["Google Play Internal Testing"]
        TestFlight["App Store Connect TestFlight"]
        PlayProd["Google Play 프로덕션 승격 (콘솔 수동)"]
        AppStoreProd["App Store 심사 제출 및 출시 (콘솔 수동)"]

        ReleaseCD --> Guard
        Guard -->|"target: android or both"| AndroidJob
        Guard -->|"target: ios or both"| IosJob
        AndroidJob -->|"fastlane android internal"| PlayInternal --> PlayProd
        IosJob -->|"fastlane ios beta"| TestFlight --> AppStoreProd
    end

    subgraph StoreAssets["스토어 등록정보 / 스크린샷 (바이너리 분리)"]
        ListingLocal["fastlane validate_listing / upload_listing"]
        PlayScreenshots["play-store-screenshots.yml (workflow_dispatch)"]
        StoreConsole["Play Console 반영(자동 심사 제출) / App Store Connect 스테이징"]

        ListingLocal -->|"scripts/store_listing.py"| StoreConsole
        PlayScreenshots -->|"scripts/upload_play_screenshots.py"| StoreConsole
    end

    subgraph AppsInToss["앱인토스 (로컬 빌드 + 콘솔 업로드)"]
        AitBuild["appsInTossApp: npm ci && npm run build"]
        AitFile["bandalart.ait 생성 (Wasm + JS + SQLite worker)"]
        AitConsole["앱인토스 콘솔 업로드 -> QR 테스트 -> 검토 요청"]

        AitBuild --> AitFile --> AitConsole
    end

    Main --> ReleaseCD
    Main --> ListingLocal
    Main --> PlayScreenshots
    Main --> AitBuild
```

---

## 2. Release CD 상세 파이프라인 (Android / iOS)

`release-cd.yml`은 `concurrency.group = release-cd`를 사용해 동시 실행으로 인한 Play edit 충돌을 막고, `main` 최신 SHA와 일치하지 않으면 즉시 중단한다.

```mermaid
sequenceDiagram
    actor Dev as 개발자 / 에이전트
    participant GHA as GitHub Actions (release-cd.yml)
    participant FL as Fastlane (Fastfile)
    participant Play as Google Play API
    participant ASC as App Store Connect API

    Dev->>GHA: workflow_dispatch (target, confirm_release=true)
    GHA->>GHA: guard (main ref, 입력값 검증)

    par Android (target=android or both)
        GHA->>GHA: Secret 복원 (upload keystore, Play SA JSON, Supabase)
        GHA->>FL: bundle exec fastlane android internal
        FL->>FL: verify_ci_source! + libs.versions.toml 버전 계산
        FL->>Play: play_next_version_code.py (기존 최대 versionCode 대조)
        FL->>FL: Release AAB 빌드 + validate_play_aab.py (광고ID/리소스/노트 검증)
        FL->>Play: Gradle Play Publisher 업로드 (internal / completed)
        FL->>Play: 업로드 track, status, updatePriority 재검증
        GHA->>GHA: always() 임시 credential 삭제
    and iOS (target=ios or both)
        GHA->>GHA: 캐시 복원 (Konan/SPM, DerivedData, KMP Frameworks)
        GHA->>GHA: Secret 복원 (p12, 본앱/위젯 profile, ASC p8, Supabase)
        GHA->>FL: bundle exec fastlane ios beta
        FL->>FL: verify_ci_source! + profile/App Group/서명 검증
        FL->>ASC: 최신 build 번호 조회 -> +1 적용 (Info.plist 마케팅 버전 유지)
        FL->>FL: Xcode Archive + IPA 내부 본앱/위젯 plist 및 광고 모드 검증
        FL->>ASC: TestFlight 업로드 + what_to_test.txt 반영 + 빌드 등록 확인
        GHA->>GHA: always() 키체인/프로파일/임시 파일 삭제 + 캐시 저장
    end
```

---

## 3. 스토어 등록정보 & 스크린샷 분리 흐름

바이너리 심사와 스토어 문구·이미지 수정을 분리해, 불필요한 바이너리 재심사를 막고 기준본 드리프트를 차단한다.

```mermaid
flowchart LR
    Edit["fastlane/metadata/listing/aso-ko-proposal.json 수정"]
    Validate["fastlane android/ios validate_listing (로컬 전용)"]
    Approve{"사용자 최종 승인"}
    Stage["fastlane upload_listing confirm:stage app:... version:..."]
    Verify["원격 텍스트 == 기준본(android.json / ios.json) 검증"]
    Apply["Play 반영(자동 심사 제출) / ASC 편집 가능 버전 PATCH"]
    Console["Play 심사 후 자동 공개 / ASC 콘솔 검토 후 제출"]

    Edit --> Validate --> Approve
    Approve -->|"승인"| Stage --> Verify --> Apply --> Console
    Verify -->|"불일치(드리프트)"| Stop["즉시 중단 및 원격 재확인"]
```

---

## 4. 플랫폼별 배포 요약

| 항목 | Android (Google Play) | iOS (App Store) | 앱인토스 (Web) |
| --- | --- | --- | --- |
| 실행 진입점 | `release-cd.yml` (`target=android`) | `release-cd.yml` (`target=ios`) | 로컬 `appsInTossApp/npm run build` |
| Fastlane lane | `fastlane android internal` | `fastlane ios beta` | 미사용 |
| 버전 단일 소스 | `gradle/libs.versions.toml` | `iosApp/iosApp/Info.plist` | `WebPlatformBindings.kt` (`WEB_APP_VERSION`) |
| 배포 환경 | `android-internal` | `ios-testflight` | 로컬 + 앱인토스 콘솔 |
| 최종 출시 | Play Console에서 프로덕션 승격 | App Store Connect에서 심사 제출 | 앱인토스 콘솔에서 검토 요청 |
| 텍스트/이미지 | `upload_listing` / `play-store-screenshots.yml` | `upload_listing` (편집 가능 버전 필요) | 앱인토스 콘솔 직접 입력 |
