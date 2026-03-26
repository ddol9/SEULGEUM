# 세이브포인트 API 구현 프롬프트

## 배경

세이브포인트 API (`POST /api/sessions/{sessionId}/save-point`)의 기본 구현은 완료되어 있다.
퀴즈(week=0) / 세미나(week=4) 주차 추가에 따른 수정 및 퀴즈 flush 연동이 필요하다.

---

## 현재 구현 상태

아래는 이미 구현 완료된 항목이다. 수정이 필요한 부분만 손댄다.

| 파일 | 상태 |
|------|------|
| `SavePointController` | ✓ 완료 |
| `SavePointControllerDocs` | ✓ 완료 |
| `SavePointResponse` | ✓ 완료 |
| `GameSessionServiceImpl` 스토리 flush / 고정 이벤트 / Redis balance / Redis 삭제 | ✓ 완료 |

---

## week별 책임 분리

| week | flush 대상 | 잔액 계산 | Redis 삭제 |
|------|-----------|----------|-----------|
| 0 (퀴즈) | session_quiz_answers | `DB 잔액 + 퀴즈 보너스` | 퀴즈 캐시 |
| 1~3 (스토리) | session_story_answers + account_book_entries(month/week 포함) | `Redis 잔액 + 고정 이벤트` | 스토리 캐시 + balance |
| 4 (세미나) | 없음 | 변동 없음 | 없음 |

---

## 수정 파일 (4개)

### 1. `SavePointRequest.java`

```java
// 변경 전
@NotNull @Min(1) @Max(3)
Integer week

// 변경 후
@NotNull @Min(0) @Max(4)
Integer week
```

### 2. `GameSession.java`

세 곳 수정:

```java
// 변경 전
private static final int INITIAL_WEEK = 1;

// 변경 후
private static final int INITIAL_WEEK = 0;
```

```java
// 변경 전 (validateWeek)
if (week < 1 || week > 3)

// 변경 후
if (week < 0 || week > 4)
```

```java
// 변경 전 (상수)
private static final int INITIAL_MONTH = 1;

// 유지 (month는 변경 없음)
```

### 3. `GameSessionServiceImpl.java`

**(A) week 분기 추가**

기존 flush 로직을 week 값으로 분기한다.

```
[week == 0]
  ① episodeCacheService.getQuizAnswers(sessionId) 로 퀴즈 답안 조회
  ② session_quiz_answers batch INSERT
  ③ 퀴즈 보너스 계산: (isCorrect == true 개수) × 50_000
  ④ 고정 이벤트 조회 (퀴즈 에피소드 fixed event 있으면 포함)
  ⑤ finalBalance = session.getBalance() + quizBonus + fixedBalanceDelta
     (Redis balance 사용 안 함 — quiz 제출 시 Redis 잔액 건드리지 않으므로)
  ⑥ 퀴즈 Redis 캐시 삭제 (clearSession이 커버)

[week 1~3]
  기존 로직 그대로 유지 (스토리 flush + Redis balance + 고정 이벤트)

[week == 4]
  flush 없음, 잔액 변동 없음
  finalBalance = session.getBalance() (변경 없음)
```

**(B) calculateNext 수정**

```java
// 변경 전
private int[] calculateNext(int month, int week) {
    if (week < 3) {
        return new int[] {month, week + 1};
    }
    if (month < 6) {
        return new int[] {month + 1, 1};
    }
    return new int[] {0, 0}; // 게임 종료
}

// 변경 후
private int[] calculateNext(int month, int week) {
    if (week < 4) {
        return new int[] {month, week + 1};  // 0→1→2→3→4
    }
    // week == 4 (세미나 완료)
    if (month < 6) {
        return new int[] {month + 1, 0};     // 다음 달 퀴즈로
    }
    return new int[] {0, 0};                 // 게임 종료
}
```

**(C) 의존성 추가**

```java
// 기존에 없는 주입 추가
private final SessionQuizAnswerRepository sessionQuizAnswerRepository;
```

> `SessionQuizAnswerRepository` 3파일은 퀴즈 정답 API 프롬프트(PROMPT_quiz_answer_api.md)에서 생성 예정

### 4. `EpisodeCacheService.java` / `EpisodeCacheServiceImpl.java`

퀴즈 Redis 캐시 관련 메서드는 퀴즈 정답 API 프롬프트에서 구현 예정.
`clearSession`이 퀴즈 캐시 키(`wb:session:{id}:quiz:*`)도 함께 삭제하도록 수정하는 것도 해당 프롬프트에 포함됨.

---

## 구현 순서 의존성

세이브포인트 week=0 flush는 아래가 먼저 구현되어 있어야 한다.

```
PROMPT_quiz_answer_api.md 먼저 구현
  → QuizAnswerRedisRepository
  → SessionQuizAnswerRepository (3파일)
  → EpisodeCacheService.getQuizAnswers()
  → EpisodeCacheServiceImpl.clearSession() 퀴즈 키 삭제

이후 이 프롬프트 구현
  → SavePointRequest.week 유효성 변경
  → GameSession 초기값 / validateWeek 변경
  → GameSessionServiceImpl week 분기 + calculateNext 수정
```

---

## 코딩 표준 체크리스트

- [ ] `GameSession.validateWeek`를 `0 ≤ week ≤ 4`로 변경했는지 확인
- [ ] `INITIAL_WEEK = 0`으로 변경했는지 확인
- [ ] week=0 분기에서 `getOrInitBalance` / `applyBalanceDelta` 호출하지 않음 (Redis balance 미사용)
- [ ] week=4 분기에서 DB write 없음, balance 변경 없음
- [ ] `calculateNext`에서 month=6, week=4 → game over 처리 확인
- [ ] week=0 save-point의 `balanceDelta` 응답값: `quizBonus + fixedBalanceDelta`
- [ ] week=4 save-point의 `balanceDelta` 응답값: `0`
