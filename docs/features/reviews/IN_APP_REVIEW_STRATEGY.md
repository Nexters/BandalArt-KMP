# 인앱 리뷰 요청 전략

- 작성일: 2026-12-28
- 관련 이슈: #574
- 대상 플랫폼: Android (Google Play In-App Review), iOS (`SKStoreReviewController`), Web/앱인토스 (No-Op)

## 배경 및 목표

스토어 평점은 높지만 리뷰 수가 적어 신규 설치 전환에 병목이 있다. 사용자가 가장 강한 성취감을 느끼는 시점에 OS 네이티브 인앱 리뷰 API를 비침습적으로 호출해 리뷰 작성을 유도하되, 반복 노출로 인한 피로도와 OS 쿼터 소진을 방지한다.

## 트리거 정책

### 1단계 (완료)
- **트리거**: 반다라트 100% 완성 화면(`CompleteScreen`) 진입
- **지연 시간**: 진입 후 1,800ms 대기 후 요청 (축하 Lottie 애니메이션과 진입 햅틱을 방해하지 않음)
- **충돌 회피**: 이미지 저장/공유 등 다른 사이드이펙트가 진행 중이면 요청을 건너뛴다.

### 2단계 (확장 적용)
- **트리거 1 — 홈 이미지 저장 직후**: `HomeScreen`에서 이미지 저장(`ImageRequest.Save`) 완료 스낵바 노출 후 1,200ms 대기 뒤 요청한다.
- **트리거 2 — 홈 9:16 스토리 공유 직후**:
  - iOS: `UIActivityViewController` 공유 시트 완료(`completed == true`) 직후 600ms 대기 뒤 요청한다(취소 시 미요청).
  - Android: 시스템 공유 시트/외부 앱에서 홈으로 복귀(`ON_RESUME`)한 직후 600ms 대기 뒤 요청한다.
- **충돌 회피**: 바텀시트·다이얼로그·다른 이미지 요청이 열려 있으면 요청을 건너뛴다.

### 후속 검토 (보류)
- 연속 달성 스트릭 마일스톤(예: 3일/7일) 기반 트리거는 사용자가 스트릭 기능을 충분히 인지할 수 있도록 UX를 개선한 뒤 별도 이슈로 검토한다.

## 가드레일

1. **앱 버전당 최대 1회**: `lastRequestedAppVersion == currentAppVersion`이면 요청하지 않는다.
2. **최소 90일 쿨다운**: `nowEpochMillis - lastRequestedAtEpochMillis < 90일`이면 요청하지 않는다(시스템 시계 역행 시에도 안전하게 차단).
3. **네이티브 API 직접 호출**: 별도의 사전 별점 유도 팝업(리뷰 게이팅)을 두지 않는다.
4. **실패 시 무음 폴백**: Activity/WindowScene 부재 또는 API 오류 시 앱 흐름을 방해하지 않고 `false`를 반환하며 쿨다운을 기록하지 않는다.
5. **웹/앱인토스 제외**: `NoOpInAppReviewGateway`로 바인딩해 동작하지 않는다.

## 모듈별 책임

- `core/domain`: `InAppReviewPolicy`, `InAppReviewHistory`, `InAppReviewRepository`
- `core/common`: `InAppReviewGateway`, `NoOpInAppReviewGateway`, `IosInAppReviewGateway` (`iosMain`)
- `core/datastore`: `BandalartDataStore`에 마지막 요청 시각·버전 저장
- `core/data`: `DefaultInAppReviewRepository`
- `androidApp`: `AndroidInAppReviewGateway` (`com.google.android.play:review-ktx`, resumed `Activity` 추적)
- `feature/complete`: `CompletePresenter` / `HandleCompleteEffects` 연동
- `composeApp` / `appsInTossApp`: Metro `PlatformBindings`, `RepositoryBindings`, `AppGraph` 연결

## 성공 기준

- `InAppReviewPolicyTest`, `DefaultInAppReviewRepositoryTest`, `CompletePresenterTest`, `AppGraphTest` 통과
- Android debug 빌드 및 정적 검사 통과
- iOS 시뮬레이터 컴파일/링크 통과
