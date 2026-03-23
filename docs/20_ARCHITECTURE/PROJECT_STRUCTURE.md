# 슬기로운 금융생활 프로젝트 구조 가이드 (Project Structure Guide)

<role_definition>
이 문서는 슬기로운 금융생활 백엔드의 아키텍처와 패키지 구조를 정의합니다. 모든 백엔드 개발자는 이 구조를 준수하여 일관된 코드베이스를 유지해야 합니다.

**적용 대상:**
- Spring Boot 백엔드 개발자
- 신규 도메인 설계 및 구현
- 코드 리뷰 시 구조 준수 검증
</role_definition>

---

## 목차
1. [아키텍처 철학](#1-아키텍처-철학)
2. [최상위 구조](#2-최상위-구조)
3. [공통 모듈 (Common)](#3-공통-모듈-common)
4. [도메인 모듈 (Domain)](#4-도메인-모듈-domain)
5. [의존성 규칙](#5-의존성-규칙)
6. [구현 현황](#6-구현-현황)

---

<critical_rules priority="highest">
## Critical Rules - 프로젝트 구조 필수 규칙

<rule id="1" category="architecture" severity="critical">
## 1. 아키텍처 철학

**RULE**: 슬기로운 금융생활은 **도메인 단위 구조 + Service 인터페이스/구현체 분리**를 기본으로 합니다.

**WHY**:
- **관심사 분리(SoC)**: 도메인 로직과 데이터 접근을 분리하여 변경 영향 최소화
- **확장성**: 도메인별 독립성이 높아 병렬 개발과 유지보수 용이
- **가독성**: 패키지 구조가 단순해 코드 탐색 비용 감소
</rule>

---

<rule id="2" category="structure" severity="high">
## 2. 최상위 구조

**RULE**: 기본 패키지 경로는 `com.ssafy.fintech`이며, 전역 공통 모듈(`common`)과 도메인별 모듈(`domain`)로 분리합니다.

```text
com.ssafy.fintech
├── FintechApplication.java
├── common/                 # 전역 공통 모듈
└── domain/                 # 도메인별 비즈니스 모듈
```

**프로젝트 루트 구조**:
```text
project-root/
├── .gitlab/
│   └── merge_request_templates/
├── backend/
│   └── src/main/java/com/ssafy/fintech/
├── frontend/
│   └── seulgeum/
├── docker/
├── .gitignore
└── README.md
```
</rule>

---

<rule id="3" category="common" severity="medium">
## 3. 공통 모듈 (Common)

**RULE**: 모든 도메인에서 공유하는 공통 요소는 `common` 패키지에 위치합니다.

```text
com.ssafy.fintech.common
├── auth/                   # 인증/인가 관련
│   ├── annotation/         # @Login 등 커스텀 어노테이션
│   ├── config/             # Security 설정
│   ├── filter/             # JWT 필터 등
│   ├── handler/            # 인증 성공/실패 핸들러
│   └── util/               # JWT 유틸 등
├── config/                 # 전역 설정 (JpaAuditingConfig 등)
├── entity/                 # 공통 엔티티
│   └── BaseEntity.java     # created_at, updated_at 자동 관리
├── exception/              # 예외 처리
│   ├── BusinessException.java
│   ├── ErrorResponse.java
│   ├── handler/
│   │   └── GlobalExceptionHandler.java
│   └── value/
│       └── ErrorCode.java
├── response/               # 응답 래퍼
│   └── Response.java       # Response<T> (ok, create 메서드)
└── util/                   # 공통 유틸리티
```

### 구현된 클래스 상세

| 클래스 | 위치 | 설명 |
|--------|------|------|
| `BaseEntity` | `common.entity` | `created_at`, `updated_at` 자동 관리 |
| `Response<T>` | `common.response` | API 응답 래퍼 (ok, create 메서드) |
| `BusinessException` | `common.exception` | 비즈니스 예외 처리 클래스 |
| `ErrorResponse` | `common.exception` | 에러 응답 record |
| `ErrorCode` | `common.exception.value` | 에러 코드 enum |
| `GlobalExceptionHandler` | `common.exception.handler` | 전역 예외 핸들러 |
</rule>

---

<rule id="4" category="domain" severity="critical">
## 4. 도메인 모듈 (Domain)

**RULE**: 각 도메인은 독립적인 패키지로 구성하며, 내부는 `controller`, `service`, `dto`, `entity`, `repository`로 분리합니다.

**구조 패턴**: `com.ssafy.fintech.domain.{domainName}`

```text
{domainName}/
├── controller/
│   ├── {Domain}Controller.java         # @RestController
│   └── {Domain}ControllerDocs.java     # Swagger 어노테이션 분리
├── service/
│   ├── {Domain}Service.java            # Interface
│   └── {Domain}ServiceImpl.java        # Implementation
├── dto/
│   ├── request/
│   │   └── Create{Domain}Request.java  # record
│   └── response/
│       └── {Domain}Dto.java            # record
├── entity/
│   ├── {Domain}.java                   # Entity (@Builder)
│   └── enums/
│       └── {SomeEnum}.java
└── repository/
    ├── {Domain}Repository.java         # Interface (Service가 의존)
    ├── {Domain}RepositoryImpl.java     # Class (포트 구현체)
    ├── {Domain}JpaRepository.java      # Interface (Spring Data JPA)
    └── {Domain}DslRepository.java      # Class (QueryDSL)
```

<example type="correct">
```text
# ✅ Member 도메인 예시
src/main/java/com/ssafy/fintech/domain/member/
├── controller/
│   ├── MemberController.java
│   └── MemberControllerDocs.java
├── service/
│   ├── MemberService.java
│   └── MemberServiceImpl.java
├── dto/
│   ├── request/
│   │   └── UpdateMemberInfoRequest.java
│   └── response/
│       └── MemberDto.java
├── entity/
│   ├── Member.java
│   └── enums/
│       └── Provider.java
└── repository/
    ├── MemberRepository.java
    ├── MemberRepositoryImpl.java
    ├── MemberJpaRepository.java
    └── MemberDslRepository.java
```
</example>
</rule>

---

<rule id="5" category="dependency" severity="critical">
## 5. 의존성 규칙

**RULE**: 패키지 간 의존성은 단방향이며, 도메인 계층은 인프라 계층에 의존하지 않습니다.

**의존성 방향**:
```
controller → service → repository
controller → dto
service    → entity
repository → entity
common      (no dependency on domain)
```

**규칙 상세**:
1. `controller`는 `service`만 의존
2. `service`는 `entity`와 `repository` 인터페이스를 참조 가능
3. `entity`는 비즈니스 로직 중심으로 구성하고, repository에 의존하지 않음
4. `repository`는 `entity`를 참조 가능
5. `common`은 domain에 의존하지 않음
</rule>

</critical_rules>

---

## 6. 구현 현황

현재 `com.ssafy.fintech.domain` 하위에 존재하는 도메인 모듈입니다.

### 6.1. 도메인 Entity 현황

| 도메인 | entity | enums | dto | service | controller | repository |
|--------|--------|-------|-----|---------|------------|------------|
| `member` | ✅ Member | ✅ Provider | ⏳ | ⏳ | ⏳ | ⏳ |
| `game` | ✅ GameSession | ✅ GameSessionStatus, Gender | ✅ | ✅ | ✅ | ✅ |
| `episode` | ✅ Episode, Dialogue, EpisodeChoice, PlayerChoice | ✅ EpisodeType, SpeakerType, ReportCategory, ChoiceLabel | ⏳ | ⏳ | ⏳ | ⏳ |
| `quiz` | ✅ QuizQuestion, QuizChoice, QuizAnswer | ✅ ChoiceLabel | ⏳ | ⏳ | ⏳ | ⏳ |
| `report` | ✅ DiagnosisReport | ✅ EndingGrade | ⏳ | ⏳ | ⏳ | ⏳ |

### 6.2. 신규 도메인 작성 가이드

신규 도메인을 작성할 때는 아래 순서를 따릅니다:

1. `entity/` → Entity 클래스 + Enum 작성
2. `repository/` → Repository 인터페이스 + 구현체 작성
3. `dto/` → Request/Response record 작성
4. `service/` → Service 인터페이스 + 구현체 작성
5. `controller/` → ControllerDocs 인터페이스 → Controller 구현

---

**문서 버전**: 1.0
**최종 업데이트**: 2026-03-23
