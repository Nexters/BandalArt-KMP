# 앱인토스 화면 공유 전략

조사 기준일: 2026-12-27

> 현재 구현과 플랫폼 차이는 [앱인토스 실행 가이드](APPS_IN_TOSS_RUNTIME_GUIDE.md)를 참조한다.

## 배경

앱인토스 모듈은 현재 저장소 동작만 확인하는 임시 화면을 띄운다. 실제 화면은 `feature/*`와 `composeApp`의 `commonMain`에 있으므로, 복사하지 않고 두 웹 타깃(`js`, `wasmJs`)을 추가해 그대로 공유한다.

## 결정

| 대상 | 공통 코드에서 막히는 이유 | 처리 |
| --- | --- | --- |
| 토스트(cmptoast) | `js` 산출물 없음 | `expect/actual`로 분리하고 웹은 최소 구현 |
| 진동(jindong) | 웹 산출물 없음 | `expect/actual`로 분리하고 웹은 동작 없음 |
| 완료 이미지(landscapist) | `js` 산출물 없음 | `expect/actual`로 분리하고 웹은 이미 쓰는 coil3 사용 |
| Firebase 분석 | `wasmJs` 산출물 없음 | Android·iOS 소스셋으로 옮기고 웹은 동작 없음 |

Android와 iOS의 `actual`은 기존 라이브러리와 동작을 유지한다. 기본 소스셋 계층을 깨지 않도록 수동 `dependsOn`은 추가하지 않는다.

## 웹 연결

- `PlatformBindings`를 웹에서 구현하고 `createAppGraph` → `BandalartApp` 순서로 호출한다.
- 광고, 알림, 위젯, 추적 권한은 기존 `NoOp`·`Unsupported` 구현을 쓴다. 백업은 빈 `BackupApiConfig`로 비활성화한다.
- 인앱 업데이트는 웹에서 실행하지 않는다. 앱 활성 상태는 `visibilitychange`, 동작 줄이기는 `prefers-reduced-motion`으로 확인한다.
- 리소스 전체가 약 15MB이므로 웹 번들에는 필요한 한글 폰트만 줄여서 넣는다.

## 확인할 위험

- 보상형 광고의 `NoOp` 구현은 항상 실패를 돌려준다. 추가 반다라트 생성이 막히는지 확인한다.
- 이미지 공유는 웹에서 아직 경고 로그만 남긴다.

## 순서와 검증

1. `complete` → `home` → `onboarding` → `backup`·`splash` → `composeApp`: 모듈마다 두 웹 타깃 컴파일
2. `appsInTossApp`의 임시 화면 교체: 브라우저에서 생성, 편집, 새로고침 후 유지 확인
3. 스토어 앱 회귀 확인: Android 테스트·lint·빌드, iOS 프레임워크 링크

## 되돌리기

웹 타깃과 웹 `actual`을 제거하고 분리한 의존성을 `commonMain`으로 되돌린다. 저장 데이터 형식은 바뀌지 않는다.
