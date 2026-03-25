# Response & Exception 처리 가이드

이 문서는 슬기로운 금융생활 백엔드의 공통 응답 및 예외 처리 구조를 설명합니다.

---

## 1. 공통 응답 구조

### 1.1. Response Wrapper (`common.response.Response<T>`)

모든 API 응답은 `Response<T>` 래퍼를 사용합니다.

```java
// 조회 성공 (200 OK)
return Response.ok("성공 메시지", data);

// 데이터 없는 성공 (200 OK)
return Response.ok("성공 메시지");

// 생성 성공 (201 Created)
return Response.create("생성 성공 메시지", data);
```

**JSON 응답 예시**:
```json
{
  "status": 200,
  "message": "성공 메시지",
  "data": { }
}
```

---

## 2. 에러 응답 구조

### 2.1. ErrorResponse (`common.exception.ErrorResponse`)

```json
{
  "status": 400,
  "code": "MEMBER_NOT_FOUND",
  "message": "존재하지 않는 회원입니다.",
  "errors": []
}
```

유효성 검증 실패(400)의 경우 `errors` 배열에 필드 상세 정보 포함:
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

---

## 3. 예외 처리

### 3.1. BusinessException (`common.exception.BusinessException`)

비즈니스 로직에서 발생하는 예외는 `BusinessException`을 사용합니다.

```java
import static com.ssafy.fintech.common.exception.value.ErrorCode.*;

// ✅ static import 필수
throw new BusinessException(MEMBER_NOT_FOUND);
throw new BusinessException(SESSION_NOT_ACTIVE);
```

### 3.2. ErrorCode enum (`common.exception.value.ErrorCode`)

현재 정의된 ErrorCode 목록:

**인증 관련**:
| 코드 | HTTP | 설명 |
|------|------|------|
| `AUTHENTICATION_REQUIRED` | 401 | 로그인이 필요한 서비스 |
| `AUTHENTICATION_FAILED` | 401 | 인증 실패 |
| `OAUTH2_LOGIN_FAILED` | 401 | 소셜 로그인 실패 |
| `OAUTH2_PROVIDER_ERROR` | 502 | 소셜 로그인 제공자 통신 실패 |
| `TOKEN_EXPIRED` | 401 | 액세스 토큰 만료 |
| `REFRESH_TOKEN_EXPIRED` | 401 | 리프레시 토큰 만료 |
| `INVALID_TOKEN` | 401 | 유효하지 않은 토큰 |
| `TOKEN_MISMATCH` | 401 | 저장된 토큰 정보 불일치 |

**회원 관련**:
| 코드 | HTTP | 설명 |
|------|------|------|
| `MEMBER_NOT_FOUND` | 404 | 존재하지 않는 회원 |
| `EMAIL_ALREADY_EXISTS` | 409 | 이미 사용 중인 이메일 |

**게임 세션 관련**:
| 코드 | HTTP | 설명 |
|------|------|------|
| `INVALID_GENDER` | 400 | 유효하지 않은 성별 값 |
| `INVALID_SESSION_NICKNAME` | 400 | 유효하지 않은 닉네임 값 |
| `INVALID_SESSION_MONTH` | 400 | 유효하지 않은 월 값 |
| `INVALID_SESSION_WEEK` | 400 | 유효하지 않은 주차 값 |
| `SESSION_ALREADY_COMPLETED` | 409 | 이미 완료된 게임 세션 |
| `SESSION_ALREADY_ABANDONED` | 409 | 이미 포기된 게임 세션 |
| `INVALID_SESSION_STATUS_TRANSITION` | 409 | 허용되지 않는 게임 세션 상태 전이 |
| `INVALID_EPISODE_MONTH` | 400 | 유효하지 않은 에피소드 월 값 |
| `INVALID_EPISODE_WEEK` | 400 | 유효하지 않은 에피소드 주차 값 |
| `INVALID_EPISODE_TYPE` | 400 | 유효하지 않은 에피소드 타입 |

**시스템 관련**:
| 코드 | HTTP | 설명 |
|------|------|------|
| `INVALID_INPUT_VALUE` | 400 | 잘못된 값의 파라미터 |
| `INVALID_TYPE_VALUE` | 400 | 잘못된 타입의 파라미터 |
| `MISSING_PARAMETER` | 400 | 요청 파라미터 누락 |
| `MISSING_COOKIE` | 400 | 필수 쿠키 누락 |
| `ACCESS_DENIED` | 403 | 접근 권한 없음 |
| `API_NOT_FOUND` | 404 | API를 찾을 수 없음 |
| `METHOD_NOT_ALLOWED` | 405 | 지원하지 않는 HTTP 메서드 |
| `INTERNAL_SERVER_ERROR` | 500 | 서버 내부 오류 |

> 도메인별 에러코드(예: `SESSION_NOT_ACTIVE`, `EPISODE_NOT_FOUND` 등)는 기능 구현 시 추가합니다.

### 3.3. GlobalExceptionHandler (`common.exception.handler.GlobalExceptionHandler`)

`@RestControllerAdvice`로 전역 예외를 처리합니다. 처리하는 예외 목록:

| 예외 | 설명 |
|------|------|
| `BusinessException` | 비즈니스 예외 |
| `MethodArgumentNotValidException` | `@Valid` 검증 실패 |
| `MethodArgumentTypeMismatchException` | 파라미터 타입 불일치 |
| `ConstraintViolationException` | `@Validated` 검증 실패 |
| `MissingServletRequestParameterException` | 파라미터 누락 |
| `MissingRequestCookieException` | 쿠키 누락 |
| `HttpRequestMethodNotSupportedException` | 잘못된 HTTP 메서드 |
| `NoHandlerFoundException` | 존재하지 않는 API |
| `NoResourceFoundException` | 존재하지 않는 리소스 |
| `OAuth2AuthenticationException` | 소셜 로그인 예외 |
| `AuthenticationException` | 인증 예외 |
| `Exception` | 예상치 못한 서버 오류 |
