# 스토어 등록정보 분리 전략

공개 스토어 글과 TestFlight 안내, 스크린샷, 바이너리 배포를 분리한다.
Android/Apple 기준본은 광고 문구를 포함한 공개 필드만 보관한다. 한국어 ASO 제안은
별도 패치이며 기준본이나 배포 lane에서 자동 적용하지 않는다. 공개 Play 페이지 기준본과
개발자 API 편집본이 다르면 먼저 차이를 확인하고 적용을 중단한다.

성공 기준: 기본 실행은 로컬 검증만, 패치는 허용된 필드와 기존 언어만, 스토어 접촉은
명시적으로 적용 옵션을 요청할 때만. 버전 불일치, 심사 중, 편집 가능한 기존 iOS 버전
없음, 기준본 변경을 발견하면 중단한다. 이미지·URL·버전·제출 상태는 쓰지 않는다.

## 검증 및 적용

```sh
bundle exec fastlane android validate_listing
bundle exec fastlane ios validate_listing
```

위 명령에는 계정이 필요하지 않으며 필드명만 표시한다. `aso-ko-proposal.json`은
제안이며, 반영한 뒤에는 기준본도 같은 값으로 갱신한다. Android 기준본은 2026-12-30에 Play에
반영한 문구(ko/en/ja), iOS 기준본은 같은 날 심사 대기 중이던 1.11.3의 ASC 텍스트(ko/en-US/ja)다.
스토어에 추가 등록된 언어는 이 명령으로 만들거나 제거하지 않는다.

승인된 뒤에만 `upload_listing confirm:stage app:<공개 패키지 또는 앱 ID> version:<정확한 버전>`을
각 플랫폼에 실행한다. Android는 기존 `PLAY_SERVICE_ACCOUNT_PATH`를 읽어
프로덕션 완료 릴리스 이름을 확인하고, 한 건의 listing edit을 검증한 뒤 반영한다.
이 앱은 변경이 자동으로 심사에 제출되므로 Android의 `confirm:stage`는 임시 저장이 아니라 게시를 뜻한다. 이미 심사 중인 변경이 있으면
`ERROR_IF_IN_REVIEW`로 중단한다.
동일 서비스 계정으로 배포나 스크린샷 편집이 진행 중이면 동시에 실행하지 않는다.
iOS는 인증된 `asc`와 이미 만들어진 편집 가능 버전이 필요하다. 쓰기 전에 모든 대상
언어와 원래 값을 확인한다. App Store Connect는 여러 PATCH를 원자적으로 적용하지
않으므로 오류가 나면 포털에서 반영된 항목을 먼저 확인한다.

허용 추적 파일은 이 문서, `fastlane/Fastfile`, `fastlane/metadata/listing/*.json`,
`scripts/store_listing.py`와 잠금 파일, 해당 테스트뿐이다. 자격 증명과 App Store Connect 원본 응답,
계정 데이터, 리뷰 정보는 추적하지 않는다.
