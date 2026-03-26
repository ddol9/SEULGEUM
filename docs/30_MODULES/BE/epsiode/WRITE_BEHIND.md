# IMPLEMENTATION: Redis Write-Behind 패턴 (에피소드 선택 → 세이브 포인트)

---

### Background / Context

**한 달 에피소드 구성:**

```
0주차: QUIZ    → 정답/오답만 기록, 잔액 변동 없음
1주차: STORY   → 선택지 있음, 잔액 변동 있음  ← Write-Behind 대상
2주차: STORY   → 선택지 있음, 잔액 변동 있음  ← Write-Behind 대상
3주차: STORY   → 선택지 있음, 잔액 변동 있음  ← Write-Behind 대상
4주차: SEMINAR → 읽기만, 쓰기 없음
```

**설계 단계에서 인지한 구조적 문제:**

선택지 선택 API(`POST /sessions/{id}/episodes/{id}/choices`)를 구현할 때, 매 호출마다 DB 쓰기를 즉시 발생시키는 구조를 검토했다.

```
// 기존 구조: 선택 API 1회 호출 시 동기 DB 쓰기 2회
INSERT INTO session_story_answers   ← 선택 기록
UPDATE game_sessions SET balance    ← 잔액 반영
```

문제는 쓰기 횟수 자체가 아니라 **이 쓰기가 API 응답 경로에 묶여 있다**는 점이다.

```
사용자 → 선택 API → DB 쓰기 2회 → 응답
                    ↑
          동기 블로킹: DB 응답 대기 시간이 API 레이턴시에 직접 합산
```

동시 사용자가 늘수록 이 구조는 선형으로 나빠진다. 서비스 초기에는 문제가 안 보이지만, 운영 중에 터지면 뒤늦은 대응이 된다. 또한 주차 내 선택 데이터는 세이브 포인트 이전까지 "진행 중인 상태"이므로 매 선택마다 즉시 영구 저장할 이유가 없다.

---

### Decision

**Redis Write-Behind 패턴을 적용해 선택 API 응답 경로에서 DB 쓰기를 완전히 제거했다.**

선택지 선택 시점에는 Redis에만 저장하고, 주차 완료 시 호출하는 세이브 포인트(`POST /sessions/{id}/save-point`)에서 한 번의 트랜잭션으로 DB에 일괄 반영한다.

```
// 변경 후: 선택 API 1회 호출 시 DB 쓰기 0회
HSET wb:session:{sid}:answer:{eid} choiceId ... balanceDelta ...  ← Redis
INCRBY wb:session:{sid}:balance {delta}                           ← Redis

// 세이브 포인트에서 일괄 반영 (주차당 1 트랜잭션)
batch INSERT session_story_answers   (n개 → 1 쿼리)
batch INSERT account_book_entries    (n개 → 1 쿼리)
UPDATE game_sessions                 (1 쿼리)
```

**배제한 대안:**
- **동기 DB 쓰기 유지**: 응답 경로에 DB 쓰기 블로킹 구조 유지 → 배제
- **Write-Through (선택 즉시 DB + Redis 동시 저장)**: 응답 경로의 DB 쓰기는 그대로 → 배제
- **이벤트 큐(Kafka)**: 현재 규모에서 오버엔지니어링, 인프라 복잡도 증가 → 배제

---

### Why

**설계 단계에서 차단한 이유:**

선택 API는 게임 플레이 중 가장 빈번하게 호출되는 API다. 여기에 동기 DB 쓰기가 묶여 있으면, 사용자가 많아질수록 DB 쓰기 경쟁이 발생한다. 지금 당장은 트래픽이 낮아서 문제가 안 보이지만, 이런 구조적 문제는 운영 중에 드러났을 때 수정 비용이 크다.

주차 단위 세이브 포인트라는 명확한 플러시 시점이 게임 구조 안에 이미 존재하기 때문에, Write-Behind를 적용하더라도 데이터 일관성을 보장하는 설계가 자연스럽게 가능했다.

---

### 실제 DB 쓰기 횟수 비교 (1개월 기준)

> **수치 근거**: 코드 구조 분석 기반. `chooseStory()`는 JPA 호출 없이 Redis 연산만 수행하며, `savePoint()`에서 `saveAll()` 1회 + `save()` 1회로 flush.

**Redis 미사용 (동기 쓰기):**

| 주차 | 동작 | DB 쓰기 |
|------|------|---------|
| 0주차 (QUIZ) | quiz_answer × 4 + save-point(session) | 5회 |
| 1주차 (STORY) | story_answer + account_book + save-point(session) | 3회 |
| 2주차 (STORY) | story_answer + account_book + save-point(session) | 3회 |
| 3주차 (STORY) | story_answer + account_book + save-point(session) | 3회 |
| 4주차 (SEMINAR) | save-point(session) | 1회 |
| **합계** | | **15회** |

**Redis 사용 (Write-Behind):**

| 주차 | 동작 | DB 쓰기 |
|------|------|---------|
| 0주차 (QUIZ) | 선택 API 0회 + save-point(session + quiz_answers batch) | 2회 |
| 1주차 (STORY) | 선택 API 0회 + save-point(session + story_answers batch + account_book batch) | 3회 |
| 2주차 (STORY) | 선택 API 0회 + save-point(session + story_answers batch + account_book batch) | 3회 |
| 3주차 (STORY) | 선택 API 0회 + save-point(session + story_answers batch + account_book batch) | 3회 |
| 4주차 (SEMINAR) | save-point(session) | 1회 |
| **합계** | | **12회** |

월 15회 → 12회. **총량 차이는 작다.**

**이 구현의 실제 가치는 총 쓰기 횟수 감소가 아니라, 선택 API 응답 경로에서 동기 DB 쓰기를 완전히 제거한 것이다.**

```
Before: 사용자 선택 → [DB 쓰기 대기] → 응답
After:  사용자 선택 → [Redis 연산] → 응답  (DB 쓰기는 세이브 포인트로 분리)
```

동시 사용자 N명이 선택해도 선택 API에서 DB 쓰기 경쟁이 발생하지 않는다. 이 구조가 없었다면 운영 중 트래픽 증가 시 선택 API의 레이턴시가 DB 쓰기 부하에 직접 노출됐을 것이다.

---

### Redis Key 설계

```
wb:session:{sessionId}:balance              → String  (선택 delta 누적 잔액)
wb:session:{sessionId}:answer:{episodeId}   → Hash    (choiceId, balanceDelta, reportCategory, episodeKey, description)
wb:session:{sessionId}:pending              → List    (선택 완료 에피소드 ID, 순서 보장)

TTL: 7일 (안전망 — 세이브 포인트 미호출 시 자동 만료)
```

**잔액 관리 흐름:**
```
세션 시작 시 DB balance = 500,000원
1주차 에피소드 선택 → Redis balance 변경  [DB 쓰기 없음]
2주차 에피소드 선택 → Redis balance 변경  [DB 쓰기 없음]
3주차 에피소드 선택 → Redis balance 변경  [DB 쓰기 없음]
세이브 포인트(3주차 완료)
  → 고정 이벤트(월급, 월세 등) 적용
  → UPDATE game_sessions SET balance = {finalBalance}    [1 DB 쓰기]
  → Redis 전체 삭제
```

※ 잔액 예시 수치는 실제 콘텐츠 데이터 확정 후 기재 예정.

---

### Write-Behind Flush 순서 (세이브 포인트)

```
POST /api/sessions/{sessionId}/save-point
  ↓
1. 세션 유효성 검증 (소유자, IN_PROGRESS, month/week 일치)
  ↓
2. Redis에서 이번 주차 선택 데이터 수집 (getAnswers)
  ↓
3. [DB Write] batch INSERT session_story_answers
  ↓
4. 고정 이벤트 조회 (이번 주차 에피소드의 episode_fixed_events)
  ↓
5. [DB Write] batch INSERT account_book_entries (선택 + 고정 이벤트 합산, month/week 포함)
  ↓
6. [DB Write] UPDATE game_sessions (finalBalance, nextMonth, nextWeek)
  ↓
7. Redis 세션 캐시 전체 삭제 (clearSession)
  ↓
8. 응답 반환 (savedMonth, savedWeek, nextMonth, nextWeek, balanceDelta, balance)
```

---

### Caution

**데이터 유실 위험:**
- Redis 장애 시 주차 내 선택 데이터 유실 가능
- 완화책: `docker-compose.yml`에 AOF 활성화(`--appendonly yes`) + volume 마운트 적용 예정
- eviction은 `maxmemory` 미설정으로 발생하지 않음
- healthcheck 추가로 Redis 준비 완료 전 backend 연결 시도 방지 예정

```yaml
# docker-compose.yml 적용 예정 내용
redis:
  command: redis-server --appendonly yes
  volumes:
    - redis_data:/data
  healthcheck:
    test: ["CMD", "redis-cli", "ping"]
    interval: 5s
    timeout: 3s
    retries: 5

backend:
  depends_on:
    redis:
      condition: service_healthy
    db:
      condition: service_healthy
```

**잔액 불일치 가능성:**
- 세이브 포인트 호출 전까지 `game_sessions.balance`(DB)와 Redis 잔액이 다름
- 가계부 엔트리는 세이브 포인트 시 `month/week`와 함께 기록되므로 월별 조회는 저장된 엔트리 기준으로 동작

**중복 플러시 방지:**
- 세이브 포인트는 `session.currentMonth/Week`와 요청 month/week가 일치해야만 실행
- 플러시 후 즉시 `session.advanceTo(next)`하므로 동일 세이브 포인트 재호출 시 `INVALID_SAVE_POINT` 반환

---

### Test Plan

```java
// 1. 선택 API 응답 경로에서 DB 쓰기 없음을 검증
void 에피소드_선택_시_DB에_쓰기가_발생하지_않는다() {
    // given: Mock 세션, 에피소드, 선택지
    // when: chooseStory() 호출
    // then:
    verify(sessionStoryAnswerJpaRepository, never()).save(any());
    verify(gameSessionJpaRepository, never()).save(any());
    verify(accountBookEntryJpaRepository, never()).save(any());
}

// 2. 세이브 포인트에서 일괄 반영 검증
void 세이브_포인트_시_Redis_선택_데이터가_DB에_일괄_반영된다() {
    // given: Redis에 3개 선택 캐시됨
    // when: savePoint() 호출
    // then:
    verify(sessionStoryAnswerJpaRepository, times(1)).saveAll(argThat(list -> list.size() == 3));
    verify(accountBookEntryJpaRepository, times(1)).saveAll(any());
    verify(gameSessionJpaRepository, times(1)).save(any());
}

// 3. 잔액 정합성 검증
void 세이브_포인트_후_잔액이_선택_delta와_고정이벤트_합산과_일치한다() {
    // given: 실제 콘텐츠 데이터 기준으로 구성 예정
    // when: savePoint() 호출
    // then: game_sessions.balance = Redis 누적 잔액 + 고정 이벤트 합계
}

// 4. 중복 선택 방지
void 이미_선택한_에피소드_재선택_시_예외가_발생한다() {
    // given: 에피소드 선택 완료 (Redis 캐시됨)
    // when: 동일 episodeId로 chooseStory() 재호출
    // then: BusinessException(ALREADY_ANSWERED)
}
```

**배포 후 확인 포인트:**
- Redis `wb:session:*` 키 TTL 정상 설정 여부
- 세이브 포인트 후 Redis 키 전체 삭제 여부
- `game_sessions.balance` = Redis 최종 잔액 + 고정 이벤트 합계 일치 여부
