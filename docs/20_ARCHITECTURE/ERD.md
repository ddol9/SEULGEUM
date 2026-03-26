# ERD (Entity Relationship Diagram)

> 실제 ERD 이미지는 팀 Wiki 또는 Figma를 참조하세요. 이 문서는 테이블 구조와 관계를 텍스트로 정리합니다.

---

## 테이블 목록

### members
회원 정보

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `provider` | ENUM | `GOOGLE`, `NAVER`, `KAKAO` |
| `provider_id` | VARCHAR(255) | OAuth2 고유 식별자 |
| `email` | VARCHAR(255) NULL | 소셜 로그인 이메일 |
| `name` | VARCHAR(100) NULL | 소셜 로그인 이름 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### game_sessions
게임 세션

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `member_id` | BINARY(16) FK | members.id |
| `nickname` | VARCHAR(100) | 게임 내 닉네임 |
| `gender` | ENUM | `MAN`, `WOMAN` |
| `status` | ENUM | `IN_PROGRESS`, `COMPLETED`, `ABANDONED` |
| `current_month` | TINYINT | 현재 월 (1~6), default 1 |
| `current_week` | TINYINT | 현재 주차 (0~4), default 0 |
| `balance` | INT | 잔액 단일 진실 공급원, default 500000 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### episodes
에피소드 마스터 데이터

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_key` | VARCHAR(100) | 예: `episode-1w-earphone` |
| `episode_month` | TINYINT | 1~6 |
| `episode_week` | TINYINT | 0~4 |
| `title` | VARCHAR(100) | |
| `episode_type` | ENUM | `PROLOGUE`, `STORY`, `QUIZ`, `SEMINAR` |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### episode_assets
에피소드 씬(배경+BGM) 정보

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_id` | BINARY(16) FK | episodes.id |
| `scene_key` | VARCHAR(100) | 예: `scene-1` |
| `scene_order` | TINYINT | 재생 순서 ≥ 1 |
| `background_key` | VARCHAR(100) | 배경 이미지 에셋 키 |
| `background_sub_key` | VARCHAR(100) NULL | 보조 배경 이미지 에셋 키 |
| `bgm_key` | VARCHAR(100) NULL | BGM 에셋 키 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### dialogues
씬 내 대사 목록

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_asset_id` | BINARY(16) FK | episode_assets.id |
| `order_index` | TINYINT | 대사 출력 순서 ≥ 1 |
| `speaker` | VARCHAR(20) | `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` |
| `talk` | TEXT | 대사 텍스트 |
| `character_key` | VARCHAR(100) NULL | 캐릭터 이미지 에셋 키 |
| `emotion` | VARCHAR(50) NULL | 표정 에셋 키 |
| `sfx_key` | VARCHAR(100) NULL | 효과음 에셋 키 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### story_choice_options
스토리 에피소드 선택지 (A/B)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_id` | BINARY(16) FK | episodes.id |
| `option_label` | VARCHAR(5) | `A` 또는 `B` |
| `display_cost` | VARCHAR(50) | 예: `20만원 소비` |
| `description` | VARCHAR(300) | 선택지 설명 |
| `balance_delta` | INT | 선택 즉시 차감액. 음수=지출, 양수=수입 |
| `report_category` | ENUM | `IMPULSE`, `FRAUD`, `FINANCIAL`, `NONE` |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### choice_result_dialogues
선택지 선택 후 결과 대사

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `story_choice_option_id` | BINARY(16) FK | story_choice_options.id |
| `order_index` | TINYINT | 대사 출력 순서 ≥ 1 |
| `speaker` | VARCHAR(20) | `ME`, `MOM`, `FRIEND`, `PARTNER`, `NPC`, `SYSTEM` |
| `talk` | TEXT | 대사 텍스트 |
| `character_key` | VARCHAR(100) NULL | |
| `emotion` | VARCHAR(50) NULL | |
| `sfx_key` | VARCHAR(100) NULL | |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### episode_fixed_events
에피소드별 고정 수입/지출 이벤트 (월급, 월세 등)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_id` | BINARY(16) FK | episodes.id |
| `entry_type` | ENUM | `FIXED_EXPENSE`, `INCOME`, `ADJUSTMENT` |
| `title` | VARCHAR(100) | 예: 월급, 월세 |
| `description` | VARCHAR(255) NULL | |
| `amount` | INT | 음수=지출, 양수=수입 |
| `apply_order` | TINYINT | 같은 에피소드 내 적용 순서, default 1 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### account_book_entries
가계부 항목 (세이브 포인트 시 기록)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `session_id` | BINARY(16) FK | game_sessions.id |
| `episode_id` | BINARY(16) FK | episodes.id |
| `month` | TINYINT | 가계부 항목이 기록된 월 (1~6) |
| `week` | TINYINT | 가계부 항목이 기록된 주차 (0~4) |
| `entry_type` | ENUM | `CHOICE`, `FIXED_EXPENSE`, `INCOME`, `ADJUSTMENT` |
| `title` | VARCHAR(100) | 예: 이어폰 구매, 월세, 월급 |
| `description` | VARCHAR(255) NULL | |
| `amount` | INT | 음수=지출, 양수=수입 |
| `created_at` | DATETIME | |

---

### session_story_answers
세션별 스토리 선택 기록

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `session_id` | BINARY(16) PK, FK | game_sessions.id |
| `episode_id` | BINARY(16) PK, FK | episodes.id |
| `choice_id` | BINARY(16) | story_choice_options.id |
| `answered_at` | DATETIME | |

---

### quiz_questions
퀴즈 문항

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_id` | BINARY(16) FK | episodes.id |
| `question_number` | TINYINT | 1~5 고정 |
| `question_text` | TEXT | |
| `explanation` | TEXT | 오답 해설 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### quiz_choices
퀴즈 보기

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `question_id` | BINARY(16) FK | quiz_questions.id |
| `choice_text` | VARCHAR(300) | |
| `is_correct` | BOOLEAN | |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### session_quiz_answers
세션별 퀴즈 답안 기록

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `session_id` | BINARY(16) PK, FK | game_sessions.id |
| `question_id` | BINARY(16) PK, FK | quiz_questions.id |
| `choice_id` | BINARY(16) | quiz_choices.id |
| `answered_at` | DATETIME | |

---

### seminars
세미나 에피소드 컨텐츠

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `episode_id` | BINARY(16) PK, FK | episodes.id |
| `seminar_title` | VARCHAR(100) | |
| `summary` | VARCHAR(255) NULL | |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### seminar_sections
세미나 섹션 (세미나 1개 → N개 섹션)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `episode_id` | BINARY(16) FK | seminars.episode_id |
| `display_order` | TINYINT | 섹션 표시 순서 ≥ 1 |
| `title` | VARCHAR(100) | |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### seminar_slide_points
세미나 슬라이드 포인트 (섹션 1개 → N개 슬라이드 포인트)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `section_id` | BINARY(16) FK | seminar_sections.id |
| `display_order` | TINYINT | 포인트 표시 순서 ≥ 1 |
| `header` | VARCHAR(255) | 슬라이드 제목 |
| `description` | VARCHAR(255) NULL | 슬라이드 부제목 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### seminar_slide_items
세미나 슬라이드 항목 (슬라이드 포인트 1개 → N개 항목)

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `slide_point_id` | BINARY(16) FK | seminar_slide_points.id |
| `display_order` | TINYINT | 항목 표시 순서 ≥ 1 |
| `content` | VARCHAR(255) | 항목 내용 |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

---

### diagnosis_reports
진단 보고서

| 컬럼 | 타입 | 설명 |
|------|------|------|
| `id` | BINARY(16) PK | UUID |
| `session_id` | BINARY(16) FK | game_sessions.id |
| `ending_grade` | VARCHAR(5) | `final_balance` 기준으로 백엔드가 계산하여 저장하는 최종 등급. `S`, `A`, `B`, `F` |
| `final_balance` | INT | 게임 종료 시 최종 잔액 |
| `impulse_count` | INT | 백엔드가 집계하여 저장하는 충동소비 선택 횟수 |
| `fraud_count` | INT | 백엔드가 집계하여 저장하는 사기 피해 선택 횟수 |
| `financial_behavior_count` | INT | 백엔드가 집계하여 저장하는 올바른 금융 행동 횟수 |
| `fin_know_feedback` | TEXT NULL | AI 생성 금융 지식 피드백 |
| `fin_act_feedback` | TEXT NULL | AI 생성 금융 행동 피드백 |
| `fin_impulse_feedback` | TEXT NULL | AI 생성 충동소비 피드백 |
| `fin_cheat_feedback` | TEXT NULL | AI 생성 금융사기 대응 피드백 |
| `fin_all_feedback` | TEXT NULL | AI 생성 종합 피드백 |
| `status` | ENUM | `PENDING`, `COMPLETED`, `FAILED`, `FAILED_AI_ERROR`, `FAILED_DATA_ERROR` |
| `created_at` | DATETIME | |
| `updated_at` | DATETIME | |

> `ending_grade`는 FastAPI 응답값이 아니라 `final_balance` 기준 백엔드 계산 결과를 저장합니다.
> `impulse_count`, `fraud_count`, `financial_behavior_count`도 FastAPI 응답값이 아니라 백엔드 집계 결과를 저장합니다.
> `status`: `PENDING`=AI 처리 중, `COMPLETED`=완료, `FAILED_AI_ERROR`=AI 오류(재요청 가능), `FAILED_DATA_ERROR`=데이터 오류(재요청 불가), `FAILED`=레거시

---

## 관계 요약

```
members (1) ──── (N) game_sessions
game_sessions (1) ──── (N) account_book_entries
game_sessions (1) ──── (N) session_story_answers
game_sessions (1) ──── (N) session_quiz_answers
game_sessions (1) ──── (1) diagnosis_reports

episodes (1) ──── (N) episode_assets
episode_assets (1) ──── (N) dialogues
episodes (1) ──── (N) story_choice_options
story_choice_options (1) ──── (N) choice_result_dialogues
episodes (1) ──── (N) episode_fixed_events
episodes (1) ──── (N) quiz_questions
quiz_questions (1) ──── (N) quiz_choices
episodes (1) ──── (1) seminars
seminars (1) ──── (N) seminar_sections
seminar_sections (1) ──── (N) seminar_slide_points
seminar_slide_points (1) ──── (N) seminar_slide_items
```
