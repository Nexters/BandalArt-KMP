# 플랫폼별 기능 허용 범위 가이드

Google Play, App Store, 앱인토스에 올리는 반다라트가 각각 어떤 기능을 넣을 수 있는지 정리한다. 기능을 추가하거나 플랫폼 분기를 만들 때 먼저 확인한다.

- 정책 확인일: 2026-12-27 (푸시알림 항목 2026-12-28 재확인). 정책은 바뀌므로 출시 전에 [출처](#출처)를 다시 확인한다.
- 문서를 읽고 내린 판단이다. 최종 승인 여부는 각 플랫폼 심사에서 정해진다.
- 앱인토스 이식 순서와 기술 대응은 [앱인토스 이식 전략](APPS_IN_TOSS_PORTING_STRATEGY.md)에서 다룬다.

## 한눈에 보기

| 구분 | Google Play·App Store | 앱인토스 |
| --- | --- | --- |
| 실행 형태 | 설치형 앱 | 토스 앱 안 WebView에서 실행되는 미니앱 |
| 산출물 | AAB / IPA | `.ait` |
| 광고·결제·로그인 | 정책 안에서 외부 SDK 선택 가능. 디지털 상품 결제는 스토어 결제가 기본 | 토스가 제공하는 방식만 가능 |
| 다른 앱·웹으로 이동 | 대체로 가능 | 자사 앱 설치 유도 금지, 외부 링크는 예외만 허용 |
| 이용자 | 스토어 연령 등급에 따름 | 만 19세 이상 |

## 기능별 허용 범위

- **가능**: 일반적인 권한·고지 의무만 지키면 된다.
- **조건부**: 적힌 조건을 채워야 한다.
- **금지**: 정책 문서가 막는다.
- **미확인**: 공개 문서에서 근거를 찾지 못했다. 가능하다는 뜻이 아니다.

| 기능 | Google Play | App Store | 앱인토스 | 앱인토스 첫 출시 |
| --- | --- | --- | --- | --- |
| AdMob 등 외부 광고망 | 가능 | 가능. 추적하려면 ATT 동의 필요 | **금지** | 제외 |
| 플랫폼 자체 광고 | 해당 없음 | 해당 없음 | 조건부: 사업자·정산 정보, 자연 유입 500명 | 제외 |
| 광고 보고 표 추가 | 가능 | 가능 | 조건부: 보상형 광고는 있으나 우리 방식은 토스에 문의 필요 | 광고 없이 바로 추가 |
| 위젯·알림 안의 광고 | **금지** | **금지** | 해당 없음 | 제외 |
| 디지털 상품 결제 | 조건부: Play 결제가 기본 | 조건부: 인앱 구매가 기본 | 조건부: 앱인토스 인앱결제만, 사업자 필요 | 현재 앱에도 없음 |
| 로그인 | 가능. 계정을 만들면 앱과 웹에 삭제 경로 필요 | 가능. 앱 안 계정 삭제, 소셜 로그인 시 대안 제공 | 조건부: 토스 로그인만 | 로그인 없이 사용 |
| 클라우드 백업 | 가능 | 가능 | 조건부: 자체 로그인은 불가 | 제외 |
| 기기 저장 | 가능 | 가능 | 가능. 토스 앱을 지우면 함께 삭제 | 포함, 실기기 확인 필요 |
| 마감·회고 알림 | 가능. 정확한 알람 권한은 조건부 | 가능 | 조건부: 기능성 푸시만, API 또는 콘솔 발송, 문구 검수·사용자 신청형 동의. 로컬 알림 미확인 | 제외 |
| 홈 화면 위젯 | 가능 | 가능. 앱 기능과 관련된 내용만 | 미확인 | 제외 |
| 인앱 업데이트 안내 | 가능. Play 밖에서 받는 업데이트는 금지 | 별도 규정 미확인 | 설치 유도는 **금지**. 미니앱은 콘솔에서 새 버전 출시 | 제외 |
| 이미지 저장 | 가능 | 가능. 사진 권한은 필요한 만큼만 | 가능: `File.saveBase64` | SDK 연결은 있으나 공유 메뉴 숨김 |
| 공유 | 가능 | 가능 | 조건부: `intoss://` 링크만, 자사 웹 링크 금지 | 메뉴 제외 |
| 메일 문의 | 가능 | 가능 | 미확인. 콘솔에 문의 이메일 등록 | 앱 안 메뉴 제외 |
| 사용 분석 | 가능. 데이터 보안 양식 작성 | 가능. 개인정보 라벨 작성 | 조건부: GA4·Amplitude 허용, 세션 리플레이 금지 | 제외 또는 교체 |
| 오류 수집(Crashlytics) | 가능 | 가능 | 미확인 | 제외 |
| 리뷰 요청 | 조건부: Play In-App Review 규칙 준수 | 조건부: Apple API만 | 가능: `requestReview()` | 현재 앱에도 없음 |
| 다크 테마 | 가능 | 가능 | **금지**: 라이트 모드 기준 | 라이트 고정 |
| 햅틱 | 가능 | 가능 | 가능 | 웹 no-op |
| 자사 다른 앱 홍보 | 별도 규정 미확인 | 가능. 설치를 기능 조건으로 걸 수 없음 | **금지** | 제외 |

"앱인토스 첫 출시"의 제외는 정책 금지와 다르다. 조건부 기능은 요건을 갖춘 뒤 다시 검토할 수 있다.

## 스토어 앱 설치 유도 금지

미니앱을 기존 스토어 앱의 홍보 창구로 쓸 수 없다. 앱인토스는 이용 중에 별도 앱 설치를 권하는 모든 행위를 막으며, 어기면 노출이나 운영이 제한될 수 있다.

미니앱에 넣지 않는다.

- 스토어 링크, 다운로드 페이지, 설치 배너와 QR
- "앱에서는 위젯·알림도 쓸 수 있어요"처럼 스토어 앱의 기능이나 혜택을 내세우는 문구
- 자사 웹사이트로 가는 공유 링크나 이미지 속 스토어 안내
- 같은 워크스페이스의 다른 미니앱으로 보내는 안내

빠진 기능은 메뉴째 숨긴다. "앱에서만 지원해요" 같은 안내도 설치 유도로 볼 수 있어 쓰지 않는다.

콘솔에 등록한 기능은 미니앱 안에서 끝까지 쓸 수 있어야 한다. 스토어 앱의 기능을 모두 옮길 필요는 없으므로 소개 문구에는 미니앱에서 되는 기능만 적는다.

## 현재 앱의 플랫폼 차이

| 기능 | Android | iOS |
| --- | --- | --- |
| 배너·보상형 광고 | 있음 | 있음 |
| 종료 확인 창의 네이티브 광고 | 있음 | 없음 |
| 광고 추적 동의(ATT) | 해당 없음 | 있음 |
| 인앱 업데이트 | 있음 | 없음 |
| 홈 화면 위젯 | Glance | WidgetKit |
| 마감·주간 회고 알림 | 있음 | 있음 |
| 클라우드 백업, 이미지 저장·공유, 메일 문의 | 있음 | 있음 |

플랫폼 구현은 [`PlatformBindings`](../../../composeApp/src/commonMain/kotlin/com/nexters/bandalart/di/metro/AppGraph.kt)로 주입한다. 앱인토스도 같은 자리에 자체 구현이나 빈 구현을 넣고, 빈 구현을 넣은 기능은 화면에서도 숨긴다.

## 위험과 확인이 필요한 항목

- **Android 종료 확인 창 광고**: 뒤로가기로 여는 [종료 확인 창](../../../androidApp/src/main/kotlin/com/nexters/bandalart/ads/AndroidExitDialogHost.kt)에 네이티브 광고가 있다. Google Play는 홈 버튼이나 앱 종료용 기능이 띄우는 광고를 위반 사례로 든다. 전면 광고는 아니어서 위반이라고 단정할 수 없지만 위험은 있다. 2026-12-27에 위험을 알고 유지하기로 결정했으며, Play에서 정책 경고를 받으면 이 광고부터 확인한다. 정책 대조와 후속 작업은 [#557](https://github.com/Nexters/BandalArt-KMP/issues/557)에서 다룬다.
- **앱인토스 보상형 광고**: 광고를 보면 표를 추가해 주는 방식이 가능한지 토스에 문의한다.
- **`home_share_url` 문구**: 링크가 들어가는 공유 문구가 리소스에 남아 있다. 현재 Kotlin 코드에서는 쓰지 않으며, 미니앱에서 쓰게 되면 `intoss://` 링크만 넣는다.

## 출처

**앱인토스**

- [서비스 오픈 정책](https://developers-apps-in-toss.toss.im/guide/undefined.md): 설치 유도, 외부 링크, 로그인·결제·광고, 분석 도구
- [비게임 출시 체크리스트](https://developers-apps-in-toss.toss.im/checklist/app-nongame.md): 라이트 모드, 공유 링크, 데이터 유지
- [인앱 광고](https://developers-apps-in-toss.toss.im/guide/monetization/in-app-ad.md), [인앱결제](https://developers-apps-in-toss.toss.im/guide/monetization/in-app-payment.md)
- [스마트 메시지](https://developers-apps-in-toss.toss.im/guide/marketing/smart-message.md), [저장소](https://developers-apps-in-toss.toss.im/documentation/common/file-storage/storage.md), [파일 저장](https://developers-apps-in-toss.toss.im/documentation/sdk/domains-api/file/file.savebase64.md)
- [공유 링크](https://developers-apps-in-toss.toss.im/documentation/common/growth/share/miniapp-share-link.md), [리뷰 요청](https://developers-apps-in-toss.toss.im/documentation/common/growth/review.md), [햅틱](https://developers-apps-in-toss.toss.im/documentation/sdk/domains-api/device/device.triggerhaptic.md)
- [워크스페이스와 이용 연령](https://developers-apps-in-toss.toss.im/guide/operation/console-workspace.md)

**App Store**

- [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/): 광고 2.5.18, 위젯 2.5.16, 결제 3.1.1, 앱 홍보와 보상 3.2, 로그인 4.8, 개인정보 5.1, 리뷰 5.6.1
- [앱 안 계정 삭제](https://developer.apple.com/support/offering-account-deletion-in-your-app/)

**Google Play**

- [광고 정책](https://support.google.com/googleplay/android-developer/answer/9857753), [보상형 광고](https://support.google.com/googleplay/android-developer/answer/12271244)
- [결제 정책](https://support.google.com/googleplay/android-developer/answer/9858738), [계정 삭제](https://support.google.com/googleplay/android-developer/answer/13327111), [사용자 데이터](https://support.google.com/googleplay/android-developer/answer/10144311)
- [정확한 알람 등 민감한 권한](https://support.google.com/googleplay/android-developer/answer/16558241), [인앱 업데이트](https://developer.android.com/guide/playcore/in-app-updates), [인앱 리뷰](https://developer.android.com/guide/playcore/in-app-review)
