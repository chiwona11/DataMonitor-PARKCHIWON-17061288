# DataMonitor PoC — PLAN.md

## 목표

JSON 파일에 저장된 데이터의 현재 상태를 콘솔에서 실시간으로 조회하는 관리자 모니터링 도구 PoC 구현.  
영속성 레이어(JSON 읽기/쓰기)는 완료된 것으로 전제하며, 이 PLAN은 모니터링 레이어 구현에 집중한다.

---

## 데이터 모델 명세

`data.json` 샘플 구조 (배열 형태):

```json
[
  {
    "id": "001",
    "name": "sensor-A",
    "value": 42.5,
    "status": "ACTIVE",
    "timestamp": "2026-06-12T09:00:00"
  }
]
```

`status` 허용값: `ACTIVE`, `INACTIVE`, `ERROR`

---

## 기능 요구사항 (FR)

### FR-1. 데이터 로드 (`JsonDataRepository`)
- **파일**: `src/main/java/org/example/repository/JsonDataRepository.java`
- `List<DataRecord> loadAll()`: `resources/data.json`을 읽어 전체 레코드 리스트 반환
- `void save(List<DataRecord> records)`: 레코드 리스트를 `data.json`에 덮어쓰기 저장
- 파일 없음 또는 파싱 실패 시 빈 리스트 반환 (예외 전파 금지)

### FR-2. 데이터 모델 (`DataRecord`)
- **파일**: `src/main/java/org/example/model/DataRecord.java`
- 필드: `String id`, `String name`, `double value`, `String status`, `String timestamp`
- 생성자, getter, `toString()` 필수 구현

### FR-3. 모니터링 서비스 (`DataMonitorService`)
- **파일**: `src/main/java/org/example/service/DataMonitorService.java`
- `List<DataRecord> getAll()`: 전체 레코드 반환
- `List<DataRecord> filterByStatus(String status)`: status 기준 필터링
- `Map<String, Long> getStatusSummary()`: status별 레코드 개수 집계 (`{ACTIVE:3, ERROR:1, ...}`)
- `Optional<DataRecord> findById(String id)`: id로 단건 조회

### FR-4. 콘솔 UI (`ConsoleMonitorUI`)
- **파일**: `src/main/java/org/example/ui/ConsoleMonitorUI.java`
- 메인 메뉴 출력 (번호 선택 방식):
  ```
  ===== Data Monitor =====
  1. 전체 데이터 조회
  2. 상태(Status)별 필터
  3. ID로 단건 조회
  4. 요약 통계 (Status별 개수)
  5. 자동 새로고침 시작 (3초 간격)
  6. 종료
  ```
- 각 메뉴 선택 시 해당 서비스 메서드 호출 후 결과를 테이블 형식으로 출력
- 테이블 헤더: `| ID | NAME | VALUE | STATUS | TIMESTAMP |`

### FR-5. 실시간 폴링 (`ConsoleMonitorUI.startAutoRefresh`)
- **메서드**: `void startAutoRefresh(int intervalSeconds)`
- `intervalSeconds`마다 `JsonDataRepository.loadAll()`을 재호출하여 콘솔에 최신 데이터 출력
- `q` + Enter 입력 시 폴링 중단

### FR-6. 진입점 (`MonitorApp`)
- **파일**: `src/main/java/org/example/MonitorApp.java`
- `main(String[] args)`: `ConsoleMonitorUI` 인스턴스 생성 후 메뉴 루프 진입

---

## 비기능 요구사항 (NFR)

| ID | 항목 | 기준 |
|----|------|------|
| NFR-1 | 응답성 | 메뉴 선택 후 결과 출력까지 500ms 이내 (로컬 파일 기준) |
| NFR-2 | 테스트 커버리지 | `DataMonitorService`, `JsonDataRepository` 각 클래스 메서드당 최소 1개 단위 테스트 |
| NFR-3 | 의존성 | JSON 파싱 라이브러리 1개만 추가 허용 (`jackson-databind` 권장) |
| NFR-4 | Java 버전 | Java 17 이상 |

---

## 제약 조건

- `settings.gradle`, `.gitignore` 수정 금지
- Spring, Quarkus 등 대형 프레임워크 사용 금지
- 데이터 저장 포맷은 JSON만 허용

---

## 변경 대상 파일

| 파일 경로 | 작업 |
|-----------|------|
| `build.gradle` | `jackson-databind` 의존성 추가, `application` 플러그인 및 `mainClass` 설정 |
| `src/main/java/org/example/model/DataRecord.java` | 신규 생성 |
| `src/main/java/org/example/repository/JsonDataRepository.java` | 신규 생성 |
| `src/main/java/org/example/service/DataMonitorService.java` | 신규 생성 |
| `src/main/java/org/example/ui/ConsoleMonitorUI.java` | 신규 생성 |
| `src/main/java/org/example/MonitorApp.java` | 신규 생성 |
| `src/main/resources/data.json` | 샘플 데이터 신규 생성 |
| `src/test/java/org/example/repository/JsonDataRepositoryTest.java` | 신규 생성 |
| `src/test/java/org/example/service/DataMonitorServiceTest.java` | 신규 생성 |
| `CLAUDE.md` | 신규 생성 (완료) |

---

## 구현 순서 (SubAgent2 실행 순서)

1. `build.gradle` 수정 (의존성·플러그인 추가)
2. `DataRecord` 모델 구현
3. `JsonDataRepository` 구현 + `data.json` 샘플 생성
4. `DataMonitorService` 구현
5. `ConsoleMonitorUI` 구현
6. `MonitorApp` 구현
7. 단위 테스트 작성 (`JsonDataRepositoryTest`, `DataMonitorServiceTest`)
