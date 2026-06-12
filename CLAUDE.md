# DataMonitor PoC — CLAUDE.md

## 프로젝트 개요

**목적**: JSON 파일에 저장된 데이터의 현재 상태를 콘솔에서 실시간으로 조회·모니터링하는 관리자 도구 PoC  
**배경**: 데이터 영속성(JSON 저장·불러오기) PoC는 완료된 상태. 이 프로젝트는 그 위에 모니터링 레이어를 구현한다.  
**기술 스택**: Java 17+, Gradle 8.x, JUnit 5 (jupiter)

---

## 디렉터리 구조

```
DataMonitor-PARKCHIWON-17061288/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── model/
│   │   │   │   └── DataRecord.java          # 데이터 모델 (id, name, value, timestamp, status)
│   │   │   ├── repository/
│   │   │   │   └── JsonDataRepository.java  # JSON 파일 읽기/쓰기 (영속성 레이어)
│   │   │   ├── service/
│   │   │   │   └── DataMonitorService.java  # 조회·집계·필터 비즈니스 로직
│   │   │   ├── ui/
│   │   │   │   └── ConsoleMonitorUI.java    # 콘솔 출력, 메뉴, 테이블 렌더링
│   │   │   └── MonitorApp.java              # main() 진입점
│   │   └── resources/
│   │       └── data.json                    # 샘플 JSON 데이터 파일
│   └── test/
│       └── java/org/example/
│           ├── repository/
│           │   └── JsonDataRepositoryTest.java
│           └── service/
│               └── DataMonitorServiceTest.java
├── build.gradle
├── settings.gradle
├── PLAN.md
└── CLAUDE.md
```

---

## 빌드 및 실행 명령

```bash
# 빌드
./gradlew build

# 실행 (main 클래스 직접 실행)
./gradlew run

# 테스트
./gradlew test

# 테스트 결과 리포트 (HTML)
# build/reports/tests/test/index.html
```

> `run` task를 사용하려면 build.gradle에 `application` 플러그인과 `mainClass` 설정이 필요하다.

---

## 코딩 컨벤션

- **패키지 루트**: `org.example`
- **네이밍**: 클래스 PascalCase, 메서드·변수 camelCase, 상수 UPPER_SNAKE_CASE
- **JSON 파싱**: 외부 라이브러리 없이 `org.json` 또는 표준 Java(`javax.json` / 직접 파싱)만 사용  
  → build.gradle에 의존성 추가가 필요한 경우 `org.json:json` 또는 `com.fasterxml.jackson.core:jackson-databind` 중 하나를 선택
- **주석**: 비즈니스 로직의 WHY가 명확하지 않은 경우에만 1줄 인라인 주석 허용
- **테스트**: 클래스당 최소 1개의 JUnit 5 테스트, `@DisplayName` 필수

---

## 제약 조건

| 항목 | 내용 |
|------|------|
| 변경 금지 파일 | `settings.gradle`, `.gitignore` |
| 데이터 포맷 | JSON만 허용 (CSV, DB 등 불가) |
| 외부 프레임워크 | Spring, Quarkus 등 대형 프레임워크 사용 금지 |
| Java 버전 | 최소 Java 17 |
| 실시간 구현 방식 | 폴링(주기적 파일 재읽기) 방식으로 구현. WebSocket/SSE 불가 |
