# Spring Transaction & Deadlock 학습 프로젝트

## 개요

Spring Boot 환경에서 `@Transactional` `REQUIRES_NEW`전파 방식에 따른 Deadlock 발생 원인 및 해결 방법을 단계별로 학습하는 프로젝트입니다.

## 기술 스택

- Java 21
- Spring Boot 4.0.5
- Spring Data JPA
- H2 Database (In-Memory)
- HikariCP (maximum-pool-size: 2)
- Gradle

## DB 조회

### H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:demo`
- Username: `sa`
- Password: (빈 값)

### 주요 테이블

| 테이블 | 설명 |
|---|---|
| `METADATA` | 파일 메타데이터 (id, path) |
| `BOARD` | 게시글 (id, attachment_id) |

### 데이터 확인 쿼리

```sql
SELECT * FROM METADATA;
SELECT * FROM BOARD;
```

## API 엔드포인트

| Endpoint | Method | 설명 |
|---|---|---|
| `/exam1` | GET | 기본 @Transactional - 예외 시 롤백 확인 |
| `/exam2` | GET | REQUIRES_NEW 전파 - Deadlock 발생 |
| `/exam3` | GET | DataSource 라우팅으로 Deadlock 해결 |
| `/exam4` | GET | Tomcat 스레드 제한으로 Deadlock 해결 |
| `/exam4/no-transaction` | GET | 트랜잭션 없는 요청 (exam4 부작용 확인용) |
| `/exam5` | GET | Facade 패턴 + Propagation.NEVER로 Deadlock 해결 |
| `/exam6` | GET | 비동기 처리로 Deadlock 해결 |
| `/h2-console` | - | H2 데이터베이스 콘솔 |

## 학습 순서

### Exam 1 - 예외 발생 시 트랜잭션 롤백 문제

**확인 포인트**: 예외 발생 시 메타데이터가 저장되지 않고, 파일만 업로드되는 현상

**동작 방식**:
1. `@Transactional` 내에서 메타데이터 저장 → 파일 업로드 → 예외 발생
2. 예외로 인해 트랜잭션 전체가 롤백됨
3. DB의 메타데이터는 롤백되지만, 파일 시스템에 업로드된 파일은 롤백되지 않음

**테스트**:
```
GET http://localhost:8080/exam1
```
- H2 Console에서 `SELECT * FROM METADATA` 조회 → 데이터 없음
- `src/main/java/com/example/demo/storage/helloworld.txt` 파일은 존재

---

### Exam 2 - REQUIRES_NEW와 Deadlock 발생

**확인 포인트**: 예외가 발생해도 메타데이터가 잘 저장되지만, 서로 다른 브라우저에서 2번 이상 호출하면 Deadlock 발생

**동작 방식**:
1. 외부 `@Transactional`이 커넥션 1개를 점유
2. `MetadataService.createMetadata()`가 `REQUIRES_NEW`로 새 커넥션을 요청
3. 단일 요청은 정상 동작하지만, 동시 2개 이상 요청 시 모든 커넥션이 점유되어 Deadlock 발생

**테스트**:
```
# 단일 요청 - 정상 동작
GET http://localhost:8080/exam2

# 동시 요청 - 서로 다른 브라우저에서 5초 이내에 동시 호출 → Deadlock
GET http://localhost:8080/exam2  (브라우저 1)
GET http://localhost:8080/exam2  (브라우저 2)
```
- H2 Console에서 `SELECT * FROM METADATA` 조회 → 메타데이터 저장됨 확인 (단일 요청 시)

---

### Exam 3 - DataSource 라우팅으로 Deadlock 해결

**사전 설정 (필수)**:
1. `DataSourceConfig.java`의 `//@Configuration` → `@Configuration` 주석 해제
2. `TransactionRoutingAspect.java`의 `//@Component` → `@Component` 주석 해제

**확인 포인트**: 2회 이상 호출하더라도 Deadlock이 발생하지 않음

**동작 방식**:
1. `AbstractRoutingDataSource`를 사용하여 A/B 두 개의 커넥션 풀 구성
2. 기본 트랜잭션은 A 커넥션 풀, `REQUIRES_NEW`는 B 커넥션 풀 사용
3. AOP(`TransactionRoutingAspect`)가 전파 속성에 따라 DataSource를 자동 라우팅

**테스트**:
```
GET http://localhost:8080/exam3  (브라우저 1)
GET http://localhost:8080/exam3  (브라우저 2)
```
→ Deadlock 발생하지 않음

> **테스트 후**: `@Configuration`, `@Component` 주석 원복

---

### Exam 4 - Tomcat 스레드 제한으로 Deadlock 해결

**사전 설정 (필수)**:
1. Exam 3에서 수정한 `@Configuration`, `@Component`가 주석 처리 상태인지 확인
2. `application.yml`에서 `server.tomcat.threads.max: 1` 주석 해제:
```yaml
server:
  tomcat:
    threads:
      max: 1
```

**확인 포인트**: 2회 이상 호출하더라도 Deadlock이 발생하지 않지만, 트랜잭션이 없는 요청도 이 제약을 받음

**동작 방식**:
1. Tomcat 최대 스레드를 (커넥션 수 - 1이하)로 제한
2. 동시 요청 수가 항상 커넥션 수보다 적으므로 REQUIRES_NEW가 사용할 커넥션이 남아있음
3. **단점**: `/exam4/no-transaction`처럼 트랜잭션이 필요 없는 요청도 대기해야 함

**테스트**:
```
GET http://localhost:8080/exam4  (브라우저 1)
GET http://localhost:8080/exam4  (브라우저 2)
```
→ Deadlock 발생하지 않음 (두 번째 요청은 첫 번째 완료 후 처리)

```
# 부작용 확인
GET http://localhost:8080/exam4           (브라우저 1)
GET http://localhost:8080/exam4/no-transaction  (브라우저 2)
```
→ 트랜잭션 없는 요청도 첫 번째 요청이 완료될 때까지 대기

> **테스트 후**: `application.yml`의 `tomcat.threads.max` 주석 원복

---

### Exam 5 - Facade 패턴 + Propagation.NEVER로 Deadlock 해결

**사전 설정**: Exam 4에서 수정한 `application.yml`이 원복된 상태인지 확인

**확인 포인트**: 2회 이상의 요청을 보내더라도 Deadlock이 발생하지 않음

**동작 방식**:
1. `ExamFacade`에 `@Transactional(propagation = NEVER)` 적용 → 트랜잭션 없이 시작
2. 메타데이터 저장(`REQUIRES_NEW`)과 파일 업로드는 트랜잭션 밖에서 처리
3. 이후 `Exam5Service.uploadFile()`에서 별도 `@Transactional`로 Board 저장
4. 커넥션을 동시에 2개 점유하지 않으므로 Deadlock 없음

**테스트**:
```
GET http://localhost:8080/exam5  (브라우저 1)
GET http://localhost:8080/exam5  (브라우저 2)
```
→ Deadlock 발생하지 않음

---

### Exam 6 - 비동기 처리로 Deadlock 해결

**확인 포인트**: 2회 이상의 요청을 보내더라도 Deadlock이 발생하지 않음

**동작 방식**:
1. `AsyncFileUploadProcessor`가 별도 스레드 풀(`ExecutorService`)에서 메타데이터 저장 + 파일 업로드 처리
2. 메타데이터 저장은 `REQUIRES_NEW`로 독립 트랜잭션
3. Board 저장은 `TransactionTemplate`으로 프로그래밍 방식 트랜잭션 관리
4. 메인 트랜잭션과 별도 스레드에서 동작하므로 커넥션 경합 없음

**테스트**:
```
GET http://localhost:8080/exam6  (브라우저 1)
GET http://localhost:8080/exam6  (브라우저 2)
```
→ Deadlock 발생하지 않음

## 프로젝트 구조

```
src/main/java/com/example/demo/
├── DemoApplication.java
├── common/
│   ├── Board.java                    # 게시글 엔티티
│   ├── BoardRepository.java
│   ├── CommonController.java         # 모든 Exam 엔드포인트
│   ├── FileUploader.java             # 파일 업로드 컴포넌트
│   ├── Metadata.java                 # 메타데이터 엔티티
│   ├── MetadataRepository.java
│   └── MetadataService.java          # REQUIRES_NEW 트랜잭션
├── exam1/
│   └── Exam1Service.java
├── exam2/
│   └── Exam2Service.java
├── exam3/
│   ├── DataSourceConfig.java         # A/B 커넥션 풀 설정
│   ├── DataSourceContextHolder.java  # ThreadLocal DataSource 홀더
│   ├── DataSourceType.java           # A_CONNECTION / B_CONNECTION
│   ├── Exam3Service.java
│   ├── RoutingDataSource.java        # AbstractRoutingDataSource 구현
│   └── TransactionRoutingAspect.java # 전파 속성 기반 라우팅 AOP
├── exam4/
│   └── Exam4Service.java
├── exam5/
│   ├── Exam5Service.java
│   └── ExamFacade.java               # Propagation.NEVER 퍼사드
└── exam6/
    ├── AsyncFileUploadProcessor.java  # 비동기 처리
    ├── Exam6Service.java
    └── People.java
```
