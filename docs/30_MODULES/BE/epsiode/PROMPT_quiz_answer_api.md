# 퀴즈 정답 API 구현 프롬프트

## 배경

퀴즈 정답 여부 판단 API (`POST /api/sessions/{sessionId}/episodes/{episodeId}/quiz-answers`)를 구현한다.
스토리 선택지와 동일하게 Write-Behind 패턴을 사용하며, 세이브포인트에서 잔액 반영 및 DB flush가 이루어진다.

---

## 설계 결정 사항

### 스토리 선택지와의 차이

- 퀴즈는 같은 문항을 **여러 번 제출 가능**하다. ALREADY_ANSWERED 에러 없음.
- Redis에는 **첫 번째 제출만** 기록된다. 재시도 시에는 정답 여부만 반환하고 Redis는 변경하지 않는다.
- 퀴즈 제출 시점에 **잔액을 Redis에 반영하지 않는다.**
- 세이브포인트에서 `isCorrect == true`인 문항 수 × 50,000원을 계산해 잔액에 일괄 반영한다.

### Redis 키 설계 (신규)

```
wb:session:{sessionId}:quiz:answer:{questionId}   → Hash: { choiceId, isCorrect }
wb:session:{sessionId}:quiz:pending               → List: questionId 목록
```

---

## 처리 흐름

### 퀴즈 정답 API

```
1. 세션 존재 확인                        → SESSION_NOT_FOUND
2. 세션 소유자 확인                      → SESSION_ACCESS_DENIED (403)
3. 세션 IN_PROGRESS 확인                → SESSION_NOT_ACTIVE (409)
4. 에피소드 존재 + EpisodeType.QUIZ 확인 → EPISODE_NOT_FOUND / INVALID_CHOICE_FOR_QUESTION
5. 문항(QuizQuestion) 존재 확인          → QUESTION_NOT_FOUND (404)
6. 문항이 해당 에피소드 소속인지          → INVALID_CHOICE_FOR_QUESTION (400)
7. 보기(QuizChoice) 존재 확인            → CHOICE_NOT_FOUND (404)
8. 보기가 해당 문항 소속인지             → INVALID_CHOICE_FOR_QUESTION (400)
9. hasQuizAnswer(sessionId, questionId) 로 첫 제출 여부 판별

   [첫 제출]
     cacheQuizAnswer(sessionId, questionId, choiceId, isCorrect) → Redis 저장

   [재시도]
     Redis 기록 없음, 잔액 변경 없음, 그냥 통과

10. choice.isCorrect() 반환
```

### 세이브포인트 flush 수정 (GameSessionServiceImpl)

기존 Step 3(session_story_answers INSERT) 이후에 아래 추가:

```
[추가] Redis 퀴즈 답안 읽기 → session_quiz_answers batch INSERT
```

기존 Step 6(balance 계산) 수정:

```
기존: finalBalance = currentRedisBalance + fixedBalanceDelta
수정: finalBalance = currentRedisBalance + fixedBalanceDelta + (퀴즈 정답 수 × 50_000)
```

기존 Step 8(Redis 캐시 삭제) 수정:

```
clearSession()이 퀴즈 키(quiz:answer:*, quiz:pending)도 함께 삭제하도록 수정
```

---

## 신규 생성 파일 (9개)

```
domain/quiz/repository/
  QuizQuestionRepository.java          ← 인터페이스: findById, findByIdAndEpisodeId
  QuizQuestionJpaRepository.java       ← package-private JpaRepository
  QuizQuestionRepositoryImpl.java

  QuizChoiceRepository.java            ← 인터페이스: findById, findByIdAndQuestionId
  QuizChoiceJpaRepository.java
  QuizChoiceRepositoryImpl.java

domain/game/repository/
  SessionQuizAnswerRepository.java     ← 인터페이스: saveAll
  SessionQuizAnswerJpaRepository.java
  SessionQuizAnswerRepositoryImpl.java

domain/episode/repository/
  QuizAnswerRedisRepository.java       ← StoryAnswerRedisRepository 패턴과 동일하게 작성
                                          saveQuizAnswer / hasAnswer / getPendingQuestionIds
                                          / findAnswer / deleteAnswers

domain/episode/dto/
  request/QuizAnswerRequest.java       ← record: questionId(UUID), choiceId(UUID)
  response/QuizAnswerResponse.java     ← record: isCorrect(boolean)
  response/CachedQuizAnswerDto.java    ← record: questionId, choiceId, isCorrect
```

---

## 수정 파일 (8개)

| 파일 | 수정 내용 |
|------|-----------|
| `common/exception/value/ErrorCode.java` | `QUESTION_NOT_FOUND`(404), `INVALID_CHOICE_FOR_QUESTION`(400) 추가 |
| `episode/service/EpisodeCacheService.java` | `hasQuizAnswer`, `cacheQuizAnswer`, `getQuizAnswers` 메서드 선언 추가 |
| `episode/service/EpisodeCacheServiceImpl.java` | 위 3개 메서드 구현 + `clearSession`에 퀴즈 키 삭제 추가 |
| `episode/service/EpisodeService.java` | `submitQuizAnswer(UUID memberId, UUID sessionId, UUID episodeId, QuizAnswerRequest request)` 선언 추가 |
| `episode/service/EpisodeServiceImpl.java` | `submitQuizAnswer` 구현 (`@Transactional` 오버라이드 불필요 — DB 쓰기 없음) |
| `episode/controller/EpisodeController.java` | `POST .../quiz-answers` 엔드포인트 추가 |
| `episode/controller/EpisodeControllerDocs.java` | Swagger 문서 추가 |
| `game/service/GameSessionServiceImpl.java` | 세이브포인트 flush에 퀴즈 INSERT + 퀴즈 보너스 잔액 합산 추가 |

---

## 코딩 표준 체크리스트

구현 전 반드시 확인:

- [ ] Repository는 인터페이스 + JpaRepository(package-private) + Impl 3파일 패턴
- [ ] DTO는 Java record, request/response 폴더 분리
- [ ] Service는 인터페이스 + Impl 분리, 클래스 레벨 `@Transactional(readOnly = true)`
- [ ] `submitQuizAnswer`는 DB 쓰기 없으므로 메서드 레벨 `@Transactional` 오버라이드 불필요
- [ ] ErrorCode는 static import 후 `throw new BusinessException(QUESTION_NOT_FOUND)` 형태
- [ ] QuizAnswerRedisRepository의 TTL은 기존 StoryAnswerRedisRepository와 동일하게 7일
- [ ] `EpisodeCacheServiceImpl`의 KEY 상수: `wb:session:%s:quiz:answer:%s`, `wb:session:%s:quiz:pending`
- [ ] `clearSession`은 story 키와 quiz 키 모두 삭제
