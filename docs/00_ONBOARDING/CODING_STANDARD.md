# 슬기로운 금융생활 백엔드 코딩 표준 (Backend Coding Standard)

<role_definition>
이 문서는 슬기로운 금융생활 백엔드 개발자를 위한 필수 코딩 표준입니다. 모든 백엔드 개발자는 이 규칙을 준수해야 하며, 코드 리뷰 시 이 표준을 기준으로 평가됩니다.

**적용 대상:**
- 슬기로운 금융생활 백엔드 코드 전반 (Controller/Service/Repository/Entity/Test 등)
- 기준 기술 스택 및 버전: [협업 컨벤션 - 기술 스택](./CONVENTION.md#7-기술-스택)
</role_definition>

---

## Critical Rules - 반드시 준수해야 하는 핵심 규칙

<rule id="1" category="entity" severity="critical">
## 1. 엔티티 설계 규칙: Builder + JPA 기본 생성자

**RULE**: 엔티티는 `@Builder`와 JPA 기본 생성자 규칙을 준수합니다. 정적 팩토리 메서드(`of`, `from`) 대신 Builder를 직접 사용합니다.

```java
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "members")
public class Member extends BaseEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @JdbcTypeCode(SqlTypes.BINARY)
  @Column(columnDefinition = "BINARY(16)")
  private UUID id;
}
```

**추가 규칙**:
- PK는 `UUID`를 사용하고 `GenerationType.UUID`로 생성합니다.
- `created_at`/`updated_at`이 필요한 엔티티는 `BaseEntity`를 상속합니다. (`common.entity.BaseEntity`)
- 소프트 삭제가 필요하면 `deletedAt` 필드와 `@SQLRestriction("deleted_at IS NULL")`을 적용합니다.
- 정적 팩토리 메서드(`of`, `from`)는 사용하지 않고, 외부에서 `builder()`를 직접 호출합니다.
</rule>

---

<rule id="2" category="database" severity="critical">
## 2. DB 스키마 설계 규칙

**RULE**: UUID는 `BINARY(16)`으로 저장하며, 테이블/컬럼 네이밍은 snake_case를 사용합니다.

```sql
CREATE TABLE members (
  id BINARY(16) PRIMARY KEY,
  email VARCHAR(255) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);
```

**네이밍**:
- 테이블: 복수형 (`members`, `game_sessions`)
- 컬럼: snake_case (`created_at`, `provider_id`)
</rule>

---

<rule id="3" category="jpa" severity="high">
## 3. JPA/QueryDSL 규칙

**RULE**: Repository는 인터페이스와 구현을 분리하는 **DIP 패턴**을 적용하여, Service 계층이 특정 기술(JPA/QueryDSL)에 종속되지 않도록 합니다.

**구조 (4-File Pattern)**:
1. **`{Entity}Repository.java`** (Interface): Service가 의존하는 유일한 인터페이스
2. **`{Entity}RepositoryImpl.java`** (Class): 위 인터페이스의 구현체. JpaRepository와 DslRepository를 조합하여 구현
3. **`{Entity}JpaRepository.java`** (Interface): Spring Data JPA 인터페이스 (내부용)
4. **`{Entity}DslRepository.java`** (Class): QueryDSL을 사용하는 전용 리포지토리 (내부용)

**Spring Data JPA를 사용하는 경우**:
1. **기본 CRUD:** `save()`, `findById()`, `delete()` 등
2. **단순 조회:** 조건이 1~2개로 간단하고 고정적인 경우 (`findByEmail()`, `existsByNickname()` 등)
3. **빠른 구현:** 메서드 이름으로 쿼리가 자동 생성되어 속도가 필요할 때

**QueryDSL을 사용하는 경우**:
1. **동적 쿼리:** 사용자가 선택적 필터를 입력할 때 (`BooleanBuilder` 또는 `Where` 다중 파라미터 사용)
2. **복잡한 조인 & 서브쿼리:** 연관 관계가 없는 엔티티를 조인하거나 복잡한 집계가 필요할 때
3. **DTO 직접 조회 (Projections):** 필요한 데이터만 DTO로 직접 반환하여 성능 최적화 시
4. **타입 안정성 보장:** 컴파일 시점에 오류를 잡아야 할 때

**구현 예시**:

**1. Interface (Service가 의존)**
```java
public interface MemberRepository {
    Member save(Member member);
    Optional<Member> findById(UUID id);
    List<Member> findByComplexCondition(String cond);
}
```

**2. Implementation (구현체)**
```java
@Repository
@RequiredArgsConstructor
public class MemberRepositoryImpl implements MemberRepository {
    private final MemberJpaRepository jpaRepository;
    private final MemberDslRepository dslRepository;

    @Override
    public Member save(Member member) {
        return jpaRepository.save(member);
    }

    @Override
    public List<Member> findByComplexCondition(String cond) {
        return dslRepository.search(cond);
    }
}
```
</rule>

---

<rule id="4" category="service" severity="high">
## 4. Service 계층 규칙

**RULE**: Service는 **인터페이스(`{Domain}Service.java`) + 구현체(`{Domain}ServiceImpl.java`)** 로 분리합니다. Repository는 반드시 **추상화된 인터페이스(`{Entity}Repository`)** 만을 주입받아 사용합니다.

```java
// AuthService.java (interface)
public interface AuthService {
    LoginResponse login(LoginRequest request);
}

// AuthServiceImpl.java (implementation)
import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  // ❌ MemberJpaRepository, MemberDslRepository 직접 사용 금지
  // ✅ 추상화된 인터페이스 사용
  private final MemberRepository memberRepository;

  public MemberDto findById(UUID memberId) {
    Member member = memberRepository.findById(memberId)
        .orElseThrow(() -> new BusinessException(MEMBER_NOT_FOUND));
    return MemberDto.from(member);
  }

  @Transactional
  public MemberDto updateMemberInfo(UUID memberId, UpdateMemberInfoRequest request) {
    Member member = memberRepository.findById(memberId)
        .orElseThrow(() -> new BusinessException(MEMBER_NOT_FOUND));
    member.updateInfo(request.nickname(), request.email());
    return MemberDto.from(member);
  }
}
```

**규칙**:
- 구현체 클래스 레벨에 `@Transactional(readOnly = true)` 기본 적용
- 변경 작업 메서드에만 `@Transactional` 추가
- 여러 Repository 조합 시 같은 Service에서 처리
</rule>

---

<rule id="5" category="dto" severity="high">
## 5. DTO 규칙

**RULE**: DTO는 `domain/{domainName}/dto/` 하위에 `request/`, `response/` 폴더로 분리하며, **Java record 형식**으로 작성합니다. 구조에 대한 상세 내용은 [프로젝트 구조 가이드](../20_ARCHITECTURE/PROJECT_STRUCTURE.md)를 참조하세요.

```text
domain/member/
├── entity/
│   └── Member.java
├── dto/
│   ├── request/
│   │   └── UpdateMemberInfoRequest.java
│   └── response/
│       └── MemberDto.java
├── service/
│   ├── MemberService.java
│   └── MemberServiceImpl.java
├── controller/
│   └── MemberController.java
└── repository/
    └── MemberRepository.java
```

**Request DTO**:
```java
public record UpdateMemberInfoRequest(
    @NotBlank String nickname,
    @Email String email
) {}
```

**Response DTO**:
```java
public record MemberDto(
    UUID id,
    String nickname,
    String email
) {
  public static MemberDto from(Member member) {
    return new MemberDto(
        member.getId(),
        member.getNickname(),
        member.getEmail()
    );
  }
}
```

**규칙**:
- **형식**: Java 17+ record 형식 필수 사용
- **Request DTO**: 검증 어노테이션 포함, 변환 로직 없음
- **Response DTO**: `from()` 정적 팩토리로 Entity → DTO 변환
- **위치**: `domain/{domainName}/dto/request` 또는 `domain/{domainName}/dto/response`
- **네이밍**: Request는 `*Request`, Response는 `*Response` 또는 `*Dto` 접미사 사용

**record 사용 이유**:
- 불변성 자동 보장 (final fields)
- equals/hashCode/toString 자동 생성
- 간결한 코드 (보일러플레이트 제거)
</rule>

---

<rule id="6" category="response" severity="critical">
## 6. Response 및 예외 처리

### 6.1. Response Wrapper ✅ 구현됨

**RULE**: 모든 API 응답은 `common.response.Response`를 사용합니다.

**EXCEPTION**:
- 파일 다운로드/스트리밍 등 **바이너리 응답**은 JSON Wrapper를 적용할 수 없으므로 예외로 허용합니다.
- `text/plain` 등 **비 JSON 응답이 필요한 특수 케이스**는 예외로 허용하되, 해당 모듈 문서에 사유/응답 형식을 명시합니다.

**정상 응답 예시(JSON)**:
```json
{
  "status": 200,
  "message": "내 정보를 조회했습니다.",
  "data": {
    "nickname": "string"
  }
}
```

```java
// 조회 성공 (200)
return Response.ok("내 정보를 조회했습니다.", memberDto);

// 데이터 없는 성공 (200)
return Response.ok("사용 가능한 이메일입니다.");

// 생성 성공 (201)
return Response.create("세션 생성 성공", sessionDto);
```

**Controller 예시**:
```java
@GetMapping("/me")
public ResponseEntity<Response<MemberDto>> getMyProfile(@Login UUID memberId) {
  MemberDto memberDto = memberService.findById(memberId);
  return Response.ok("내 정보를 조회했습니다.", memberDto);
}
```

### 6.2. 예외 처리 ✅ 구현됨

**RULE**: 비즈니스 예외는 `BusinessException` + `ErrorCode` enum으로 처리하며, **static import**로 간결하게 사용합니다.

**참조**: `common.exception.BusinessException`, `common.exception.ErrorResponse`, `common.exception.value.ErrorCode`

**에러 응답 예시(JSON)**:
```json
{
  "status": 400,
  "code": "INVALID_INPUT_VALUE",
  "message": "잘못된 값의 파라미터입니다.",
  "errors": [
    {
      "field": "password",
      "value": "",
      "reason": "비밀번호를 입력해주세요."
    }
  ]
}
```

```java
import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

// 예외 발생 (static import 사용)
throw new BusinessException(MEMBER_NOT_FOUND);
throw new BusinessException(EMAIL_ALREADY_EXISTS);
```

**ErrorCode 네이밍 규칙**:
- **enum 이름**: 의미 있는 영어 이름 (예: `MEMBER_NOT_FOUND`, `TOKEN_EXPIRED`)
- **code 필드**: Enum 이름과 동일하게 사용
- 400대: 클라이언트 오류, 500대: 서버 오류

**사용 규칙**:
- 반드시 `static import`로 사용하여 코드 간결성 유지
- `ErrorCode.MEMBER_NOT_FOUND` ❌ → `MEMBER_NOT_FOUND` ✅
</rule>

---

<rule id="7" category="testing" severity="high">
## 7. 테스트 코드 컨벤션

**RULE**: JUnit5 기준으로 테스트를 작성하고, Given/When/Then 구조를 사용합니다.

```java
import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

@Test
void 회원_조회_시_존재하지_않으면_예외가_발생한다() {
  // given
  UUID nonExistentId = UUID.randomUUID();

  // when & then
  assertThatThrownBy(() -> memberService.findById(nonExistentId))
      .isInstanceOf(BusinessException.class)
      .hasFieldOrPropertyWithValue("errorCode", MEMBER_NOT_FOUND);
}
```
</rule>

---

<rule id="8" category="style" severity="high">
## 8. 코드 포맷터 및 스타일

**RULE**: 세부적인 스타일은 Spotless(Naver Eclipse Formatter)가 책임을 지므로 에이전트들은 구현에 집중합니다.

```bash
# 포맷 검사 (CI에서 활용)
./gradlew spotlessCheck

# 포맷 자동 적용
./gradlew spotlessApply
```
</rule>

---

<rule id="9" category="logging" severity="high">
## 9. 로깅 규칙

**RULE**: `System.out.println` 사용을 금지하고, `@Slf4j` 어노테이션을 사용합니다.

**로그 레벨**:
- `DEBUG`: 개발용 상세 로그
- `INFO`: 상태/흐름 (정상 동작 기록)
- `WARN`: 비정상 징후 (예외 처리됐지만 주의 필요)
- `ERROR`: 치명적 오류

**주의**: 비밀번호, 토큰 등 민감 정보는 로그에 출력하지 않습니다.

```java
// ❌ NEVER
System.out.println("user: " + user);

// ✅ ALWAYS
@Slf4j
public class MemberService {
    log.info("회원 조회 - memberId: {}", memberId);
    log.warn("존재하지 않는 회원 조회 시도 - memberId: {}", memberId);
    log.error("예상치 못한 오류 발생", e);
}
```
</rule>

---

<rule id="10" category="documentation" severity="high">
## 10. API 문서화 (Swagger)

**RULE**: Controller 클래스의 가독성을 위해 **Swagger 어노테이션을 별도 인터페이스(`*Docs`)로 분리**합니다.

**구조**:
- `{Domain}ControllerDocs.java`: Swagger 어노테이션 (`@Tag`, `@Operation`, `@ApiResponses` 등) 정의
- `{Domain}Controller.java`: 비즈니스 로직에만 집중 (`@RestController`, `@GetMapping` 등)

**추가 규칙**:
- `@Login`으로 주입받는 인증 사용자 식별자는 클라이언트 요청 파라미터가 아니므로, Swagger 노출 방지를 위해 반드시 `@Parameter(hidden = true)`를 함께 선언합니다.
- 즉 `@Login UUID memberId` ❌, `@Parameter(hidden = true) @Login UUID memberId` ✅

**구현 예시**:

**1. Docs Interface**
```java
@Tag(name = "회원 API", description = "회원 관련 기능입니다.")
public interface MemberControllerDocs {

  @Operation(summary = "회원 정보 조회", description = "현재 로그인한 회원의 정보를 조회합니다.")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "회원 정보 조회 성공"),
      @ApiResponse(responseCode = "401", description = "인증 실패")
  })
  ResponseEntity<Response<MemberDto>> getMyProfile(@Parameter(hidden = true) @Login UUID memberId);
}
```

**2. Controller Implementation**
- `MemberController`는 `implements MemberControllerDocs`를 선언하여 인터페이스를 구현합니다.
- Controller 클래스에는 `@RestController`, `@RequestMapping`, 매핑 어노테이션과 비즈니스 로직만 작성합니다.
</rule>
