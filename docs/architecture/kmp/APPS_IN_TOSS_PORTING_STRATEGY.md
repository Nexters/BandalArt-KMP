# 앱인토스 이식 전략

조사 기준일: 2026-12-27, 기준 코드: `main` 607fb9ec (Android 2.9.2 / iOS 1.10.2)

> 이 문서는 최초 이식 계획이다. 현재 구현과 실제 빌드/SDK 분석은 [앱인토스 실행 가이드](APPS_IN_TOSS_RUNTIME_GUIDE.md)를 참조한다.

## 결론

- 확인한 정책에서 목표 관리 앱을 막는 조항은 찾지 못했다.
- 현재 코드에는 웹 타깃이 없어 그대로는 올릴 수 없다. 웹 타깃을 추가하고 저장소·광고·플랫폼 코드를 웹용으로 채워야 한다.
- 최소 화면은 PC 브라우저에서 `js`·`wasmJs` 모두 한글 표시와 입력이 된다. 실제 토스 앱 WebView에서 안정적으로 뜨는지는 아직 검증하지 않았다. 화면을 모두 옮기기 전에 이것부터 확인한다.

## 결정

| 항목 | 결정 | 이유 |
| --- | --- | --- |
| 타깃 | `js` + `wasmJs` | WasmGC는 Safari 18.2부터 지원된다. 앱인토스 샌드박스의 최소 버전은 iOS 16이라 `wasmJs`만으로는 구형 iOS에서 열리지 않는다 |
| 호스트 | 별도 웹 앱 모듈 | Android/iOS 앱에 앱인토스 SDK가 섞이지 않게 한다 |
| SDK | `io.github.l2hyunwoo:apps-in-toss-sdk:1.0.0` | Kotlin 2.5.0 이상이 필요하다. 토스 공식 SDK가 아닌 커뮤니티 SDK다 |
| Compose Multiplatform | 1.10.3 → 1.12.2 | 1.10.3은 Wasm에서 글꼴을 읽다가 `wasmExports is not defined` 오류가 나 한글이 깨진다. 1.12.2에서는 정상 표시된다 |
| 첫 출시 범위 | 5×5 반다라트 생성·편집·완료 | 백업·위젯·알림·인앱 업데이트는 뺀다 |

## 의존성 대응

| 의존성 | 웹 지원 | 대응 |
| --- | --- | --- |
| Circuit, Metro, Coil, Compottie, compose-hig, capsule, balloon, Supabase, Ktor | 있음 | 그대로 사용 |
| Room 2.7.2, sqlite-bundled 2.5.0 | 없음 | 세 플랫폼 모두 [Room 3로 이전](ROOM3_MIGRATION_STRATEGY.md) |
| DataStore 1.1.4 | 없음 | 1.3.0으로 올리고 웹은 localStorage 저장소 사용 |
| Firebase Crashlytics 2.1.0 | 없음 | 웹에서는 제외 |
| Firebase Analytics 2.1.0 | js만 | 웹에서는 제외 |
| cmptoast, landscapist-coil3 | wasm만 (최신 버전도 js 없음) | 사용처가 적으므로 직접 구현 또는 Coil로 교체 |
| jindong 1.1.0 | 없음 | 웹 구현은 비우거나 SDK 햅틱으로 교체 |

웹 지원 여부는 Maven에 배포된 Gradle 모듈 메타데이터로 확인했다. 실제 컴파일 결과는 단계별로 확인한다.

## 정책 대조

Google Play·App Store와 비교한 전체 허용 범위는 [플랫폼별 기능 허용 범위 가이드](PLATFORM_FEATURE_POLICY_GUIDE.md)를 따른다.

| 현재 기능 | 정책 | 대응 |
| --- | --- | --- |
| AdMob 배너·보상형 광고 | 외부 광고망 금지. 2026-12-26부터 자연 유입 방문자 500명을 모아야 광고 생성 가능 | 첫 출시는 광고 없이 진행 |
| 광고 시청 후 표 추가 | 보상형 광고 형식은 제공하지만 광고 소비와 보상을 직접 연결하는 구조는 금지로 적혀 있다 | 광고 없이 표를 추가할 수 있게 하고, 광고 도입 전 토스에 문의 |
| Room·DataStore 로컬 저장 | 다시 접속해도 데이터가 유지돼야 한다. 앱인토스 저장소는 토스 앱을 삭제하면 함께 지워진다 | 저장 방식을 실기기에서 확인하고 안내 문구 검토 |
| Supabase 백업 | 로그인은 토스 로그인만 허용, 사업자 등록 필요 | 첫 출시에서 제외 |
| Firebase Analytics | 문서에 허용이 명시된 도구는 GA4와 Amplitude | 제외하거나 허용 도구로 교체 |
| 인앱 업데이트 안내 | 자사 앱 설치 유도 금지 | 제거 |
| 이미지 저장·공유 | 자사 웹사이트로 가는 공유 링크 금지, `intoss://` 사용 | SDK 파일 저장·공유로 교체 |
| 자체 뒤로가기 버튼 | 앱인토스 내비게이션 바와 중복 금지 | 웹에서는 숨김 |
| 다크 테마 | 라이트 모드 기준 | 라이트로 고정하고 설정 숨김 |
| 마감 알림 | 푸시는 기능성만 가능하고 문구 검수와 사용자 동의가 필요 | 첫 출시에서 숨김 |

확인한 문서 범위의 판단이며, 최종 승인 여부는 토스 검토에서 정해진다. 제작자는 넥스터즈 이름과 로고 없이 등록한다.

## 단계와 검증

1. Kotlin 2.5.0, Compose 1.12.2 업그레이드 → Android 빌드, `allTests`, iOS 빌드 통과
2. 최소 웹 앱을 `.ait`로 묶어 토스 앱에서 실행 → 실기기 Android/iOS에서 흰 화면 없이 표시
3. 공통 모듈에 `js`·`wasmJs` 추가와 `expect` 18개 구현 → 웹 컴파일 통과
4. 저장소 교체 → 앱을 다시 열어도 데이터 유지
5. 앱인토스 정책 대응 → 비게임 출시 가이드 항목 확인
6. 콘솔 업로드, QR 테스트, 검토 요청, 출시

2단계에서 실행되지 않거나 지나치게 느리면 3단계로 넘어가지 않고 방식을 다시 정한다.

## 참고

- [앱인토스 비게임 출시 가이드](https://developers-apps-in-toss.toss.im/checklist/app-nongame)
- [앱인토스 광고 운영 정책](https://developers-apps-in-toss.toss.im/guide/monetization/in-app-ad)
- [앱인토스 콘솔 가이드](https://developers-apps-in-toss.toss.im/guide/operation/console-workspace)
- [Safari 18.2의 WasmGC 지원](https://webkit.org/blog/16301/webkit-features-in-safari-18-2/)
- [apps-in-toss-cmp-sdk v1.0.0](https://github.com/l2hyunwoo/apps-in-toss-cmp-sdk/releases/tag/v1.0.0)
