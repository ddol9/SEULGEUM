# 슬기로운 금융생활 — API 명세서

---

## 공통 사항

> 모든 API 경로는 `/api/v1/` 또는 `/api/` 로 시작합니다. (인증 관련은 `/api/auth/`, 게임/보고서는 `/api/v1/` 또는 `/api/` 사용)

### 공통 헤더

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `Authorization` | String | 필수 | Access Token (Bearer) |

### 공통 응답 구조

```json
{
  "status": 200,
  "message": "성공 메시지",
  "data": { }
}
```

### 공통 에러 응답 구조

```json
{
  "status": 400,
  "code": "ERROR_CODE",
  "message": "에러 메시지",
  "errors": []
}
```

400 에러의 경우 `errors` 배열에 필드별 상세 오류가 포함됩니다:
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

### 공통 에러 코드

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 401 | `INVALID_TOKEN` | 유효하지 않은 토큰 |
| 401 | `TOKEN_EXPIRED` | 만료된 토큰 |
| 403 | `ACCESS_DENIED` | 접근 권한 없음 |
| 404 | `NOT_FOUND` | 리소스를 찾을 수 없음 |
| 409 | `CONFLICT` | 중복 데이터 충돌 |
| 500 | `INTERNAL_SERVER_ERROR` | 서버 내부 오류 |

---

# 1. 회원

## 1-1. 로그인

소셜 로그인 후 회원 정보를 등록합니다. 최초 로그인 시 회원이 자동 생성됩니다.

> 백엔드가 구글과 직접 통신하는 방식으로 구현됩니다. 프론트엔드는 아래 URL로 사용자를 이동시키기만 하면 됩니다.

### 로그인 진입

```
GET /api/v1/oauth2/authorization/google
```

- Request Body 없음
- 프론트엔드가 이 URL로 사용자를 이동시키면 끝
- 이후 구글 로그인 → 백엔드 처리 → 프론트엔드로 리다이렉트까지 백엔드가 자동 처리

### 로그인 완료 후 프론트엔드 수신

백엔드가 1회용 임시코드 발급 후 아래 주소로 리다이렉트합니다.

```
GET http://localhost:5173/auth/callback/google?code={임시코드}
```

| 항목 | 전달 방식 | 설명 |
|------|----------|------|
| `code` | Query String | 30초짜리 1회용 임시코드 (UUID). 실제 JWT 발급에 사용 |

> 프론트엔드는 code를 받은 즉시 1-2 API를 호출해야 합니다. 30초 초과 시 만료됩니다.

**에러**

| HTTP 상태 | 코드 | 설명 |
|-----------|------|------|
| 401 | `INVALID_PROVIDER_TOKEN` | 구글 인증 실패 |

---

## 1-2. Access Token 발급 (임시코드 교환)

1회용 임시코드를 실제 Access Token으로 교환합니다.

```
POST /api/v1/auth/token
```

- 응답 시 `refreshToken`이 HttpOnly Cookie로 자동 세팅됩니다.

**Request Body**

| 이름 | 유형 | 필수 | 설명 |
|------|------|------|------|
| `code` | String | 필수 | 로그인 콜백에서 받은 1회용 임시코드 |

**요청 예시**

```json
{
  "code": "550e8400-e29b-41d4-a716-446655440000"
}
```

**응답 예시**

```json
{
  "status": 200,
  "message": "로그인 성공",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "memberId": "2bda4962-1e23-43e5-ada0-1857a7aeecc6",
    "name": "홍길동",
    "email": "hong@example.com",
    "hasActiveSession": false
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
|------|------|
| `accessToken` | 이후 모든 API 요청의 Authorization 헤더에 담아야 하는 인증 토큰 |
| `memberId` | 서버에서 발급한 회원 고유 ID |
| `name` | 소셜 로그인 제공사에서 가져온 이름. `null`일 수 있음 |
| `email` | 소셜 로그인 제공사에서 가져온 이메일. `null`일 수 있음 |
| `hasActiveSession` | 해당 계정에 진행 중인 게임 세션이 있는지 여부 |

**응답 헤더**

| 헤더 | 설명 |
|------|------|
| `Set-Cookie: refreshToken=...; HttpOnly` | Refresh Token 쿠키 자동 세팅. JS에서 직접 접근 불가 |

**에러**

| HTTP 상태 | 코드 | 설명 |
|-----------|------|------|
| 401 | `INVALID_AUTH_CODE` | 코드가 존재하지 않거나 만료됨 (30초 초과) |

---

## 1-3. Access Token 재발급

Access Token 만료 시 Refresh Token을 이용해 새로운 Access Token을 발급합니다.

```
POST /api/v1/auth/reissue
```

- Request Body 없음
- Refresh Token은 HttpOnly Cookie로 자동 전송됨

**응답 예시**

```json
{
  "status": 200,
  "message": "토큰 재발급 성공",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs..."
  }
}
```

**에러**

| HTTP 상태 | 코드 | 설명 |
|-----------|------|------|
| 401 | `INVALID_TOKEN` | Refresh Token 서명이 유효하지 않음 |
| 401 | `TOKEN_EXPIRED` | Refresh Token JWT 자체가 만료됨 |
| 401 | `REFRESH_TOKEN_EXPIRED` | Redis에 저장된 Refresh Token 없음. 재로그인 필요 |
| 401 | `TOKEN_MISMATCH` | 쿠키의 Refresh Token이 Redis에 저장된 값과 불일치 |
| 400 | `MISSING_COOKIE` | `refreshToken` 쿠키 누락 |

---

## 1-4. 로그아웃

로그아웃 처리 후 Refresh Token을 무효화합니다.

```
POST /api/v1/auth/logout
```

- Request Body 없음
- Authorization 헤더에 Access Token 필요
- 서버에서 Redis의 Refresh Token 즉시 삭제
- HttpOnly Cookie 만료 처리

**응답 예시**

```json
{
  "status": 200,
  "message": "로그아웃 성공",
  "data": {}
}
```

**에러**

| HTTP 상태 | 코드 | 설명 |
|-----------|------|------|
| 401 | `INVALID_TOKEN` | 유효하지 않은 토큰 |

---

## 1-5. 회원 정보 조회

현재 로그인한 회원의 정보를 조회합니다.

```
GET /api/v1/members/me
```

**응답 예시**

```json
{
  "status": 200,
  "message": "회원 정보 조회 성공",
  "data": {
    "memberId": "550e8400-e29b-41d4-a716-446655440000",
    "provider": "GOOGLE",
    "name": "홍길동",
    "email": "hong@example.com",
    "createdAt": "2025-01-01T09:00:00"
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
|------|------|
| `memberId` | 서버에서 발급한 회원 고유 ID |
| `provider` | 가입에 사용한 소셜 로그인 제공사. `GOOGLE`, `NAVER`, `KAKAO` 중 하나 |
| `name` | 소셜 로그인 제공사에서 가져온 이름. `null`일 수 있음 |
| `email` | 소셜 로그인 제공사에서 가져온 이메일. `null`일 수 있음 |
| `createdAt` | 회원 가입 일시 (ISO 8601) |

**에러**

| HTTP 상태 | 코드 | 설명 |
|-----------|------|------|
| 401 | `INVALID_TOKEN` | 유효하지 않은 토큰 |
---

## 2. 게임 세션

### 2-1. 메인 페이지 세션 정보 조회

메인 페이지 로딩 시 호출합니다. `IN_PROGRESS` 상태의 세션이 있으면 이어하기를 활성화합니다. 새로고침을 고려하여 별도 API로 분리합니다.

```
GET /api/v1/sessions
```

**응답 예시**

```json
{
  "status": 200,
  "message": "세션 정보 조회 성공",
  "data": {
    "hasActiveSession": true,
    "session": {
      "sessionId": "550e8400-e29b-41d4-a716-446655440001",
      "status": "IN_PROGRESS",
      "currentMonth": 3,
      "currentWeek": 2,
      "nextMonth": 3,
      "nextWeek": 3,
      "balance": 500000
    }
  }
}
```

> `hasActiveSession`이 `false`이면 `session`은 `null`로 반환합니다.

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `hasActiveSession` | 진행 중인 세션 존재 여부. `true`면 이어하기 버튼 활성화 |
| `session` | 진행 중인 세션 정보. `hasActiveSession`이 `false`이면 `null` |
| `session.sessionId` | 게임 세션 고유 ID |
| `session.status` | 세션 상태. `IN_PROGRESS`, `COMPLETED`, `ABANDONED` |
| `session.currentMonth` | 현재 진행 중인 월 (1~6) |
| `session.currentWeek` | 현재 진행 중인 주차 (0~4). 이어하기 진입 시 에피소드 조회 API의 `week` 파라미터로 사용 |
| `session.nextMonth` | 현재 세션 진행 위치 이후 다음으로 이동할 월 |
| `session.nextWeek` | 현재 세션 진행 위치 이후 다음으로 이동할 주차 |
| `session.balance` | 현재 세션의 잔액 |

---

### 2-2. 새 게임 세션 생성 (새로하기)

새 게임을 시작합니다. 닉네임과 성별을 입력받아 세션을 생성하고, 프롤로그 대사를 함께 반환합니다. 기존에 진행 중인 세션이 있다면 해당 세션은 `ABANDONED`로 전환한 뒤 새 세션을 생성합니다.

```
POST /api/v1/sessions
```

**Request Body**

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `nickname` | String | 필수 | 게임 내 닉네임 |
| `gender` | String | 필수 | 성별 (`MAN`, `WOMAN`) |

**요청 예시**

```json
{
  "nickname": "희망이",
  "gender": "WOMAN"
}
```

**응답 예시**

```json
{
  "status": 201,
  "message": "세션 생성 성공",
  "data": {
    "sessionId": "550e8400-e29b-41d4-a716-446655440001",
    "nickname": "희망이",
    "gender": "WOMAN",
    "prologue": {
      "episodeId": "550e8400-e29b-41d4-a716-446655440010",
      "title": "프롤로그",
      "scenes": [
        {
          "sceneOrder": 1,
          "backgroundKey": "office_day",
          "backgroundSubKey": null,
          "dialogues": [
            {
              "dialogueOrder": 1,
              "speaker": "SYSTEM",
              "talk": "6개월 후, 노트북을 살 수 있을까요?",
              "characterKey": null,
              "emotion": null,
              "sfxKey": null
            }
          ]
        }
      ]
    }
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `sessionId` | 생성된 게임 세션 고유 ID. 이후 모든 게임 진행 API 호출 시 사용 |
| `nickname` | 게임 내 닉네임 |
| `gender` | 성별. `MAN`, `WOMAN` 중 하나 |
| `prologue` | 프로로그 에피소드 전체 정보 |
| `prologue.episodeId` | 프로로그 에피소드 ID |
| `prologue.title` | 프로로그 제목 |
| `prologue.scenes` | 게임 시작 시 순서대로 재생할 프롤로그 씬 목록 |
| `prologue.scenes[].sceneOrder` | 씬 순서 |
| `prologue.scenes[].backgroundKey` | 배경 이미지 에셋 키 |
| `prologue.scenes[].dialogues[].speaker` | 대사를 말하는 화자. `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` |
| `prologue.scenes[].dialogues[].talk` | 화면에 표시할 대사 텍스트 |
| `prologue.scenes[].dialogues[].characterKey` | 캐릭터 이미지 에셋 키. `SYSTEM` 화자이거나 없으면 `null` |
| `prologue.scenes[].dialogues[].emotion` | 캐릭터 표정 에셋 키. `characterKey`가 `null`이면 함께 `null` |
| `prologue.scenes[].dialogues[].sfxKey` | 효과음 에셋 키. 없으면 `null` |

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 400 | `INVALID_GENDER` | 유효하지 않은 성별 값 |

---

## 3. 에피소드 진행

### 3-1. 에피소드 조회

`month`, `week`에 해당하는 에피소드 데이터를 반환합니다.

> `month=1, week=0`이면 **PROLOGUE**, 그 외 `week=0`이면 **QUIZ**, `week=1~3`이면 **STORY**, `week=4`이면 **SEMINAR**를 반환합니다.

```
GET /api/sessions/{sessionId}/episodes?month={month}&week={week}
```

**Path Variable**

| 이름 | 유형 | 설명 |
| --- | --- | --- |
| `sessionId` | String (UUID) | 게임 세션 ID |

**Query Parameter**

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `month` | Integer | 필수 | 월 (1~6) |
| `week` | Integer | 필수 | 주차 (0~4) |

**응답 예시 — PROLOGUE**

```json
{
  "status": 200,
  "message": "에피소드 조회 성공",
  "data": {
    "type": "PROLOGUE",
    "result": {
      "episodeId": "ep-uuid",
      "title": "금융 생활을 시작하는 나",
      "scenes": [
        {
          "sceneOrder": 1,
          "backgroundKey": "office_day",
          "backgroundSubKey": null,
          "dialogues": [
            {
              "dialogueOrder": 1,
              "speaker": "ME",
              "talk": "안녕하세요, 저는 김싸피예요.",
              "characterKey": "me_default",
              "emotion": "neutral",
              "sfxKey": null
            }
          ]
        }
      ]
    }
  }
}
```

> `talk` 필드의 `{nickname}` 플레이스홀더는 세션 닉네임으로 치환되어 반환됩니다. 선택지(choices)는 없습니다.

**응답 필드 설명 — PROLOGUE**

| 필드 | 설명 |
| --- | --- |
| `type` | 에피소드 유형. `PROLOGUE` |
| `result.episodeId` | 에피소드 고유 ID |
| `result.title` | 프롤로그 제목 |
| `result.scenes` | 순서대로 재생할 씬 목록 |
| `result.scenes[].sceneOrder` | 씬 재생 순서. 오름차순으로 재생 |
| `result.scenes[].backgroundKey` | 씬 배경 이미지 에셋 키 |
| `result.scenes[].backgroundSubKey` | 씬 배경 이미지 에셋 서브 키. 없으면 `null` |
| `result.scenes[].dialogues` | 씬 내 순서대로 출력할 대사 목록 |
| `result.scenes[].dialogues[].dialogueOrder` | 씬 내 대사 출력 순서. 오름차순으로 재생 |
| `result.scenes[].dialogues[].speaker` | 화자. `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` 중 하나 |
| `result.scenes[].dialogues[].talk` | 화면에 표시할 대사 텍스트. `{nickname}` 포함 시 세션 닉네임으로 치환됨 |
| `result.scenes[].dialogues[].characterKey` | 대사 재생 시 표시할 캐릭터 이미지 에셋 키. 없으면 `null` |
| `result.scenes[].dialogues[].emotion` | 캐릭터 표정 에셋 키. `characterKey`가 `null`이면 함께 `null` |
| `result.scenes[].dialogues[].sfxKey` | 대사 재생 시 함께 출력할 효과음 에셋 키. 없으면 `null` |

---

**응답 예시 — STORY**

```json
{
  "status": 200,
  "message": "에피소드 조회 성공",
  "data": {
    "type": "STORY",
    "result": {
      "episodeId": "ep-uuid",
      "title": "스마트워치가 갖고 싶어",
      "scenes": [
        {
          "sceneOrder": 1,
          "backgroundKey": "home_morning",
          "backgroundSubKey": null,
          "dialogues": [
            {
              "dialogueOrder": 1,
              "speaker": "ME",
              "talk": "출근하다가 스마트워치 광고를 봤어.",
              "characterKey": "me_default",
              "emotion": "neutral",
              "sfxKey": null
            }
          ]
        }
      ],
      "choices": [
        {
          "choiceId": "choice-uuid-a",
          "displayCost": "30만원 소비",
          "description": "지금 바로 구매한다."
        },
        {
          "choiceId": "choice-uuid-b",
          "displayCost": "0원",
          "description": "다음에 사기로 한다."
        }
      ]
    }
  }
}
```

**응답 필드 설명 — STORY**

| 필드 | 설명 |
| --- | --- |
| `type` | 에피소드 유형. `STORY` |
| `result.episodeId` | 에피소드 고유 ID. 선택지 선택 API 호출 시 사용 |
| `result.title` | 에피소드 제목 |
| `result.scenes` | 선택지 화면 전까지 순서대로 재생할 씬 목록 |
| `result.scenes[].sceneOrder` | 씬 재생 순서. 오름차순으로 재생 |
| `result.scenes[].backgroundKey` | 씬 배경 이미지 에셋 키 |
| `result.scenes[].backgroundSubKey` | 씬 보조 배경 이미지 에셋 키. 없으면 `null` |
| `result.scenes[].dialogues` | 씬 내 순서대로 출력할 대사 목록 |
| `result.scenes[].dialogues[].dialogueOrder` | 씬 내 대사 출력 순서. 오름차순으로 재생 |
| `result.scenes[].dialogues[].speaker` | 화자. `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` 중 하나 |
| `result.scenes[].dialogues[].talk` | 화면에 표시할 대사 텍스트 |
| `result.scenes[].dialogues[].characterKey` | 대사 재생 시 표시할 캐릭터 이미지 에셋 키. 없으면 `null` |
| `result.scenes[].dialogues[].emotion` | 캐릭터 표정 에셋 키. `characterKey`가 `null`이면 함께 `null` |
| `result.scenes[].dialogues[].sfxKey` | 대사 재생 시 함께 출력할 효과음 에셋 키. 없으면 `null` |
| `result.choices` | 사용자에게 제시할 선택지 목록. 항상 2개(A/B) |
| `result.choices[].choiceId` | 선택지 고유 ID. 선택지 선택 API의 `choiceId`로 사용 |
| `result.choices[].displayCost` | 선택지에 표시할 비용 텍스트 (예: `30만원 소비`, `0원`) |
| `result.choices[].description` | 선택지 설명 텍스트 |

---

**응답 예시 — QUIZ**

```json
{
  "status": 200,
  "message": "에피소드 조회 성공",
  "data": {
    "type": "QUIZ",
    "result": {
      "episodeId": "ep-uuid",
      "title": "2월 복습 퀴즈",
      "questions": [
        {
          "questionId": "q-uuid",
          "questionOrder": 1,
          "questionText": "스미싱 문자를 받았을 때 올바른 행동은?",
          "choices": [
            { "choiceId": "c-uuid-a", "choiceText": "링크를 클릭한다." },
            { "choiceId": "c-uuid-b", "choiceText": "문자를 삭제한다." }
          ]
        }
      ]
    }
  }
}
```

**응답 필드 설명 — QUIZ**

| 필드 | 설명 |
| --- | --- |
| `type` | 에피소드 유형. `QUIZ` |
| `result.episodeId` | 에피소드 고유 ID |
| `result.title` | 퀴즈 에피소드 제목 |
| `result.questions` | 퀴즈 문항 목록. 항상 5개 |
| `result.questions[].questionId` | 문항 고유 ID. 퀴즈 답안 저장 API의 `questionId`로 사용 |
| `result.questions[].questionOrder` | 문항 출력 순서 (1~5) |
| `result.questions[].questionText` | 문항 텍스트 |
| `result.questions[].choices` | 보기 목록 |
| `result.questions[].choices[].choiceId` | 보기 고유 ID. 퀴즈 답안 저장 API의 `choiceId`로 사용 |
| `result.questions[].choices[].choiceText` | 보기 텍스트 |

---

**응답 예시 — SEMINAR (세미나 데이터는 추후 수정될 예정)**

```json
{
  "status": 200,
  "message": "에피소드 조회 성공",
  "data": {
    "type": "SEMINAR",
    "result": {
      "episodeId": "ep-uuid",
      "seminarTitle": "1월 학습 (돈이 무엇인지 알아보기)",
      "summary": "돈의 기본 개념과 필요성 알아보기",
      "sections": [
        {
          "id": "section-uuid",
          "displayOrder": 1,
          "title": "돈은 무엇일까?",
          "summary": null,
          "slidePoints": [
            {
              "id": "point-uuid",
              "displayOrder": 1,
              "header": "돈은 물건을 살 때 쓰는 것",
              "description": null,
              "slideItems": [
                { "id": "item-uuid-1", "displayOrder": 1, "content": "돈으로 물건을 살 수 있어요" },
                { "id": "item-uuid-2", "displayOrder": 2, "content": "돈이 없으면 물건을 사기 어려워요" },
                { "id": "item-uuid-3", "displayOrder": 3, "content": "우리는 매일 돈을 사용해요" }
              ]
            }
          ]
        }
      ]
    }
  }
}
```

**응답 필드 설명 — SEMINAR**

| 필드 | 설명 |
| --- | --- |
| `type` | 에피소드 유형. `SEMINAR` |
| `result.episodeId` | 에피소드 고유 ID |
| `result.seminarTitle` | 강의 제목 |
| `result.summary` | 강의 요약 텍스트. 없으면 `null` |
| `result.sections` | 강의 섹션 목록 |
| `result.sections[].id` | 섹션 고유 ID |
| `result.sections[].displayOrder` | 섹션 표시 순서 |
| `result.sections[].title` | 섹션 제목 |
| `result.sections[].summary` | 섹션 요약. 없으면 `null` |
| `result.sections[].slidePoints` | 슬라이드 포인트 목록 |
| `result.sections[].slidePoints[].id` | 슬라이드 포인트 고유 ID |
| `result.sections[].slidePoints[].displayOrder` | 슬라이드 포인트 표시 순서 |
| `result.sections[].slidePoints[].header` | 슬라이드 제목 |
| `result.sections[].slidePoints[].description` | 슬라이드 부제목. 없으면 `null` |
| `result.sections[].slidePoints[].slideItems` | 슬라이드 항목 목록 |
| `result.sections[].slidePoints[].slideItems[].id` | 항목 고유 ID |
| `result.sections[].slidePoints[].slideItems[].displayOrder` | 항목 표시 순서 |
| `result.sections[].slidePoints[].slideItems[].content` | 항목 내용 텍스트 |

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 400 | `INVALID_EPISODE_PROGRESS` | 현재 진행 위치와 요청 month/week 불일치 |
| 403 | `FORBIDDEN` | 본인 세션이 아님 |
| 404 | `EPISODE_NOT_FOUND` | 해당 에피소드를 찾을 수 없음 |
| 409 | `SESSION_NOT_ACTIVE` | 종료되었거나 포기한 세션 |

---

### 3-2. 스토리 선택지 선택

사용자가 선택한 선택지를 처리합니다.

> **주의**: 프론트에서는 결과 대사를 모두 보여준 후에 잔액을 화면에 갱신해야 합니다.

```
POST /api/sessions/{sessionId}/episodes/{episodeId}/choices
```

**Request Body**

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `choiceId` | String (UUID) | 필수 | 선택한 선택지 ID |

**응답 예시**

```json
{
  "status": 200,
  "message": "선택지 처리 성공",
  "data": {
    "balanceDelta": -300000,
    "balanceAfter": 20000,
    "resultDialogues": [
      {
        "dialogueOrder": 1,
        "speaker": "ME",
        "talk": "결국 스마트워치를 샀다. 30만원이 사라졌어.",
        "characterKey": "me_default",
        "emotion": "sad",
        "sfxKey": "sfx_money_out",
        "backgroundKey": "room",
        "backgroundSubKey": "after_buy"
      }
    ]
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `balanceDelta` | 이번 선택으로 변화한 금액. 음수=지출, 양수=수입 |
| `balanceAfter` | 차감 후 현재 잔액. 결과 대사를 모두 보여준 뒤 화면에 반영 |
| `resultDialogues` | 선택 후 순서대로 재생할 결과 대사 목록 |
| `resultDialogues[].dialogueOrder` | 결과 대사 재생 순서. 오름차순으로 재생 |
| `resultDialogues[].speaker` | 화자. `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` 중 하나 |
| `resultDialogues[].talk` | 화면에 표시할 대사 텍스트 |
| `resultDialogues[].characterKey` | 대사 재생 시 표시할 캐릭터 이미지 에셋 키. 없으면 `null` |
| `resultDialogues[].emotion` | 캐릭터 표정 에셋 키. `characterKey`가 `null`이면 함께 `null` |
| `resultDialogues[].sfxKey` | 대사 재생 시 함께 출력할 효과음 에셋 키. 없으면 `null` |
| `resultDialogues[].backgroundKey` | 대사 재생 시 전환할 배경 이미지 에셋 키. 없으면 `null` (직전 배경 유지) |
| `resultDialogues[].backgroundSubKey` | 배경 보조 키. `backgroundKey`가 `null`이면 함께 `null` |

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 400 | `INVALID_CHOICE_FOR_EPISODE` | 해당 에피소드 소속 선택지가 아님 |
| 403 | `FORBIDDEN` | 본인 세션이 아님 |
| 404 | `CHOICE_NOT_FOUND` | 선택지를 찾을 수 없음 |
| 409 | `ALREADY_ANSWERED` | 이미 선택한 에피소드 |
| 409 | `SESSION_NOT_ACTIVE` | 종료되었거나 포기한 세션 |

---

### 3-3. 퀴즈 정답 여부 판단

퀴즈 문항의 답안을 제출하고 정답 여부를 반환합니다.

```
POST /api/sessions/{sessionId}/episodes/{episodeId}/quiz-answers
```

**Request Body**

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `questionId` | String (UUID) | 필수 | 문항 ID |
| `choiceId` | String (UUID) | 필수 | 선택한 보기 ID |

**응답 예시**

```json
{
  "status": 200,
  "message": "퀴즈 답안 여부 채점 성공",
  "data": {
    "isCorrect": true,
    "description": "돈은 물건을 사기 위해 사용해요. 음식, 옷, 필요한 물건을 살 수 있어요."
  }
}
```

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 400 | `INVALID_CHOICE_FOR_QUESTION` | 해당 문항 소속 보기가 아님 |
| 403 | `FORBIDDEN` | 본인 세션이 아님 |
| 409 | `ALREADY_ANSWERED` | 이미 제출한 퀴즈 |
| 409 | `SESSION_NOT_ACTIVE` | 종료되었거나 포기한 세션 |

---

### 3-4. 세이브 포인트 (주차 전환)

주차가 바뀔 때마다 호출합니다. Redis에 임시 저장된 선택 데이터와 잔액을 DB에 반영하고, 세션의 `currentMonth`, `currentWeek`를 갱신합니다. 서버에서 세션의 현재 진행 위치를 기준으로 처리하므로 Request Body가 없습니다.

```
POST /api/sessions/{sessionId}/save-point
```

**응답 예시**

```json
{
  "status": 200,
  "message": "세이브 포인트 완료",
  "data": {
    "balance": 320000,
    "balanceDelta": 50000,
    "savedMonth": 2,
    "savedWeek": 2,
    "nextMonth": 2,
    "nextWeek": 3
  }
}
```

| 필드 | 설명 |
| --- | --- |
| `balance` | 세이브 포인트 처리 후 최종 잔액 |
| `balanceDelta` | 이번 회차에서 변화한 금액 |
| `savedMonth` | 저장된 회차의 월 (1~6) |
| `savedWeek` | 저장된 회차의 주차 (0~4) |
| `nextMonth` | 다음으로 이동할 월 |
| `nextWeek` | 다음으로 이동할 주차 |

> `nextMonth`, `nextWeek`가 `null`이면 세션이 종료된 것이니, 보고서 생성 API를 호출하세요.

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 403 | `SESSION_ACCESS_DENIED` | 본인 세션이 아님 |
| 404 | `SESSION_NOT_FOUND` | 세션 없음 |
| 409 | `SESSION_NOT_ACTIVE` | 종료되었거나 포기한 세션 |

---

## 4. 가계부

### 4-1. 월별 가계부 조회

```
GET /api/sessions/{sessionId}/account-book?month={month}
```

**응답 예시**

```json
{
  "status": 200,
  "message": "월별 가계부 조회 성공",
  "data": {
    "month": 2,
    "currentBalance": 320000,
    "totalIncome": 1500000,
    "totalExpense": -870000,
    "entries": [
      {
        "entryId": "entry-uuid",
        "entryType": "INCOME",
        "title": "월급",
        "description": "2월 급여",
        "amount": 1500000,
        "occurredAt": "2025-02-01T09:00:00"
      },
      {
        "entryId": "entry-uuid",
        "entryType": "FIXED_EXPENSE",
        "title": "월세",
        "description": null,
        "amount": -400000,
        "occurredAt": "2025-02-01T09:00:01"
      },
      {
        "entryId": "entry-uuid",
        "entryType": "CHOICE",
        "title": "배달 음식 충동소비",
        "description": null,
        "amount": -35000,
        "occurredAt": "2025-02-03T12:00:00"
      }
    ]
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `entries[].entryType` | 항목 유형. `INCOME`(수입), `FIXED_EXPENSE`(고정지출), `CHOICE`(선택지 소비), `ADJUSTMENT`(조정) |
| `entries[].amount` | 변화 금액. 음수=지출, 양수=수입 |

---

## 5. 채팅 (FastAPI API 호출 / 프론트 ↔ Spring Boot ↔ AI)

### 5-1. 채팅 메시지 전송

피싱범 페르소나 챗봇(FastAPI)에 메시지를 전송하고 AI 답변을 반환합니다.

```
POST /api/sessions/{sessionId}/chat
```

**Request Body**

| 이름 | 유형 | 필수/선택 | 설명 |
| --- | --- | --- | --- |
| `persona` | String | 필수 | 채팅 상대 페르소나 (예: `SMISHING`, `ROMANCE_SCAM`) |
| `message` | String | 필수 | 사용자가 입력한 채팅 내용 |

**응답 예시**

```json
{
  "status": 200,
  "message": "채팅 전송 성공",
  "data": {
    "reply": "네, 고객님. 지금 바로 링크를 클릭하셔서 주소를 입력해 주세요."
  }
}
```

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 403 | `FORBIDDEN` | 본인 세션이 아님 |
| 502 | `AI_SERVER_ERROR` | FastAPI 서버 호출 실패 |

---

## 6. 진단 보고서

### 6-1. 보고서 생성

게임 종료 후 호출합니다. Spring Boot가 FastAPI를 내부적으로 호출하여 AI 분석 텍스트를 생성합니다.

```
POST /api/sessions/{sessionId}/reports
```

**Spring → FastAPI 내부 요청 바디**

```json
{
  "sessionId": "2bda4962-1e23-43e5-ada0-1857a7aeecc6",
  "finalBalance": 320000,
  "storyChoices": [
    {
      "episodeKey": "episode-1w-earphone",
      "episodeTitle": "이어폰 구매 유혹",
      "selectedOption": "A",
      "description": "20만원짜리 무선 이어폰을 바로 구매했다",
      "balanceDelta": -200000,
      "reportCategory": "IMPULSE"
    }
  ],
  "quizSummary": {
    "totalCount": 10,
    "correctCount": 7,
    "wrongQuestions": [
      {
        "questionText": "신용카드 리볼빙 서비스란 무엇인가?",
        "correctAnswer": "일부 금액만 결제하고 나머지를 다음 달로 이월하는 서비스"
      }
    ]
  }
}
```

**내부 요청 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `sessionId` | 게임 세션 고유 ID |
| `finalBalance` | 게임 종료 시 최종 잔액 |
| `storyChoices` | 스토리 선택 이력 목록 |
| `storyChoices[].reportCategory` | 보고서 분류 값. `IMPULSE`, `FRAUD`, `FINANCIAL`, `NONE` |
| `quizSummary.totalCount` | 전체 퀴즈 수 |
| `quizSummary.correctCount` | 맞힌 퀴즈 수 |
| `quizSummary.wrongQuestions` | 오답 문항 목록 |
| `quizSummary.wrongQuestions[].questionText` | 오답 문제 본문 |
| `quizSummary.wrongQuestions[].correctAnswer` | 해당 문제 정답 |

**`reportCategory` 값 설명**

| 값 | 설명 |
| --- | --- |
| `IMPULSE` | 충동소비 선택 |
| `FRAUD` | 금융사기 위협 상황 |
| `FINANCIAL` | 올바른 금융 행동 |
| `NONE` | 분류 없음 |

**FastAPI → Spring 내부 응답 바디**

```json
{
  "sessionId": "2bda4962-1e23-43e5-ada0-1857a7aeecc6",
  "feedback": {
    "FinKnow": "퀴즈 10문제 중 7문제를 맞혔습니다.",
    "FinAct": "고정지출을 꼬박꼬박 납부하는 안정적인 금융 습관을 보여줬습니다.",
    "FinImpulse": "충동구매 상황에서 2회 즉각 소비를 선택했습니다.",
    "FinCheat": "스미싱 문자 상황에서 올바르게 대응했습니다.",
    "FinAll": "전반적으로 안정적인 금융 생활을 영위하고 있습니다."
  }
}
```

> `endingGrade`는 FastAPI 응답에 포함되지 않습니다.
> Spring Boot가 `finalBalance`만을 기준으로 `endingGrade`를 계산합니다.
> 카운트 3종은 스토리 선택 이력을 기준으로 별도 집계하여 `diagnosis_reports`에 저장합니다.

**응답 예시**

```json
{
  "status": 202,
  "message": "보고서 생성 요청 성공",
  "data": {}
}
```

> 202는 요청 접수만 된 상태입니다. 보고서 생성 완료 후 6-3 API로 결과를 확인하세요.

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 403 | `FORBIDDEN` | 본인 세션이 아님 |
| 409 | `REPORT_ALREADY_EXISTS` | 이미 보고서가 존재함 |
| 409 | `SESSION_NOT_COMPLETED` | 게임이 아직 완료되지 않음 |
| 502 | `AI_SERVER_ERROR` | FastAPI 서버 호출 실패 |

---

### 6-2. 보고서 목록 조회

```
GET /api/v1/reports
```

**응답 예시**

```json
{
  "status": 200,
  "message": "보고서 목록 조회 성공",
  "data": {
    "reports": [
      {
        "reportId": "report-uuid",
        "sessionId": "session-uuid",
        "endingGrade": "A",
        "finalBalance": 720000,
        "impulseCount": 2,
        "fraudCount": 0,
        "financialBehaviorCount": 4,
        "createdAt": "2025-06-30T18:00:00"
      }
    ]
  }
}
```

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `reports` | 보고서 목록. 생성일 내림차순 정렬 |
| `reports[].reportId` | 보고서 고유 ID. 상세 조회 API 호출 시 사용 |
| `reports[].sessionId` | 해당 보고서가 속한 게임 세션 ID |
| `endingGrade` | 백엔드가 별도 계산하여 저장한 최종 등급. `S`, `A`, `B`, `F` 중 하나 |
| `finalBalance` | 게임 종료 시 최종 잔액 |
| `impulseCount` | 백엔드가 집계하여 저장한 충동소비 선택 횟수 |
| `fraudCount` | 백엔드가 집계하여 저장한 사기 피해 선택 횟수 |
| `financialBehaviorCount` | 백엔드가 집계하여 저장한 올바른 금융 행동 횟수 |
| `createdAt` | 보고서 생성 일시 (ISO 8601) |

---

### 6-3. 보고서 상세 조회

```
GET /api/v1/reports/{reportId}
```

**응답 예시**

```json
{
  "status": 200,
  "message": "보고서 상세 조회 성공",
  "data": {
    "reportId": "report-uuid",
    "sessionId": "session-uuid",
    "endingGrade": "A",
    "finalBalance": 720000,
    "impulseCount": 2,
    "fraudCount": 0,
    "financialBehaviorCount": 4,
    "feedback": {
      "finKnow": "퀴즈 10문제 중 7문제를 맞혔습니다.",
      "finAct": "고정지출을 꼬박꼬박 납부하는 안정적인 금융 습관을 보여줬습니다.",
      "finImpulse": "충동구매 상황에서 2회 즉각 소비를 선택했습니다.",
      "finCheat": "스미싱 문자 상황에서 올바르게 대응했습니다.",
      "finAll": "전반적으로 안정적인 금융 생활을 영위하고 있습니다."
    },
    "createdAt": "2025-06-30T18:00:00"
  }
}
```

**Path Variable**

| 이름 | 유형 | 설명 |
| --- | --- | --- |
| `reportId` | String (UUID) | 보고서 고유 ID |

**응답 필드 설명**

| 필드 | 설명 |
| --- | --- |
| `endingGrade` | 백엔드가 별도 계산하여 저장한 최종 등급 |
| `impulseCount` | 백엔드가 집계하여 저장한 충동소비 선택 횟수 |
| `fraudCount` | 백엔드가 집계하여 저장한 사기 피해 선택 횟수 |
| `financialBehaviorCount` | 백엔드가 집계하여 저장한 올바른 금융 행동 횟수 |
| `feedback.finKnow` | 금융 지식 퀴즈 결과 기반 피드백 |
| `feedback.finAct` | 금융 행동 전반에 대한 피드백 |
| `feedback.finImpulse` | 충동소비 성향 관련 피드백 |
| `feedback.finCheat` | 금융사기 대응 관련 피드백 |
| `feedback.finAll` | AI가 생성한 종합 피드백 |

**에러**

| HTTP 상태 | 코드 | 설명 |
| --- | --- | --- |
| 403 | `SESSION_ACCESS_DENIED` | 본인 세션이 아님 |
| 404 | `SESSION_NOT_FOUND` | 세션을 찾을 수 없음 |
| 404 | `REPORT_NOT_FOUND` | 보고서를 찾을 수 없음 |
| 500 | `REPORT_GENERATION_FAILED` | AI 분석 중 오류 발생 |

---

### 6-4. 최근 7회 보고서 비교 (대시보드)

```
GET /api/reports/dashboard
```

**응답 예시**

```json
{
  "status": 200,
  "message": "보고서 비교 조회 성공",
  "data": {
    "reports": [
      {
        "reportId": "report-uuid-1",
        "sessionId": "session-uuid-1",
        "endingGrade": "B",
        "finalBalance": 520000,
        "impulseCount": 4,
        "fraudCount": 1,
        "financialBehaviorCount": 2,
        "feedback": {
          "FinAll": "충동소비 빈도가 높아 소비 전 점검이 필요합니다."
        },
        "createdAt": "2025-03-30T18:00:00"
      }
    ]
  }
}
```

> `reports`는 생성일 오름차순 정렬 (차트 렌더링 기준)
>
> 보고서 비교 API는 `endingGrade`, 카운트 3종, `feedback.FinAll`, `finalBalance`, `createdAt` 중심으로 최근 생성 보고서를 비교합니다.
