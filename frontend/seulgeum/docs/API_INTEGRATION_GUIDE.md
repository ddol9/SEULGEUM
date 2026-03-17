# 슬금 프론트엔드 — API 연동 가이드

> **목적**: 백엔드 API 스펙이 확정되는 즉시 기존 Mock을 실제 API 호출로 교체할 수 있도록,  
> 현재 상태 관리 구조·서비스 레이어·타입 정의를 총정리한 문서입니다.

---

## 목차

1. [프로젝트 구조 요약](#1-프로젝트-구조-요약)
2. [상태 관리 구조 (Zustand)](#2-상태-관리-구조-zustand)
3. [서비스 레이어 구조](#3-서비스-레이어-구조)
4. [기대 API 엔드포인트 & 타입 스펙](#4-기대-api-엔드포인트--타입-스펙)
5. [게임 흐름 (SubPhase) 상세](#5-게임-흐름-subphase-상세)
6. [인증 구조](#6-인증-구조)
7. [API 연동 작업 체크리스트](#7-api-연동-작업-체크리스트)
8. [환경 변수 설정](#8-환경-변수-설정)
9. [자주 묻는 것 / 주의 사항](#9-자주-묻는-것--주의-사항)

---

## 1. 프로젝트 구조 요약

```
src/
├── stores/
│   ├── useGameStore.ts      ← 게임 전체 상태 + 액션 (Zustand)
│   └── useAuthStore.ts      ← 로그인 상태 (Zustand + localStorage persist)
├── services/
│   ├── gameService.ts       ← API 인터페이스 정의 (실제 호출 함수 여기에 작성)
│   └── gameService.mock.ts  ← Mock 구현체 (API 연동 후에도 보존)
├── types/
│   ├── game.ts              ← 게임 관련 모든 타입
│   └── auth.ts              ← 인증 관련 타입
└── pages/game/
    ├── EpisodePage.tsx      ← 에피소드 대화 + 선택지
    ├── QuizPage.tsx         ← 월간 퀴즈
    ├── LearningPage.tsx     ← 4주차 학습
    └── WeekCompletePage.tsx ← 주차 완료 화면
```

### 핵심 원칙

- **`gameService.ts`만 수정하면 된다.**  
  함수 시그니처는 그대로 두고, 내부 구현을 `mockXxx()` → `axios / fetch` 호출로 교체한다.
- Store(`useGameStore`)와 Page 컴포넌트는 건드리지 않아도 된다.

---

## 2. 상태 관리 구조 (Zustand)

### 2-1. `useGameStore` 전체 상태

| 필드 | 타입 | 설명 |
|------|------|------|
| `phase` | `'idle' \| 'intro' \| 'playing' \| 'ended'` | 최상위 게임 단계 |
| `introStep` | `number` | 0=이름, 1=성별, 2~9=슬라이드 |
| `characterName` | `string` | 캐릭터 이름 |
| `gender` | `'male' \| 'female' \| null` | 캐릭터 성별 |
| `sessionId` | `string \| null` | 백엔드 세션 ID |
| `month` | `number` | 현재 월 (1~6) |
| `week` | `number` | 현재 주차 (0~4) |
| `episodeIndex` | `number` | 주차 내 에피소드 순서 (0~2) |
| `subPhase` | `GameSubPhase` | 현재 세부 단계 (아래 참고) |
| `totalSavings` | `number` | 누적 저축액 (원 단위) |
| `currentEpisode` | `EpisodeContent \| null` | 현재 에피소드 데이터 |
| `choiceResult` | `ChoiceResult \| null` | 선택 결과 대화 데이터 |
| `quizList` | `Quiz[]` | 이번 달 퀴즈 목록 |
| `currentQuizIndex` | `number` | 현재 퀴즈 인덱스 |
| `lastQuizResult` | `QuizAnswerResult \| null` | 마지막 퀴즈 정답 결과 |
| `learningContent` | `LearningContent \| null` | 4주차 학습 데이터 |
| `isLoading` | `boolean` | API 호출 중 여부 |
| `error` | `string \| null` | 에러 메시지 |

### 2-2. 주요 액션 흐름

```
[새 게임]
startNewGame()
  → POST /sessions { nickname, gender }
  → set { sessionId, month, week, episodeIndex, phase: 'playing' }
  → loadEpisode()

[이어서 하기]
resumeGame()
  → GET /sessions/current
  → subPhase를 서버 응답 기반으로 결정
  → 적절한 load 액션 호출

[에피소드 진행]
loadEpisode()  → GET /episodes/{month}/{week}/{episodeIndex}
submitChoice() → POST /choices { episodeId, choiceId }
advanceAfterChoiceResult() → subPhase를 'week-complete'로 전환

[퀴즈 진행]
loadQuiz()        → GET /quizzes/{month}
submitQuizAnswer()→ POST /quizzes/answer { quizId, selectedIndex }
nextQuiz()        → currentQuizIndex++ (또는 subPhase를 'episode'로)
clearQuizResult() → lastQuizResult = null

[4주차 학습]
loadLearning()         → GET /learning/{month}
completeWeekAndAdvance()→ POST /weeks/complete { month, week }
                         → month/week 갱신, 다음 subPhase로 전환
```

### 2-3. `useAuthStore` 상태

```ts
{
  isLoggedIn: boolean;
  user: { name: string; provider: 'kakao' | 'google' | 'naver' | 'apple' } | null;
  savedProgress: boolean;   // 이어서 하기 가능 여부
  month: number | null;     // 저장된 진행 월
  week: number | null;      // 저장된 진행 주차
}
```

> **persist**: `localStorage` `'seulgeum-auth-storage'` 키에 자동 저장됨.  
> 로그인 API 응답을 받으면 `login(user)` + `setSavedProgress(true/false)` 를 호출한다.

---

## 3. 서비스 레이어 구조

### 3-1. 현재 구조 (Mock)

```ts
// gameService.ts
export async function getEpisode(params) {
  return mockGetEpisode(params);  // ← 이 줄만 교체
}
```

### 3-2. API 연동 후 교체 방법

```ts
// gameService.ts — API 연동 후 예시
import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true, // JWT 쿠키 방식이라면
});

export async function getEpisode(params: {
  month: number;
  week: number;
  episodeIndex: number;
}): Promise<EpisodeContent> {
  const { data } = await api.get(
    `/episodes/${params.month}/${params.week}/${params.episodeIndex}`
  );
  return data;  // 응답 형태가 EpisodeContent와 일치해야 함
}
```

> **gameService.mock.ts는 삭제하지 않는다.**  
> 개발/테스트 환경에서 재활용 가능하고, E2E 테스트 시에도 유용하다.

---

## 4. 기대 API 엔드포인트 & 타입 스펙

> 아래는 프론트엔드가 기대하는 **최소 스펙**이다.  
> 백엔드에서 필드명이나 구조가 다르면, `gameService.ts`에서 **매핑 변환** 레이어를 추가한다.

---

### 4-1. 세션 API

#### `POST /sessions` — 새 게임 시작

**Request Body**
```json
{
  "nickname": "string",
  "gender": "male" | "female"
}
```

**Response** (`GameSession`)
```json
{
  "sessionId": "string (UUID)",
  "month": 1,
  "week": 0,
  "episodeIndex": 0,
  "isWeekCompleted": false,
  "totalSavings": 0
}
```

---

#### `GET /sessions/current` — 이어서 하기

**Headers**: Authorization (JWT) 또는 쿠키 세션  
**Response** (`GameSession`)
```json
{
  "sessionId": "string",
  "month": 2,
  "week": 1,
  "episodeIndex": 0,
  "isWeekCompleted": false,
  "totalSavings": 200000
}
```

> `isWeekCompleted: true` + `week: 3` → `subPhase = 'learning'`  
> `isWeekCompleted: true` + `week < 3` → `subPhase = 'week-complete'`  
> `isWeekCompleted: false` + `week === 0` + `month > 1` → `subPhase = 'quiz'`  
> 그 외 → `subPhase = 'episode'`

---

### 4-2. 에피소드 API

#### `GET /episodes/{month}/{week}/{episodeIndex}`

**Path Params**
- `month`: 1~6
- `week`: 0~3 (0=인트로, 1~3=에피소드)
- `episodeIndex`: 0~2

**Response** (`EpisodeContent`)
```json
{
  "episodeId": 110,
  "week": 1,
  "title": "이어폰 분실",
  "dialogues": [
    { "speaker": "내레이터", "text": "아침. 출근 준비를 하며 가방을 뒤진다." },
    { "speaker": "나", "text": "어… 버즈가 안 보이네." }
  ],
  "choices": [
    {
      "choiceId": 1101,
      "label": "20만원 소비",
      "description": "새로 나온 버즈 기능도 좋다는데 그냥 살까?",
      "cost": -200000
    },
    {
      "choiceId": 1102,
      "label": "0원 소비",
      "description": "줄 이어폰도 있으니까 당분간 이걸로 버텨 보자.",
      "cost": 0
    }
  ]
}
```

> `choices`가 없거나 빈 배열이면 인트로 에피소드 (선택지 없음, 바로 `week-complete`).  
> `week === 0`인 에피소드는 항상 선택지 없음.

---

### 4-3. 선택지 API

#### `POST /choices`

**Request Body**
```json
{
  "episodeId": 110,
  "choiceId": 1101
}
```

**Response** (`ChoiceResult`)
```json
{
  "choiceId": 1101,
  "dialogues": [
    { "speaker": "나", "text": "새 버즈를 샀다." }
  ],
  "cost": -200000
}
```

> `cost`는 음수 = 지출, 0 = 무지출.  
> Store에서 `totalSavings += cost` 처리는 Store 내부에서 하거나, 서버가 새 `totalSavings`를 응답에 포함할 수 있음.  
> 만약 서버가 `totalSavings`를 응답에 포함한다면 `gameService.ts`에서 Store를 직접 갱신하거나, Store의 `submitChoice` 액션에서 응답값을 `set()`에 반영한다.

---

### 4-4. 퀴즈 API

#### `GET /quizzes/{month}`

**Path Params**
- `month`: 2~6 (1월은 퀴즈 없음)

**Response** (`Quiz[]`)
```json
[
  {
    "quizId": 201,
    "question": "보이스피싱을 예방하는 올바른 방법은?",
    "options": [
      "모르는 번호는 무조건 받지 않는다",
      "발신번호가 공공기관이면 믿을 수 있다",
      "링크 클릭 전 URL을 꼼꼼히 확인한다",
      "개인정보를 묻는 전화는 바로 끊는다"
    ]
  }
]
```

> `options` 배열의 **인덱스**가 곧 정답 선택 인덱스이다.  
> 프론트는 `selectedIndex: 0~3`을 서버에 전송한다.

---

#### `POST /quizzes/answer`

**Request Body**
```json
{
  "quizId": 201,
  "selectedIndex": 2
}
```

**Response** (`QuizAnswerResult`)
```json
{
  "quizId": 201,
  "correct": true,
  "explanation": "URL을 확인하는 것은 피싱 사이트를 구별하는 핵심 방법입니다."
}
```

> `correct: false` 일 때만 `explanation`이 유의미하다.  
> `correct: true` 일 때도 `explanation`을 내려줘도 무방 (프론트는 항상 표시).

---

### 4-5. 4주차 학습 API

#### `GET /learning/{month}`

**Path Params**
- `month`: 1~6

**Response** (`LearningContent`)
```json
{
  "month": 1,
  "title": "보이스피싱이란 무엇인가",
  "sections": [
    {
      "heading": "정의",
      "body": "보이스피싱은 전화를 이용해 개인정보나 금전을 편취하는 사기 수법입니다."
    },
    {
      "heading": "예방법",
      "body": "모르는 번호는 받지 않고, 공공기관은 절대 개인정보를 전화로 요구하지 않습니다."
    }
  ]
}
```

---

### 4-6. 주차 완료 API

#### `POST /weeks/complete`

**Request Body**
```json
{
  "month": 1,
  "week": 1
}
```

**Response**
```json
{
  "nextMonth": 1,
  "nextWeek": 2,
  "totalSavings": 200000,
  "isMonthComplete": false
}
```

> `isMonthComplete: true`이면 `month++`, `week: 0` (퀴즈 단계).  
> 현재 Store 내부 로직과 맞추려면 아래 `gameService.ts` 구현 시 확인 필요:
>
> ```ts
> // completeWeekAndAdvance 액션 내 분기 (useGameStore.ts)
> if (nextWeek === 4 && nextMonth <= 6) {
>   set({ subPhase: 'learning', week: 4 });
> } else if (isMonthComplete) {
>   set({ month: nextMonth, week: 0, subPhase: 'quiz' });
> } else {
>   set({ week: nextWeek, subPhase: 'week-complete' });
> }
> ```

---

### 4-7. 인증 API

#### `POST /auth/{provider}` — 소셜 로그인

| Provider | 값 |
|----------|-----|
| 카카오 | `kakao` |
| 구글 | `google` |
| 네이버 | `naver` |

**Request Body** (OAuth 콜백 코드)
```json
{
  "code": "string (OAuth authorization code)"
}
```

**Response**
```json
{
  "accessToken": "string (JWT)",
  "user": {
    "name": "홍길동",
    "provider": "kakao"
  },
  "savedProgress": true,
  "month": 2,
  "week": 1
}
```

> 응답 수신 후 `useAuthStore`에서 아래 액션을 순서대로 호출한다:
>
> ```ts
> login({ name: res.user.name, provider: res.user.provider });
> setSavedProgress(res.savedProgress);
> if (res.savedProgress) {
>   setMonth(res.month);
>   setWeek(res.week);
> }
> ```

---

### 4-8. 리포트 API (ReportList 페이지 — 현재 Mock)

#### `GET /reports`

**Response** (`Report[]`)
```json
[
  {
    "id": 1,
    "title": "1개월 차: 금융의 기초",
    "date": "2024-03-01",
    "score": 85,
    "status": "완료"
  }
]
```

> `ReportList.tsx`의 하드코딩된 `reports` 배열을 이 API로 교체하면 된다.

---

## 5. 게임 흐름 (SubPhase) 상세

```
phase: 'idle'
  └─→ startIntro() → phase: 'intro'
        └─→ introStep 0: NameStep
        └─→ introStep 1: GenderStep
        └─→ introStep 2~9: IntroSlide (8장)
              └─→ startNewGame() → phase: 'playing'

phase: 'playing'
  subPhase: 'quiz'  (2~6월 0주차)
    └─→ loadQuiz()
    └─→ submitQuizAnswer() × N
    └─→ nextQuiz() → 마지막 퀴즈 후 subPhase: 'episode'

  subPhase: 'episode'  (1~3주차 또는 0주차)
    └─→ loadEpisode()
    └─→ 대화 완료 → choices 있음 → subPhase: 'choice'
                  → choices 없음 → subPhase: 'week-complete'

  subPhase: 'choice'
    └─→ submitChoice(choiceId)
        └─→ 응답 수신 → subPhase: 'choice-result'

  subPhase: 'choice-result'
    └─→ advanceAfterChoiceResult()
        └─→ subPhase: 'week-complete'

  subPhase: 'week-complete'
    └─→ completeWeekAndAdvance()
        └─→ week < 3:  week+1, subPhase: 'episode'  (다음 에피소드)
        └─→ week === 3: subPhase: 'learning'
        └─→ month 완료: month+1, week: 0, subPhase: 'quiz'

  subPhase: 'learning'  (4주차)
    └─→ loadLearning()
    └─→ completeWeekAndAdvance()
        └─→ month < 6: subPhase: 'quiz' (다음 달 0주차)
        └─→ month === 6: phase: 'ended'

phase: 'ended'
  └─→ 완주 화면 표시
  └─→ resetGame() → phase: 'idle'
```

### week 값 정의

| week | 의미 |
|------|------|
| 0 | 인트로 에피소드 (선택지 없음) |
| 1~3 | 일반 에피소드 (선택지 있음) |
| 4 | 4주차 학습 (LearningPage) |

---

## 6. 인증 구조

### 현재 (Mock)
- `LoginModal.tsx`에서 provider 선택 → `login({ name: '테스트', provider })` 직접 호출
- 실제 OAuth redirect 없음

### API 연동 후

1. `LoginModal`에서 소셜 버튼 클릭
2. `window.location.href = '/auth/{provider}'` (백엔드 OAuth 시작)  
   또는 팝업 방식으로 OAuth flow 처리
3. 콜백 URL에서 `code` 파라미터 수신
4. `POST /auth/{provider} { code }` 호출
5. 응답으로 `accessToken` + 유저 정보 수신
6. `useAuthStore.login()` 호출

### JWT 토큰 관리 (예시)

```ts
// services/authService.ts
import axios from 'axios';

let accessToken: string | null = null;

export function setAccessToken(token: string) {
  accessToken = token;
}

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
});

apiClient.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});
```

---

## 7. API 연동 작업 체크리스트

연동 시 아래 순서로 진행하면 안전하다.

### Phase 1 — 환경 설정

- [ ] `.env.local` 파일 생성 (`VITE_API_BASE_URL=https://...`)
- [ ] axios 설치: `npm install axios`
- [ ] `apiClient` (인터셉터 포함) 공통 모듈 작성

### Phase 2 — 인증 연동

- [ ] `POST /auth/{provider}` 연동
- [ ] `useAuthStore.login()` 호출 확인
- [ ] localStorage persist 정상 동작 확인
- [ ] 로그아웃 시 토큰 삭제 확인

### Phase 3 — 게임 세션 연동

- [ ] `POST /sessions` 연동 (`startNewGame`)
- [ ] `GET /sessions/current` 연동 (`resumeGame`)
- [ ] `subPhase` 결정 로직 서버 응답과 일치 여부 확인

### Phase 4 — 에피소드 연동

- [ ] `GET /episodes/{month}/{week}/{episodeIndex}` 연동
- [ ] `POST /choices` 연동
- [ ] `totalSavings` 갱신 방식 확인 (프론트 계산 vs 서버 응답)
- [ ] `POST /weeks/complete` 연동

### Phase 5 — 퀴즈 연동

- [ ] `GET /quizzes/{month}` 연동
- [ ] `POST /quizzes/answer` 연동
- [ ] 퀴즈 완료 후 `subPhase` 전환 로직 확인

### Phase 6 — 학습 & 리포트 연동

- [ ] `GET /learning/{month}` 연동
- [ ] `GET /reports` 연동 → `ReportList.tsx` 하드코딩 제거

### Phase 7 — 검증

- [ ] 새 게임 full flow 테스트 (인트로 → 6개월 완주)
- [ ] 이어서 하기 동작 확인 (새로고침 후 재진입)
- [ ] 네트워크 오류 시 에러 화면 표시 확인
- [ ] `isLoading` 상태로 버튼 중복 클릭 방지 확인

---

## 8. 환경 변수 설정

```bash
# .env.local (git에 커밋하지 않음)
VITE_API_BASE_URL=https://api.seulgeum.example.com

# .env.development (개발 서버용)
VITE_API_BASE_URL=http://localhost:8080
```

```ts
// vite에서 환경 변수 사용법
const BASE_URL = import.meta.env.VITE_API_BASE_URL;
```

---

## 9. 자주 묻는 것 / 주의 사항

### Q. 서버 응답 필드명이 camelCase가 아닌 snake_case이면?

`gameService.ts`에서 매핑 레이어를 추가한다:

```ts
// 예: 서버가 { session_id, total_savings } 로 응답할 때
export async function createSession(params): Promise<GameSession> {
  const { data } = await api.post('/sessions', params);
  return {
    sessionId: data.session_id,
    month: data.month,
    week: data.week,
    episodeIndex: data.episode_index,
    isWeekCompleted: data.is_week_completed,
    totalSavings: data.total_savings,
  };
}
```

---

### Q. `totalSavings`를 서버에서 계산해서 내려주면?

`useGameStore.ts`의 `submitChoice` 액션을 수정한다:

```ts
// 현재: 프론트에서 cost를 직접 더함
// 변경 후:
submitChoice: async (choiceId) => {
  // ...
  const result = await gameService.postChoice({ episodeId, choiceId });
  set({
    choiceResult: result,
    totalSavings: result.totalSavings, // ← 서버 응답값 사용
    subPhase: 'choice-result',
  });
},
```

---

### Q. 퀴즈 전체 완료 시 어떤 처리가 필요한가?

`useGameStore.ts`의 `nextQuiz` 액션에서 마지막 퀴즈 완료 후 `subPhase: 'episode'`로 전환.  
이 시점에 서버에 "퀴즈 완료" 이벤트를 전송해야 한다면 `loadEpisode()` 전에 API 호출을 추가한다.

```ts
nextQuiz: () => {
  const { currentQuizIndex, quizList } = get();
  if (currentQuizIndex + 1 >= quizList.length) {
    // 퀴즈 전체 완료
    set({ subPhase: 'episode', currentQuizIndex: 0, quizList: [] });
    get().loadEpisode();
  } else {
    set({ currentQuizIndex: currentQuizIndex + 1, lastQuizResult: null });
  }
},
```

---

### Q. `WeekCompletePage`에서 월 숫자가 버튼 클릭 즉시 바뀌는 이유는?

`completeWeekAndAdvance()`가 Store의 `month`를 갱신하고, 이 컴포넌트가 `month`를 직접 구독하기 때문.  
이미 `useState(month)`로 **마운트 시점 스냅샷**을 저장하도록 구현되어 있으며, JSX에서는 반드시 `displayMonth`를 사용해야 한다. (`month` store 값을 직접 참조하면 안 됨)

---

### Q. 상담 모달의 자동 응답을 실제 AI API로 교체하려면?

`CounselingModal.tsx`의 `ChatScreen` 컴포넌트 내 `sendMessage` 함수에서  
`counselor.autoReplies[...]` 대신 AI API 호출로 교체한다:

```ts
const sendMessage = async () => {
  // ...
  const reply = await aiService.chat({ message: trimmed, counselorId: counselor.id });
  setMessages(prev => [...prev, { id: Date.now(), from: 'counselor', text: reply.text }]);
};
```

---

*작성일: 2026-03-16*  
*기준 커밋: 현재 구현 상태 (Mock 기반 full game flow 동작 완료)*
