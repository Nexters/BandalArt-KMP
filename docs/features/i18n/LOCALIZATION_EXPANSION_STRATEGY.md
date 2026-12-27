# 앱 다국어 지원 8개 언어 확장 전략

- 관련 이슈: [#560](https://github.com/Nexters/BandalArt-KMP/issues/560)
- 브랜치: `feat/localization-expansion`

## 배경과 목표

기존 BandalArt 앱은 한국어(`ko`), 영어(`en`), 일본어(`ja`) 3개 언어를 지원하고 있었다. 글로벌 사용자 유입 확대를 위해 아래 5개 언어를 추가해 총 **8개 언어**를 지원한다.

| 구분 | 언어 | `core:common` `Language` | Android / Compose Resources | iOS `.lproj` / `CFBundleLocalizations` |
| --- | --- | --- | --- | --- |
| 기존 | 한국어 | `KOREAN` | `values` (`designsystem`, `androidApp`) / `values-ko` (`composeApp`) | `ko` |
| 기존 | 영어 | `ENGLISH` | `values-en` (`designsystem`, `androidApp`) / `values` (`composeApp`) | `en` |
| 기존 | 일본어 | `JAPANESE` | `values-ja` | `ja` |
| 추가 | 중국어 번체 | `CHINESE_TRADITIONAL` | `values-b+zh+Hant` (`designsystem`은 `values-zh-rTW`·`rHK`·`rMO` 추가) | `zh-Hant` |
| 추가 | 중국어 간체 | `CHINESE_SIMPLIFIED` | `values-b+zh+Hans` (`designsystem`은 `values-zh` 추가) | `zh-Hans` |
| 추가 | 스페인어 | `SPANISH` | `values-es` | `es` |
| 추가 | 독일어 | `GERMAN` | `values-de` | `de` |
| 추가 | 프랑스어 | `FRENCH` | `values-fr` | `fr` |

## 리소스 qualifier 및 로케일 매핑 규칙

- Compose Multiplatform 1.13.0(`ScriptQualifier`, `expandBcpQualifier`)과 Android API 29+(BCP-47) 모두 `values-b+zh+Hant`, `values-b+zh+Hans`를 공식 지원한다.
- 다만 Compose Resources는 스크립트가 없는 `zh`, `zh-CN`, `zh-TW` 등에서 `Hans`와 `Hant`가 모두 맞는다고 보고 예외를 던져 앱이 종료된다. 그래서 `designsystem`에는 간체를 `values-zh`에, 번체를 `values-zh-rTW`·`values-zh-rHK`·`values-zh-rMO`에도 똑같이 둔다. 문구를 고칠 때는 함께 고치며, `LocalizationResourcesParityTest`가 내용이 같은지 확인한다.
- `core:common`의 `Language.fromLanguageTag(languageTag)` / `Language.fromLocale(language, script, region)` 공통 매핑 함수를 통해 Android(`JavaLocale.getDefault()`)와 iOS(`NSLocale.preferredLanguages()`)가 지역 변형(`ko-US`, `ja-US`, `zh-TW`, `zh-HK`, `zh-MO`, `zh-Hant-TW`, `zh-CN`, `zh-SG`, `zh-Hans-CN`, `es-MX`, `es-419`, `de-AT`, `de-CH`, `fr-CA` 등)을 일관되게 해석한다.
- 미지원 언어(예: `it`, `no`, `nb`)는 `Language.ENGLISH`로 폴백한다.

## 코드 및 UI 로컬라이제이션 범위

1. **날짜·시간 포맷**
   - `core:common` `toFormatDate` / `toStringLocalDateTime`:
     - `KOREAN`: `~2025년 4월 15일` / `2025년 4월 15일`
     - `JAPANESE`: `~2025年 4月 15日` / `2025年 4月 15日`
     - `CHINESE_TRADITIONAL`, `CHINESE_SIMPLIFIED`: `~2025年4月15日` / `2025年4月15日`
     - `ENGLISH`: `~2025, 4/15` / `2025, 4/15`
     - `SPANISH`, `FRENCH`: `~15/4/2025` / `15/4/2025`
     - `GERMAN`: `~15.4.2025` / `15.4.2025`
   - `feature:home` `DeadlineReminderTimeRow.toReminderTimeText`:
     - `KOREAN`: `오전/오후 h:mm`
     - `ENGLISH`: `h:mm AM/PM`
     - `JAPANESE`: `午前/午後h:mm`
     - `CHINESE_TRADITIONAL`, `CHINESE_SIMPLIFIED`: `上午/下午 h:mm`
     - `SPANISH`, `GERMAN`, `FRENCH`: 24시간제 `HH:mm`
2. **셀 제목 최대 길이 (`HomePresenter`)**
   - CJK 전각 언어(`KOREAN`, `JAPANESE`, `CHINESE_TRADITIONAL`, `CHINESE_SIMPLIFIED`): 15자
   - 라틴 문자 언어(`ENGLISH`, `SPANISH`, `GERMAN`, `FRENCH`): 24자
3. **템플릿 10종 로컬라이제이션 (`BandalartTemplateCatalog`)**
   - `core:domain`의 순수 Kotlin 경계를 유지하기 위해 `BandalartTemplateLanguage` enum을 두고 8개 언어 전체(`ko`, `en`, `ja`, `zh-Hant`, `zh-Hans`, `es`, `de`, `fr`)에 대한 10종 템플릿(제목, 한 줄 요약, 세부 목표, 태스크)을 제공한다.
   - `DefaultBandalartRepository`는 현재 로케일에 맞는 템플릿으로 원자 생성하고, `BandalartListBottomSheet`는 현재 로케일의 템플릿 제목과 요약을 표시한다.
   - 모든 템플릿 셀 제목은 해당 언어의 최대 길이 제한(CJK 15자, 라틴 24자) 이내를 테스트로 강제한다.
4. **이모지 카탈로그 (`FluentEmojiCatalog`)**
   - `fluent_emoji_catalog.json`의 바이너리 크기 증가를 피하기 위해 기존 CLDR 데이터(`en`, `ko`, `ja`)를 유지하고, 신규 5개 언어의 접근성 `displayName`은 영문 `cldrName`으로 폴백한다.
5. **플랫폼 리소스**
   - `core/designsystem/src/commonMain/composeResources/values-*/strings.xml` (235 keys)
   - `androidApp/src/main/res/values-*/strings.xml` (29 keys)
   - `composeApp/src/androidMain/res/values-*/strings.xml` (11 keys)
   - `iosApp/iosApp/Info.plist` (`CFBundleLocalizations`), `iosApp/iosApp.xcodeproj/project.pbxproj` (`knownRegions`, `InfoPlist.strings` variant group)
   - `iosApp/<lang>.lproj/InfoPlist.strings` (`CFBundleDisplayName`, `NSUserTrackingUsageDescription`, `NSPhotoLibraryAddUsageDescription`)
   - `iosApp/iosApp/<lang>.lproj/Localizable.strings` (7 keys)
   - `iosApp/BandalartWidget/<lang>.lproj/Localizable.strings` (20 keys)

## 노르웨이어(`no`) 감사 및 정리 계획

전수 조사 결과 앱 코드, Android 리소스, Compose 리소스, iOS `Info.plist` 및 Xcode 프로젝트(`project.pbxproj`)에는 노르웨이어(`no`/`nb`/`nn`) 흔적이 없다.

유일하게 남아 있는 곳은 App Store Connect 현재 라이브 베이스라인 스냅샷인 `fastlane/metadata/listing/ios.json`의 `"no"` 항목(한국어 문구가 복사된 상태)이다.

- **현재 보류 사유**: App Store Connect에서 iOS `1.11.0`이 심사 중이므로 현재 버전에서는 언어 삭제가 불가능하며, `scripts/store_listing.py`의 원격 베이스라인 검증(`verify_baseline`)과 일치해야 한다.
- **다음 버전 정리 절차 (`1.12.0` 등 다음 `PREPARE_FOR_SUBMISSION` 버전)**:
  1. App Store Connect에서 노르웨이어(`no`) 로컬라이제이션 삭제
  2. App Store Connect와 Google Play Console에 신규 5개 언어 스토어 메타데이터 및 릴리스 노트 등록
  3. `fastlane/metadata/listing/ios.json`에서 `"no"` 제거 및 8개 언어 베이스라인 동기화

## 검증 기준

- 모든 리소스 파일(Compose Resources, Android, ComposeApp, iOS `InfoPlist.strings`, iOS App `Localizable.strings`, iOS Widget `Localizable.strings`)의 키 누락 0건, 포맷 지정자(`%1$s`, `%1$d`, `%@`, `%ld`, `%lld`, `%%`) 100% 일치 검증
- `core:common`, `core:domain`, `core:data`, `core:ui`, `feature:home`, `androidApp` 단위 테스트 및 `scripts/tests/test_ios_widget_project.py` 통과
- `detekt`, `:androidApp:lintDebug`, `:androidApp:assembleDebug`, iOS 프레임워크 링크 통과
