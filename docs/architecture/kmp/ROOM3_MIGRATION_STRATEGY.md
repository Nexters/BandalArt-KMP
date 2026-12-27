# Room 3 이전 전략

조사 기준일: 2026-12-27

## 배경

Room 2.7.2는 `js`·`wasmJs`를 지원하지 않아 앱인토스 웹 타깃에서 DB를 쓸 수 없다. 세 플랫폼이 같은 DAO와 스키마를 쓰도록 모두 Room 3로 옮긴다.

## 결정

| 항목 | 현재 | 변경 |
| --- | --- | --- |
| Room | `androidx.room` 2.7.2 | `androidx.room3` 3.0.3 |
| SQLite | 2.5.0 | 2.7.1 |
| DataStore | 1.1.4 | 1.3.0, 공통 코드는 `datastore-preferences-core` 사용 |
| Android·iOS 드라이버 | `BundledSQLiteDriver` | 그대로 |
| 웹 드라이버 | 없음 | `WebWorkerSQLiteDriver` + SQLite Wasm |

- 스키마 버전은 3을 유지한다. 표 구조와 DB 파일 이름, 저장 위치도 바꾸지 않는다.
- 삭제 후 재생성(`fallbackToDestructiveMigration`)은 쓰지 않는다. 열지 못하면 데이터를 지우지 않고 오류가 나야 한다.

## 웹 저장 방식

- DB는 브라우저 전용 파일 저장소(OPFS)에 SAH pool 방식으로 저장한다. 공식 예시의 `OpfsDb`는 COOP/COEP 응답 헤더가 필요해 쓰지 않는다.
- 워커는 `appsInTossApp/worker/sqlite-worker.js`이며 `scripts/build.mjs`가 `sqlite3.wasm`과 함께 묶는다.
- 한 번에 한 화면만 DB를 열 수 있다. 두 번째 탭에서는 열기에 실패하고, 메모리 DB로 대신하지 않는다.
- DataStore는 `WebLocalStorage`를 쓴다. `createWithPath`는 닫으면 지워지는 sessionStorage에 저장하므로 쓰지 않는다.

## 기존 데이터 확인

Room은 파일을 열 때 `room_master_table`의 식별 해시를 코드의 스키마 해시와 대조한다. 해시가 다르면 앱이 DB를 열지 못한다.

1. 이전하기 전에 Room 2.7.2와 `BundledSQLiteDriver` 2.5.0으로 만든 실제 파일을 테스트 자료로 남긴다.
2. Room 3가 만든 스키마 JSON의 버전 3 해시가 `0dcf0d03aaf985dfe7bc3173a449d953`로 같은지 대조한다.
3. 버전 3 파일을 Room 3로 열어 표, 셀, 완료 기록이 그대로인지 확인한다.
4. 버전 1과 2 파일이 버전 3으로 올라가며 데이터를 유지하는지 확인한다.
5. 출시 전 기존 버전이 설치된 실기기에서 업데이트해 확인한다. 호스트 테스트로 대신하지 않는다.

## 되돌리기

파일 구조와 버전이 같으므로 Room 2.7.2로 코드를 되돌려도 같은 파일을 연다. 스키마 버전을 올리는 변경은 이 이전과 섞지 않는다.
