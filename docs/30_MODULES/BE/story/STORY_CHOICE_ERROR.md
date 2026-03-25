# 스토리 선택지 선택 API 버그 수정 기록

---

## 이슈 1. 스토리 선택 중복 방지 레이스 컨디션

### 문제 상황

동시에 두 개의 요청이 같은 에피소드에 대해 선택 API를 호출할 경우, 두 요청이 모두 정상 처리되어 중복 선택이 저장되는 문제가 발생할 수 있었다.

### 문제 원인

`EpisodeServiceImpl`에서 중복 방지를 위해 Redis 조회(`hasAnswer`)와 Redis 저장(`cacheStoryAnswer`)을 별도 연산으로 수행했다.

```java
// 체크
if (episodeCacheService.hasAnswer(sessionId, episodeId)) {
    throw new BusinessException(ALREADY_ANSWERED);
}

// ... (선택지 검증 로직) ...

// 저장 (체크와 저장 사이 갭 존재)
episodeCacheService.cacheStoryAnswer(...);
```

두 요청이 동시에 `hasAnswer`에서 `false`를 받으면 둘 다 통과하여 `cacheStoryAnswer`를 모두 실행할 수 있었다.

### 해결 방안

`StoryAnswerRedisRepository.saveStoryAnswer`에서 `putAll` 대신 `putIfAbsent` (Redis HSETNX)로 `choiceId` 필드를 원자적으로 설정하도록 변경했다. HSETNX는 해당 필드가 존재하지 않을 때만 설정하며, 반환값(`true`/`false`)으로 최초 저장 여부를 판단할 수 있다.

```java
// StoryAnswerRedisRepository
boolean saved = Boolean.TRUE.equals(
    redisTemplate.<String, String>opsForHash().putIfAbsent(answerKey, FIELD_CHOICE_ID, choiceId.toString()));

if (!saved) {
    return false; // 이미 존재 → 중복 제출
}
// 나머지 필드 저장 ...
return true;
```

`EpisodeServiceImpl`에서는 별도의 `hasAnswer` 사전 체크를 제거하고, `cacheStoryAnswer`의 반환값으로 중복 여부를 판단한다.

```java
boolean saved = episodeCacheService.cacheStoryAnswer(...);
if (!saved) {
    throw new BusinessException(ALREADY_ANSWERED);
}
```

### 결과

- 체크와 저장이 단일 Redis 명령(HSETNX)으로 원자적으로 처리되어, 동시 요청이 들어와도 오직 하나의 요청만 저장에 성공한다.
- 불필요한 `hasAnswer` 사전 조회가 제거되어 Redis 왕복 횟수가 1회 감소했다.

---

## 이슈 2. 잔액 초기화 레이스 컨디션

### 문제 상황

동시에 두 개의 요청이 같은 세션의 첫 번째 에피소드를 선택할 경우, 두 요청이 모두 잔액 초기화를 실행하여 초기 잔액이 의도치 않게 덮어써질 수 있었다.

### 문제 원인

`EpisodeCacheServiceImpl.getOrInitBalance`에서 잔액 존재 여부 확인(`getBalance`)과 초기화(`initBalance`)를 별도 연산으로 수행했다.

```java
String cached = gameSessionRedisRepository.getBalance(balanceKey);
if (cached != null) {
    return Integer.parseInt(cached);
}
// 두 요청이 동시에 여기까지 도달하면 둘 다 initBalance 실행
gameSessionRedisRepository.initBalance(balanceKey, fallbackBalance);
```

두 요청이 동시에 `cached == null`을 통과하면 둘 다 `initBalance`를 호출하여 초기 잔액을 덮어쓸 수 있었다.

### 해결 방안

`SessionBalanceRedisRepository`에서 `initBalance` 대신 `setIfAbsent` (Redis SETNX with TTL)를 사용하는 `initBalanceIfAbsent`로 교체했다. SETNX는 키가 존재하지 않을 때만 설정하는 원자적 명령이다.

```java
// SessionBalanceRedisRepository
public boolean initBalanceIfAbsent(String balanceKey, int balance) {
    return Boolean.TRUE.equals(
        redisTemplate.opsForValue().setIfAbsent(balanceKey, String.valueOf(balance), TTL_SECONDS, TimeUnit.SECONDS));
}
```

`EpisodeCacheServiceImpl.getOrInitBalance`는 먼저 `initBalanceIfAbsent`를 시도하고, 성공하면 fallback 값을 반환하며 실패하면 기존 값을 조회한다.

```java
boolean initialized = gameSessionRedisRepository.initBalanceIfAbsent(balanceKey, fallbackBalance);
if (initialized) {
    return fallbackBalance;
}
String cached = gameSessionRedisRepository.getBalance(balanceKey);
return cached != null ? Integer.parseInt(cached) : fallbackBalance;
```

### 결과

- 존재 여부 확인과 초기화가 단일 Redis 명령(SETNX)으로 원자적으로 처리되어, 동시 요청이 들어와도 초기 잔액이 중복 설정되지 않는다.

---

## 이슈 3. 스토리 선택지(StoryChoiceOption) 정렬 누락

### 문제 상황

에피소드의 선택지 목록을 조회할 때 A, B 순서가 보장되지 않아, UI에서 선택지가 랜덤한 순서로 표시될 수 있었다.

### 문제 원인

`StoryChoiceOptionJpaRepository.findByEpisodeId`에 `ORDER BY` 절이 없었다.

```java
// 정렬 없음
List<StoryChoiceOption> findByEpisodeId(UUID episodeId);
```

RDB는 명시적인 `ORDER BY` 없이는 조회 순서를 보장하지 않는다. `StoryChoiceOption`은 `optionLabel` 컬럼(A, B enum)으로 순서를 구분하므로 정렬이 필요하다.

### 해결 방안

Spring Data JPA의 메서드 이름 규칙을 활용하여 `OrderByOptionLabel`을 추가했다.

```java
// StoryChoiceOptionJpaRepository
List<StoryChoiceOption> findByEpisodeIdOrderByOptionLabel(UUID episodeId);
```

### 결과

- 에피소드 선택지 조회 시 항상 A → B 순서로 반환됨이 보장된다.
- 별도 `@Query` 없이 메서드 이름만으로 처리하여 코드가 간결하다.

---

## 이슈 4. findAnswer() 불완전 Hash 방어 로직 부재

### 문제 상황

`StoryAnswerRedisRepository.findAnswer()`에서 `fields.isEmpty()` 체크만 수행하고 있어, Hash 키가 존재하더라도 필수 필드가 없는 불완전한 Hash가 있을 경우 NPE가 발생할 수 있었다.

```java
// 수정 전: isEmpty() 통과 후 null 필드 접근 가능
if (fields.isEmpty()) {
    return Optional.empty();
}
Integer.parseInt(fields.get(FIELD_BALANCE_DELTA));  // null이면 NPE
```

### 문제 원인

`saveStoryAnswer()`는 HSETNX → putAll → expire → RPUSH → expire 순서로 다중 Redis 명령을 실행한다. HSETNX 성공 후 putAll 실패 시 `choiceId` 필드만 존재하는 불완전한 Hash가 Redis에 남을 수 있다. 이 상태에서 `findAnswer()`를 호출하면 `fields.get(FIELD_BALANCE_DELTA)`가 null을 반환하고 `Integer.parseInt(null)`에서 NPE가 발생한다.

발생 가능성은 낮지만, 불완전 Hash가 한 번 생성되면 TTL(7일) 만료 전까지 잔류하므로 방어 로직이 필요하다.

### 해결 방안

`findAnswer()` 내부에 필수 필드(`choiceId`, `balanceDelta`, `reportCategory`) null 체크를 추가했다. 불완전 Hash 감지 시 해당 키를 삭제하고 `Optional.empty()`를 반환한다.

```java
if (fields.get(FIELD_CHOICE_ID) == null || fields.get(FIELD_BALANCE_DELTA) == null
    || fields.get(FIELD_REPORT_CATEGORY) == null) {
    log.warn("불완전한 Hash 감지, 키 삭제: {}", answerKey);
    redisTemplate.delete(answerKey);
    return Optional.empty();
}
```

### 결과

- NPE 발생 가능성을 제거했다.
- 불완전 Hash를 감지 즉시 삭제하여 TTL 만료 전 잔류 상태를 정리한다.
- 호출부에서는 "답변 없음"으로 처리되어 유저가 재선택할 수 있다.
