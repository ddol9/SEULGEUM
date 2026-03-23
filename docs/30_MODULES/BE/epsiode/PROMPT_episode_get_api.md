# 에피소드 조회 API 구현 프롬프트

## 배경

에피소드 조회 API (`GET /api/sessions/{sessionId}/episodes?month={month}&week={week}`)를 구현한다.
week 값에 따라 STORY / QUIZ / SEMINAR 세 가지 다른 응답을 반환하는 polymorphic API이다.

---

## 선행 완료 사항

- `EpisodeController`의 `@RequestMapping`을 `/api/v1/sessions/{sessionId}/episodes/{episodeId}` →
  `/sessions/{sessionId}/episodes`로 수정 완료
- `@PostMapping("/choices")` → `@PostMapping("/{episodeId}/choices")`로 수정 완료

---

## 설계 결정 사항

### week → EpisodeType 매핑

| week | 타입 |
|------|------|
| 0 | QUIZ |
| 1 ~ 3 | STORY |
| 4 | SEMINAR |

단일 API로 유지한다. FE는 month+week 좌표로 호출하고, 응답의 `type` 필드로 렌더링을 분기한다.

### 응답 구조

```java
record EpisodeResponse(EpisodeType type, Object result)
```

`result`는 타입에 따라 `StoryEpisodeResult` / `QuizEpisodeResult` / `SeminarEpisodeResult` 중 하나가 담긴다.

---

## 처리 흐름

```
1. 세션 존재 확인                                    → SESSION_NOT_FOUND
2. 세션 소유자 확인                                  → SESSION_ACCESS_DENIED (403)
3. 세션 IN_PROGRESS 확인                            → SESSION_NOT_ACTIVE (409)
4. 요청 month/week == session.currentMonth/currentWeek 확인
                                                    → INVALID_EPISODE_PROGRESS (400, 신규 에러코드)
5. findByMonthAndWeek(month, week) → 에피소드 단건 조회 → EPISODE_NOT_FOUND
6. episodeType 분기

   [STORY]
     ① findByEpisodeId(episodeId)                   → EpisodeAsset 목록 (ORDER BY scene_order)
     ② findByEpisodeAssetIdIn(assetIds)             → Dialogue 전체 배치 조회 (N+1 방지)
        메모리에서 episodeAssetId 기준으로 그룹핑
     ③ findByEpisodeId(episodeId)                   → StoryChoiceOption 목록
     → StoryEpisodeResult 조립

   [QUIZ]
     ① findByEpisodeId(episodeId)                   → QuizQuestion 목록 (ORDER BY question_number)
        (QuizQuestion 레포지토리는 퀴즈 정답 API 프롬프트에서 생성 예정)
     ② findByQuestionIdIn(questionIds)              → QuizChoice 전체 배치 조회
        메모리에서 questionId 기준으로 그룹핑
     → QuizEpisodeResult 조립

   [SEMINAR]
     ① findByEpisodeId(episodeId)                   → Seminar 단건 (episodeId가 PK)
     → SeminarEpisodeResult 조립
```

---

## 신규 생성 파일

### Repository (각 3파일 패턴: 인터페이스 + JpaRepository(package-private) + Impl)

```
episode/repository/
  EpisodeAssetRepository.java          ← findByEpisodeId(UUID episodeId)
  EpisodeAssetJpaRepository.java
  EpisodeAssetRepositoryImpl.java

  DialogueRepository.java              ← findByEpisodeAssetIdIn(List<UUID> episodeAssetIds)
  DialogueJpaRepository.java           ← List<Dialogue> findByEpisodeAssetIdIn(List<UUID>)
  DialogueRepositoryImpl.java

  SeminarRepository.java               ← findByEpisodeId(UUID episodeId) → Optional<Seminar>
  SeminarJpaRepository.java
  SeminarRepositoryImpl.java
```

> QuizQuestion / QuizChoice 레포지토리는 퀴즈 정답 API 프롬프트(PROMPT_quiz_answer_api.md) 참고.
> 단, QuizChoiceRepository에 `findByQuestionIdIn(List<UUID>)` 메서드가 추가로 필요하다.

### DTO

```
episode/dto/response/
  EpisodeResponse.java          ← record(EpisodeType type, Object result)

  StoryEpisodeResult.java       ← record(UUID episodeId, String title, List<SceneDto> scenes, List<StoryChoiceDto> choices)
  SceneDto.java                 ← record(int sceneOrder, String backgroundKey, String bgmKey, List<DialogueDto> dialogues)
                                   DialogueDto는 기존 것 재사용
  StoryChoiceDto.java           ← record(UUID choiceId, String displayCost, String description)

  QuizEpisodeResult.java        ← record(UUID episodeId, String title, List<QuizQuestionDto> questions)
  QuizQuestionDto.java          ← record(UUID questionId, int questionOrder, String questionText, String description, List<QuizChoiceDto> choices)
  QuizChoiceDto.java            ← record(UUID choiceId, String choiceText)

  SeminarEpisodeResult.java     ← record(UUID episodeId, String seminarTitle, String summary, String content)
```

---

## 수정 파일

| 파일 | 수정 내용 |
|------|-----------|
| `ErrorCode.java` | `INVALID_EPISODE_PROGRESS(HttpStatus.BAD_REQUEST, "INVALID_EPISODE_PROGRESS", "현재 진행 위치와 요청 month/week가 일치하지 않습니다.")` 추가 |
| `EpisodeService.java` | `getEpisode(UUID memberId, UUID sessionId, int month, int week)` 선언 추가 |
| `EpisodeServiceImpl.java` | `getEpisode` 구현 (클래스 레벨 `@Transactional(readOnly = true)` 그대로 적용됨) |
| `EpisodeController.java` | `@GetMapping` 엔드포인트 추가 (`@RequestParam int month`, `@RequestParam int week`) |
| `EpisodeControllerDocs.java` | GET 에피소드 조회 Swagger 추가 |

---

## 코딩 표준 체크리스트

구현 전 반드시 확인:

- [ ] `EpisodeRepository.findByMonthAndWeek`는 `List<Episode>`를 반환함. 에피소드가 없으면 empty list → `EPISODE_NOT_FOUND` throw
- [ ] Dialogue 배치 조회 시 `findByEpisodeAssetIdIn` 사용. 씬별로 따로 조회하면 N+1 발생
- [ ] QuizChoice 배치 조회 시 `findByQuestionIdIn` 사용. 마찬가지로 N+1 주의
- [ ] `EpisodeResponse`의 `result` 필드 타입을 `Object`로 선언하되, Jackson 직렬화 시 실제 record의 필드가 정상 출력되는지 확인
- [ ] `StoryChoiceDto`는 선택지 결과(balanceDelta 등)를 포함하지 않음 — displayCost, description만 노출
- [ ] `QuizQuestionDto`의 `description` 필드는 `QuizQuestion.explanation`에 해당함 (API 스펙 필드명 확인)
- [ ] `SeminarEpisodeResult`에는 `episodeId` 포함 (API 스펙 예시 확인)
- [ ] `EpisodeController`의 기존 `@PostMapping("/{episodeId}/choices")` 경로는 유지
