claude code 연습을 위한 프로젝트입니다.
민감한 내용이 포함되어 있을 경우 choemingyu47@gmail.com으로 메일 부탁드립니다.

# plsql-vcs

Oracle PL/SQL 소스 객체를 버전 관리하는 웹 애플리케이션입니다.
Oracle DB에 배포된 PROCEDURE, FUNCTION, VIEW의 소스를 직접 가져와 스냅샷을 저장하고, 버전 간 diff를 시각적으로 비교할 수 있습니다.

## 주요 기능

- **소스 등록** — Oracle 스키마에서 PL/SQL 객체를 검색하여 관리 대상으로 등록
- **버전 저장** — 현재 DB 소스를 스냅샷으로 저장 (커밋 메시지 포함)
- **버전 비교** — 두 버전 간 라인 단위 diff 시각화
- **내보내기** — 버전 소스 파일 export
- **사용자 관리** — 역할 기반 접근 제어 (ADMIN / DEVELOPER / READONLY)

## 기술 스택

| 영역 | 기술 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Persistence | Spring Data JPA |
| DB (개발) | H2 (Oracle 호환 모드) |
| DB (운영) | Oracle |
| Security | Spring Security (세션 기반) |
| View | Thymeleaf |
| Diff | java-diff-utils |

## 아키텍처

```
presentation  →  application  →  domain  →  infrastructure
(Controller)     (Service)      (Entity)     (JPA / Oracle)
```

계층 간 의존성은 단방향이며, 도메인 계층은 외부 기술에 의존하지 않습니다.

## 시작하기

### 요구 사항

- Java 21 이상
- Gradle (Wrapper 포함)

### 실행

```bash
./gradlew bootRun
```

서버가 시작되면 `http://localhost:8080` 에서 접근 가능합니다.

### 기본 계정

| 계정 | 역할 |
|------|------|
| admin | ADMIN |

초기 admin 비밀번호는 환경 변수 `ADMIN_DEFAULT_PASSWORD`로 설정합니다.

```bash
export ADMIN_DEFAULT_PASSWORD=your_password
./gradlew bootRun
```

## 환경 변수

| 변수 | 필수 | 설명 |
|------|------|------|
| `ADMIN_DEFAULT_PASSWORD` | 권장 | 초기 admin 계정 비밀번호 |

## 사용자 권한

| 역할 | 설명 |
|------|------|
| ADMIN | 사용자 관리 포함 전체 권한 |
| DEVELOPER | 소스 등록 및 버전 생성 |
| READONLY | 조회 전용 |
