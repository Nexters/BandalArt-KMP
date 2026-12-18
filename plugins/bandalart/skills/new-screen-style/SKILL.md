---
name: new-screen-style
description: BandalArt에 새 화면·바텀시트를 만들거나 화면 레이아웃을 크게 바꾸기 전에 기존 타이포그래피, 텍스트 색과 간격을 맞춘다.
---

# BandalArt 신규 화면 스타일

코드를 쓰기 전에 가장 비슷한 화면과 공통 컴포넌트를 먼저 연다. 작업 계획에 **제목·본문·보조 문구의 스타일/색 역할, 화면 좌우 여백, 섹션과 내부 간격**만 적고 구현한다. 기존 화면 전체를 새 규칙에 맞춰 고치는 작업은 별도다.

- **글꼴:** 화면의 `BandalartTheme` → `MaterialTheme.typography`를 사용한다. [Theme.kt](../../../../core/designsystem/src/commonMain/kotlin/com/nexters/bandalart/core/designsystem/theme/Theme.kt)와 [Type.kt](../../../../core/designsystem/src/commonMain/kotlin/com/nexters/bandalart/core/designsystem/theme/Type.kt)가 [Font.kt](../../../../core/designsystem/src/commonMain/kotlin/com/nexters/bandalart/core/designsystem/theme/Font.kt)의 Pretendard를 연결한다. 제목은 `headlineSmall` 또는 `title*`, 본문은 `body*`, 짧은 라벨은 `label*`에서 화면의 역할에 맞게 고른다. 개별 `TextStyle`에서 글꼴을 다시 지정하지 않는다. 온보딩처럼 확정된 크기나 행간이 있으면 [OnboardingText.kt](../../../../feature/onboarding/src/commonMain/kotlin/com/nexters/bandalart/feature/onboarding/OnboardingText.kt)처럼 공통 표현에 테마 스타일을 `copy`하고 글꼴을 상속한다. 22/15sp는 온보딩 예시이지 전역 기준이 아니다.
- **색:** 배경 위 주요 텍스트는 `onBackground`, 카드의 기본 텍스트는 `onSurface`, 보조 텍스트는 `onSurfaceVariant`를 출발점으로 삼는다. 실제 표면과 대비를 확인하고, 액션의 전경은 해당 컴포넌트/표면의 색 역할을 유지한다. 화면별 `Gray*`, 임의 HEX 및 투명도 더하기로 텍스트 위계를 만들지 않는다. 회색 팔레트 값은 테마에서 관리한다.
- **간격:** 인접 화면의 좌우 기준선을 맞추고, 같은 역할에 같은 간격을 준다. 4dp 단위의 8/12/16/24/32dp를 기본 후보로 사용한다. 예를 들어 [템플릿 소개](../../../../feature/onboarding/src/commonMain/kotlin/com/nexters/bandalart/feature/onboarding/OnboardingTemplatesPage.kt)는 좌우 24dp, 카드 안 16dp, 항목 사이 12dp다. 이 화면의 상단 50dp처럼 의도된 레이아웃 값이나 시스템 인셋은 별개다. 패딩을 중복 적용하거나 내용이 긴 화면을 고정 높이로 잘라내지 않는다.

## 완료 전 짧은 확인

- 변경 화면과 인접 화면의 제목·보조 문구 위계와 좌우 기준선이 이어지는지 라이트·다크에서 확인한다.
- 좁은 화면에서 긴 현지화 문구가 줄바꿈되고 마지막 내용과 액션에 닿는지 확인한다. 시스템 글자 확대가 적용된다고 가정하지 말고 화면의 실제 렌더링을 기준으로 기록한다.
- iOS 일본어 문구(가나와 한자 혼합)를 확인한다. Pretendard 미지원 글리프가 실제로 어떤 글꼴로 대체되는지 단정하지 않는다. 글자 누락, 글꼴 굵기·행간 불일치나 잘림이 있으면 해당 화면에서 재현을 남기고 전역 글꼴 교체는 별도로 다룬다. iOS에서 확인하지 못했으면 미검증으로 표시한다.
