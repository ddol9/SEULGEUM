-- ============================================================
-- 노트북 마련 대작전 — INSERT DATA
-- 대상 테이블: episodes, episode_assets, dialogues,
--              story_choice_options, choice_result_dialogues
-- 세미나 관련 테이블은 기존 데이터 유지
-- ============================================================
-- 여자친구/남자친구 처리 정책:
--   동일한 episode_asset에 두 row를 삽입 (character_key만 상이)
--   백엔드에서 game_sessions.gender 기준으로 필터링
--     gender = 'WOMAN' → character_key = 'boy_friend'
--     gender = 'MAN'   → character_key = 'girl_friend'
-- ============================================================

-- ============================================================
-- [PROLOGUE] 1월 0주차
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')),
        'episode-prologue', 1, 0, '노트북 사고', 'PROLOGUE', NOW(), NOW());

-- episode_assets
INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')), 'scene-1', 1, 'room', 'before_drop_coffee', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')), 'scene-2', 2, 'room', 'after_drop_coffee', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')), 'scene-3', 3, 'room', 'broken_laptop', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')), 'scene-4', 4, 'room', 'laptop_search', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')), 'scene-5', 5, 'room', 'laptop_search', NOW(), NOW());

-- dialogues: scene-1
SET @prologue_asset1 = (SELECT id FROM episode_assets WHERE episode_id = UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')) AND scene_key = 'scene-1');
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 1, 'ME', '내 이름은 {nickname}.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 2, 'ME', '지금 회사에서 일하고 있다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 3, 'ME', '월급은 180만 원.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 4, 'ME', '고정 지출이 120만 원 정도 나가고…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 5, 'ME', '남는 돈은 60만 원.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset1, 6, 'ME', '그래서 한 달에 60만 원씩 모을 수 있다.', NULL, NULL, NULL, NOW(), NOW());

-- dialogues: scene-2
SET @prologue_asset2 = (SELECT id FROM episode_assets WHERE episode_id = UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')) AND scene_key = 'scene-2');
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset2, 1, 'ME', '오늘 할 일 많네...', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset2, 2, 'ME', '빨리 끝내야 하는데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset2, 3, 'ME', '어—?!', NULL, NULL, 'coffee_spilling_sound', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset2, 4, 'ME', '아… 망했다.', NULL, NULL, NULL, NOW(), NOW());

-- dialogues: scene-3
SET @prologue_asset3 = (SELECT id FROM episode_assets WHERE episode_id = UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')) AND scene_key = 'scene-3');
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset3, 1, 'ME', '전원이 안 켜지는데…?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset3, 2, 'ME', '이거 완전히 고장 난 것 같은데…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset3, 3, 'ME', '수리도 힘들 것 같은데…', NULL, NULL, NULL, NOW(), NOW());

-- dialogues: scene-4
SET @prologue_asset4 = (SELECT id FROM episode_assets WHERE episode_id = UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')) AND scene_key = 'scene-4');
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset4, 1, 'ME', '노트북 가격이… 300만 원?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset4, 2, 'ME', '생각보다 너무 비싼데…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset4, 3, 'ME', '지금 당장 살 수 있는 돈은 없고…', NULL, NULL, NULL, NOW(), NOW());

-- dialogues: scene-5
SET @prologue_asset5 = (SELECT id FROM episode_assets WHERE episode_id = UNHEX(REPLACE('6044c0ef-28b0-11f1-829e-3aeafcfb5dcd', '-', '')) AND scene_key = 'scene-5');
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset5, 1, 'ME', '한 달에 60만 원씩 모으면…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset5, 2, 'ME', '5개월이면 300만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset5, 3, 'ME', '쉽지는 않겠지만…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset5, 4, 'ME', '새 노트북을 사려면 어쩔 수 없지.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @prologue_asset5, 5, 'ME', '목표는 300만 원 모으기다!!', NULL, NULL, NULL, NOW(), NOW());

-- ============================================================
-- [1월 1주차] 이어폰 분실
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-1w-earphone', 1, 1, '이어폰 분실', 'STORY', NOW(), NOW());

SET @ep_1m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-1m-1w-earphone');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'scene-1', 1, 'bus', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'scene-2', 2, 'bus', 'buds_search', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'scene-3', 3, 'bus', 'wired_earphones', NOW(), NOW());

SET @a_1m1w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m1w AND scene_key = 'scene-1');
SET @a_1m1w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m1w AND scene_key = 'scene-2');
SET @a_1m1w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m1w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_1, 1, 'ME', '어… 버즈가 안 보이네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_1, 2, 'ME', '어제 지하철에 사람이 많았는데 그때 잃어버린 것 같은데...', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_1, 3, 'ME', '출퇴근할 때 음악 듣는 거 좋았는데 조금 아쉽다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_2, 1, 'ME', '새로운 버즈가 나왔네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_2, 2, 'ME', '디자인도 예쁘고 기능도 좋아 보이는데,', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_2, 3, 'ME', '가격이 20만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_3, 1, 'ME', '어, 줄 이어폰이 있네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_3, 2, 'ME', '그럼 버즈를 안 사도 당장 음악 듣는 데는 문제 없는데...', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m1w_3, 3, 'ME', '지금 새로 사야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'A', '20만원 소비', '새로 나온 버즈 기능도 좋다는데 그냥 살까?', -200000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'B', '0원', '줄 이어폰도 있으니까 당분간 이걸로 버텨 보자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_1m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m1w AND option_label = 'A');
SET @cho_1m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m1w_a, 1, 'ME', '결국 버즈를 샀다!', NULL, NULL, NULL, 'room', 'buds', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m1w_a, 2, 'ME', '노래 소리가 엄청 깨끗하게 들리네!! 기분 좋다.', NULL, NULL, NULL, 'room', 'buds', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m1w_a, 3, 'ME', '근데 남아있는 돈이 별로 없네.. 줄 이어폰으로도 충분했으려나?', NULL, NULL, NULL, 'room', 'buds', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m1w_b, 1, 'ME', '줄 이어폰으로 음악을 듣는 것도 생각보다 괜찮네~', NULL, NULL, NULL, 'room', 'wired_earphones', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m1w_b, 2, 'ME', '돈 아껴서 마음도 편해!', NULL, NULL, NULL, 'room', 'wired_earphones', NOW(), NOW());

-- ============================================================
-- [1월 2주차] 엄마 생일 선물
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-2w-birthday', 1, 2, '엄마 생일 선물', 'STORY', NOW(), NOW());

SET @ep_1m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-1m-2w-birthday');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m2w, 'scene-1', 1, 'company', 'birthday_notification', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m2w, 'scene-2', 2, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m2w, 'scene-3', 3, 'living_room', 'cake_comparison', NOW(), NOW());

SET @a_1m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m2w AND scene_key = 'scene-1');
SET @a_1m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m2w AND scene_key = 'scene-2');
SET @a_1m2w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m2w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_1, 1, 'ME', '이번 주가 엄마 생일이네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_1, 2, 'ME', '첫 월급을 받았으니 선물을 하고 싶은데,', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_1, 3, 'ME', '무엇을 사 드리면 좋을까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_2, 1, 'ME', '호텔 케이크가 좋을 것 같다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_2, 2, 'ME', '모양도 예쁘고 화려하네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_2, 3, 'ME', '근데 가격이 15만 원?!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_3, 1, 'ME', '동네 빵집 케이크도 있네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_3, 2, 'ME', '이건 5만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m2w_3, 3, 'ME', '어떤 케이크를 사야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m2w, 'A', '15만원 소비', '첫 월급인데 좋은 케이크 사 드리자.', -150000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m2w, 'B', '5만원 소비', '엄마가 좋아할 케이크로 준비하자.', -50000, 'FINANCIAL', NOW(), NOW());

SET @cho_1m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m2w AND option_label = 'A');
SET @cho_1m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m2w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_a, 1, 'MOM', '고맙긴 한데… 왜 이렇게 비싼 걸 샀어?', 'mom', 'uncomfortable', NULL, 'living_room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_a, 2, 'MOM', '너 돈 아껴야 하지 않니?', 'mom', 'uncomfortable', NULL, 'living_room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_a, 3, 'ME', '아.. 괜히 너무 비싼 걸 샀나.', NULL, NULL, NULL, 'living_room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_b, 1, 'MOM', '고마워 {nickname}아', 'mom', 'joy', NULL, 'living_room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_b, 2, 'MOM', '엄마가 좋아하는 케이크네.', 'mom', 'joy', NULL, 'living_room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m2w_b, 3, 'ME', '엄마가 좋아하셔서 다행이에요!', NULL, NULL, NULL, 'living_room', 'morning', NOW(), NOW());

-- ============================================================
-- [1월 3주차] 국세청 환급금 스미싱
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-3w-smishing', 1, 3, '국세청 환급금 문자', 'STORY', NOW(), NOW());

SET @ep_1m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-1m-3w-smishing');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'scene-1', 1, 'bus', 'tax_office', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'scene-2', 2, 'company', 'phone_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'scene-3', 3, 'company', 'default', NOW(), NOW());

SET @a_1m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m3w AND scene_key = 'scene-1');
SET @a_1m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m3w AND scene_key = 'scene-2');
SET @a_1m3w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_1m3w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_1, 1, 'ME', '어? 국세청 환급금 문자가 왔네.', NULL, NULL, 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_1, 2, 'ME', '나라에서 나한테 돈을 다시 돌려준다고? 15만 원이나!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_1, 3, 'ME', '링크를 눌러 확인하라고..?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_2, 1, 'ME', '돈 빨리 받고 싶은데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_2, 2, 'ME', '근데 주소가 조금 이상하네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_2, 3, 'ME', '요즘 문자 사기가 많다던데 이것도 사긴가?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_3, 1, 'ME', '음…확인만 해 볼까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_3, 2, 'ME', '아니면 그냥 삭제할까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_1m3w_3, 3, 'ME', '어떻게 해야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'A', '링크 클릭', '확인만 해 보면 되지 않을까?', -150000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'B', '문자 삭제', '이상한 문자 같아. 그냥 삭제하자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_1m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m3w AND option_label = 'A');
SET @cho_1m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_1m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_a, 1, 'ME', '일단 링크 눌러 보자!', NULL, NULL, NULL, 'company', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_a, 2, 'ME', '어? 갑자기 휴대폰이 이상해졌는데?!', NULL, NULL, NULL, 'company', 'hacked', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_a, 3, 'ME', '계좌에서 돈이 빠져나갔어!!', NULL, NULL, NULL, 'company', 'hacked', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_b, 1, 'ME', '문자를 삭제해야겠다.', NULL, NULL, NULL, 'company', 'message_deleted', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_b, 2, 'ME', '요즘 이런 사기가 많다던데.', NULL, NULL, NULL, 'company', 'message_deleted', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_1m3w_b, 3, 'ME', '앞으로도 조심해야겠다.', NULL, NULL, NULL, 'company', 'message_deleted', NOW(), NOW());

-- ============================================================
-- [2월 1주차] 배달 음식 충동 소비
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-1w-delivery', 2, 1, '배달 음식 충동 소비', 'STORY', NOW(), NOW());

SET @ep_2m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-2m-1w-delivery');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'scene-1', 1, 'kitchen', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'scene-2', 2, 'kitchen', 'delivery_app', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'scene-3', 3, 'kitchen', 'delivery_app', NOW(), NOW());

SET @a_2m1w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m1w AND scene_key = 'scene-1');
SET @a_2m1w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m1w AND scene_key = 'scene-2');
SET @a_2m1w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m1w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_1, 1, 'ME', '오늘 일이 많아서 정말 피곤하다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_1, 2, 'ME', '냉장고에 어제 먹다 남은 불고기가 있다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_1, 3, 'ME', '데워 먹으면 저녁 해결할 수 있다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_1, 4, 'ME', '엄마가 오늘 안에는 꼭 먹으라고 했었는데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_1, 5, 'ME', '음.. 근데 오늘 하루종일 치킨이 너무 먹고 싶었는데…', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_2, 1, 'ME', '치킨 할인 이벤트라고 한다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_2, 2, 'ME', '노릇노릇한 치킨 사진을 보니까 너무 맛있어 보인다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_2, 3, 'ME', '가격이 2만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_2, 4, 'ME', '오늘 하루 많이 힘들었는데, 나에게 주는 상으로 그냥 치킨 시켜먹을까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_3, 1, 'ME', '집에 음식이 이미 있는데 어떻게 하지?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_3, 2, 'ME', '치킨이 더 맛있을 것 같긴 한데.. 그래도 엄마가 챙겨주신 불고기 먼저 먹어야 되나', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m1w_3, 3, 'ME', '음… 어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'A', '2만원 소비', '오늘 힘들었으니 그냥 시켜 먹자.', -20000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'B', '0원', '오늘까지 먹으라고 했으니까 집에 있는 음식 먼저 먹자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_2m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m1w AND option_label = 'A');
SET @cho_2m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m1w_a, 1, 'ME', '오늘은 그냥 맛있게 먹자!', NULL, NULL, NULL, 'kitchen', 'before_eating_chicken', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m1w_a, 2, 'ME', '아 배부르다!!! 맛있게 먹긴 했는데 조금 남았네.. 좀 아깝다.', NULL, NULL, NULL, 'kitchen', 'after_eating_chicken', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m1w_a, 3, 'ME', '헉 남은 불고기는 어떻게 해야 되지.. 엄마한테 혼나겠다.', NULL, NULL, NULL, 'kitchen', 'after_eating_chicken', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m1w_b, 1, 'ME', '생각보다 맛있는데?? 그냥 불고기 먹기를 잘했네', NULL, NULL, NULL, 'kitchen', 'bulgogi', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m1w_b, 2, 'ME', '돈도 아꼈고, 엄마랑 약속도 지켰고, 기분 좋다!', NULL, NULL, NULL, 'kitchen', 'bulgogi', NOW(), NOW());

-- ============================================================
-- [2월 2주차] 회식 후 2차
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-2w-afterparty', 2, 2, '회식 후 2차', 'STORY', NOW(), NOW());

SET @ep_2m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-2m-2w-afterparty');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m2w, 'scene-1', 1, 'road', 'in_front_of_bbq_restaurant', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m2w, 'scene-2', 2, 'road', 'checking_time', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m2w, 'scene-3', 3, 'road', 'in_front_of_bbq_restaurant', NOW(), NOW());

SET @a_2m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m2w AND scene_key = 'scene-1');
SET @a_2m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m2w AND scene_key = 'scene-2');
SET @a_2m2w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m2w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_1, 1, 'ME', '오늘 회식 너무 좋았다! 음식도 많이 먹고, 너무 재미있었어.', NULL, NULL, 'after_work_drinks_vibe', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_1, 2, 'NPC', '오늘 회식 너무 즐겁네요! 다른 술집 가서 더 마시고 갈까요?', 'coworker', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_1, 3, 'NPC', '근처에 아는 곳 있어요! 얼른 가요! {nickname}씨도 같이 갈거죠?', 'coworker', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_2, 1, 'ME', '2차 가면 돈을 더 써야 되는데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_2, 2, 'ME', '그리고 시간이 너무 늦어서 지금 집에 안 가면 택시 타고 가야 해', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_3, 1, 'NPC', '{nickname}씨? 같이 갈 거예요?', 'coworker', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_3, 2, 'ME', '재미있어서 더 놀고 싶지만, 택시 타면 택시비가 많이 나올텐데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m2w_3, 3, 'ME', '어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m2w, 'A', '5만원 소비 (택시비 포함)', '오늘은 같이 가서 더 놀자.', -50000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m2w, 'B', '0원', '오늘은 여기까지 하고 집에 가자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_2m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m2w AND option_label = 'A');
SET @cho_2m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m2w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_a, 1, 'ME', '너무 재미있었다!!!!', NULL, NULL, NULL, 'road', 'night_road', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_a, 2, 'ME', '근데 벌써 새벽 1시네.. 시간이 너무 늦어서 지하철은 안 다니고.. 택시 얼른 타야겠다.', NULL, NULL, NULL, 'road', 'night_road', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_a, 3, 'ME', '택시비가 5만원이나 나왔네???? 예상한 것 보다 더 많이 나왔어..!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_b, 1, 'ME', '죄송하지만 시간이 너무 늦어서 먼저 들어가보겠습니다.', NULL, NULL, NULL, 'road', 'in_front_of_bbq_restaurant', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_b, 2, 'ME', '휴 다행히 지하철은 아직 탈 수 있네', NULL, NULL, NULL, 'road', 'in_front_of_bbq_restaurant', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m2w_b, 3, 'ME', '돈도 아끼고 마음 편하다!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW());

-- ============================================================
-- [2월 3주차] 로맨스 스캠 (통관비)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-3w-romance-scam', 2, 3, '로맨스 스캠', 'STORY', NOW(), NOW());

SET @ep_2m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-2m-3w-romance-scam');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'scene-1', 1, 'room', 'evening_message', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'scene-2', 2, 'room', 'morning_message', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'scene-3', 3, 'room', 'video_call', NOW(), NOW());

SET @a_2m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m3w AND scene_key = 'scene-1');
SET @a_2m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m3w AND scene_key = 'scene-2');
SET @a_2m3w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_2m3w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_1, 1, 'NPC', '프로필을 보고 인사했어요.', 'anonymous', 'default', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_1, 2, 'NPC', '당신은 따뜻한 사람 같아요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_1, 3, 'ME', '응? 누구지? 처음 보는 사람인데 되게 친절하다', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_2, 1, 'NPC', '당신을 위해 선물을 준비했어요.', 'anonymous', 'default', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_2, 2, 'NPC', '시계와 향수를 보냈어요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_2, 3, 'NPC', '당신에게 잘 어울릴 것 같아요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_2, 4, 'ME', '누군데 나한테 선물을 보냈다는거지..?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_3, 1, 'NPC', '선물이 한국에 도착했어요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_3, 2, 'NPC', '통관비 30만 원만 보내 주세요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_3, 3, 'ME', '통관비를 30만원이나 달라고?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_3, 4, 'ME', '나한테 선물 주려는 사람한테 이 정도는 줘야 하는건가?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_2m3w_3, 5, 'ME', '이 돈을 보내야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'A', '30만원 송금', '일단 선물을 보냈다는데 고마우니까 송금할까?', -300000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'B', '0원', '모르는 사람에게 돈을 보낼 수는 없지.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_2m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m3w AND option_label = 'A');
SET @cho_2m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_2m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_a, 1, 'ME', '돈 송금하자!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_a, 2, 'ME', '어..? 왜 아무 말도 없지? 선물도 안 오고…', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_a, 3, 'ME', '어?? 계정이 사라졌네???', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_a, 4, 'ME', '그럼 나 30만원 그냥 없어진거야? 내 돈 어떡해…', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_b, 1, 'ME', '모르는 사람한테 돈을 보내면 안 된다고 들었던 것 같아.', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_2m3w_b, 2, 'ME', '휴 더 이상 연락이 없는 것 보니까 역시 이상한 사람이었어.', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW());

-- ============================================================
-- [3월 1주차] 스마트워치 충동 구매
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-1w-smartwatch', 3, 1, '스마트워치 충동 구매', 'STORY', NOW(), NOW());

SET @ep_3m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-3m-1w-smartwatch');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'scene-1', 1, 'company', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'scene-2', 2, 'living_room', 'watch_search', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'scene-3', 3, 'living_room', 'watch_search', NOW(), NOW());

SET @a_3m1w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m1w AND scene_key = 'scene-1');
SET @a_3m1w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m1w AND scene_key = 'scene-2');
SET @a_3m1w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m1w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_1, 1, 'NPC', '이거 갤럭시 워치야.', 'coworker', 'galaxy_watch', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_1, 2, 'NPC', '오늘 샀는데 생각보다 좋더라.', 'coworker', 'galaxy_watch', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_1, 3, 'ME', '와, 디자인이 멋있다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_1, 4, 'ME', '가격이 얼마야?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_1, 5, 'NPC', '30만 원 정도야.', 'coworker', 'galaxy_watch', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_2, 1, 'ME', '화면도 크고 기능도 많네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_2, 2, 'ME', '운동 기록도 되고 알림도 바로 오고.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_2, 3, 'ME', '근데 가격이 30만 원이네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_3, 1, 'ME', '친구도 샀으니까 나도 사고 싶은데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_3, 2, 'ME', '하지만 노트북도 사야 하는데….', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m1w_3, 3, 'ME', '어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'A', '30만원 소비', '하나 있으면 편할 것 같다.', -300000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'B', '0원', '지금은 노트북이 더 중요하다.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_3m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m1w AND option_label = 'A');
SET @cho_3m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_a, 1, 'ME', '오, 워치가 도착했다!', NULL, NULL, NULL, 'room', 'watch_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_a, 2, 'ME', '와, 디자인은 정말 멋있다.', NULL, NULL, NULL, 'room', 'watch_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_a, 3, 'ME', '하지만 통장 잔고가 많이 줄었네...', NULL, NULL, NULL, 'room', 'watch_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_b, 1, 'ME', '쇼핑 앱을 꺼버려야지.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_b, 2, 'ME', '지금은 꼭 필요한 물건이 아니니까.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m1w_b, 3, 'ME', '돈을 아껴서 마음이 편하다.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW());

-- ============================================================
-- [3월 2주차] OTT 자동 결제
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-2w-ott', 3, 2, 'OTT 자동 결제', 'STORY', NOW(), NOW());

SET @ep_3m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-3m-2w-ott');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m2w, 'scene-1', 1, 'living_room', 'netflix_notification', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m2w, 'scene-2', 2, 'living_room', 'netflix_home', NOW(), NOW());

SET @a_3m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m2w AND scene_key = 'scene-1');
SET @a_3m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m2w AND scene_key = 'scene-2');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_1, 1, 'ME', 'OTT 무료 체험이 끝났다고?', NULL, NULL, 'ott_subscription_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_1, 2, 'ME', '내일부터 15,000원이 결제되네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_1, 3, 'ME', '이 서비스 언제 가입했지?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 1, 'ME', '영화랑 드라마가 많네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 2, 'ME', '근데 최근에는 거의 보지 않았네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 3, 'ME', '몇 주 전에 한 번 본 게 전부야.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 4, 'ME', '한 달에 만오천 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 5, 'ME', '1년이면 꽤 큰 돈인데', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m2w_2, 6, 'ME', '해지할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m2w, 'A', '1만 5천원 소비', '언젠가는 보게 될 것 같으니 냅둬야겠다.', -15000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m2w, 'B', '0원', '지금은 거의 사용하지 않으니까 해지 해야지.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_3m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m2w AND option_label = 'A');
SET @cho_3m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m2w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_a, 1, 'ME', '자동 결제 됐네.', NULL, NULL, NULL, 'living_room', 'netflix_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_a, 2, 'ME', '하지만 여전히 거의 보지 않는 것 같은데.', NULL, NULL, NULL, 'living_room', 'netflix_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_a, 3, 'ME', '돈이 조금 아까운 것 같아.', NULL, NULL, NULL, 'living_room', 'netflix_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_b, 1, 'ME', '구독을 바로 해지 해야지.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_b, 2, 'ME', '필요하면 다시 가입하면 되지 뭐.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m2w_b, 3, 'ME', '돈을 아껴서 기분이 좋다.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW());

-- ============================================================
-- [3월 3주차] 지인 돈 빌려달라 (예산 관련)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-3w-loan', 3, 3, '동창 돈 빌려달라', 'STORY', NOW(), NOW());

SET @ep_3m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-3m-3w-loan');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'scene-1', 1, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'scene-2', 2, 'living_room', 'evening', NOW(), NOW());

SET @a_3m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m3w AND scene_key = 'scene-1');
SET @a_3m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_3m3w AND scene_key = 'scene-2');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 1, 'NPC', '야, 오랜만이다.', 'alumnus', 'default', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 2, 'NPC', '잘 지내?', 'alumnus', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 3, 'ME', '어, 잘 지내.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 4, 'NPC', '사실 부탁이 있어.', 'alumnus', 'default', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 5, 'NPC', '10만 원만 빌려 줄 수 있어?', 'alumnus', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_1, 6, 'NPC', '내일 바로 갚을게.', 'alumnus', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_2, 1, 'ME', '갑자기 돈 빌려달라고?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_2, 2, 'ME', '요즘 연락도 거의 없었는데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_3m3w_2, 3, 'ME', '어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'A', '10만원 손실 가능', '친구니까 도와줘야지.', -100000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'B', '0원', '갑작스러운 돈 요청은 조심해야 한다 그랬어.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_3m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m3w AND option_label = 'A');
SET @cho_3m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_3m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_a, 1, 'ME', '그래 돈 빌려줄게….', NULL, NULL, NULL, 'living_room', 'transfer_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_a, 2, 'ME', '왜 답장이 없지?', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_a, 3, 'ME', '며칠이 지나도 연락이 없다고?', NULL, NULL, NULL, 'room', 'morning', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_b, 1, 'ME', '미안 돈 못 빌려줄 것 같아.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_b, 2, 'ME', '요즘 지인 사기도 많다던데.', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_3m3w_b, 3, 'ME', '조심하는 게 좋겠어..', NULL, NULL, NULL, 'living_room', 'evening', NOW(), NOW());

-- ============================================================
-- [4월 1주차] 결혼식 옷 구매
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-1w-wedding-outfit', 4, 1, '결혼식 옷 구매', 'STORY', NOW(), NOW());

SET @ep_4m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-4m-1w-wedding-outfit');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, gender, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-1', 1, 'room', 'wedding_invitation_closeup', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-2-woman', 2, 'department_store', 'female_outfit_400k_closeup', 'WOMAN', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-2-man', 2, 'department_store', 'male_outfit_400k_closeup', 'MAN', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-3-woman', 3, 'department_store', 'female_outfit_150k_closeup', 'WOMAN', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-3-man', 3, 'department_store', 'male_outfit_150k_closeup', 'MAN', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'scene-4', 4, 'department_store', 'default', NULL, NOW(), NOW());

SET @a_4m1w_1   = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-1');
SET @a_4m1w_2_w = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-2-woman');
SET @a_4m1w_2_m = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-2-man');
SET @a_4m1w_3_w = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-3-woman');
SET @a_4m1w_3_m = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-3-man');
SET @a_4m1w_4   = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m1w AND scene_key = 'scene-4');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_1,   1, 'ME', '이번 주말에 사촌 결혼식이네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_1,   2, 'ME', '오랜만에 친척들도 보겠다!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_1,   3, 'ME', '깔끔하게 입고 가야지~', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_w, 1, 'ME', '이 옷 정말 멋있다!', NULL, NULL, 'clothes_shopping', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_w, 2, 'ME', '헉 근데 가격이 40만 원이잖아..!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_w, 3, 'ME', '내 예산으로 괜찮을까..?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_m, 1, 'ME', '이 옷 정말 멋있다!', NULL, NULL, 'clothes_shopping', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_m, 2, 'ME', '헉 근데 가격이 40만 원이잖아..!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_2_m, 3, 'ME', '내 예산으로 괜찮을까..?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_3_w, 1, 'ME', '이 옷도 괜찮다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_3_w, 2, 'ME', '가격은 15만 원이네 이정도면 가격도 괜찮은 것 같아', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_3_m, 1, 'ME', '이 옷도 괜찮다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_3_m, 2, 'ME', '가격은 15만 원이네 이정도면 가격도 괜찮은 것 같아', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m1w_4,   1, 'ME', '어떤 옷을 사야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'A', '40만원 소비', '결혼식이니까 멋있게 입고 가자.', -400000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'B', '15만원 소비', '이 옷도 충분히 괜찮다.', -150000, 'FINANCIAL', NOW(), NOW());

SET @cho_4m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m1w AND option_label = 'A');
SET @cho_4m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m1w_a, 1, 'MOM', '{nickname}아 옷 너무 예쁘다~', 'mom', 'festive', NULL, 'wedding', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m1w_a, 2, 'ME', '돈을 더 쓰기 잘했다. 칭찬을 받으니 기분이 매우 좋다.', NULL, NULL, NULL, 'wedding', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m1w_a, 3, 'ME', '하지만 내 예산보다 더 많은 지출이 생겼어…', NULL, NULL, NULL, 'wedding', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m1w_b, 1, 'ME', '아무도 내 옷을 크게 신경 쓰지 않네', NULL, NULL, NULL, 'wedding', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m1w_b, 2, 'ME', '돈을 아껴서 마음이 편하다. 옷도 나쁘지 않아!', NULL, NULL, NULL, 'wedding', 'default', NOW(), NOW());

-- ============================================================
-- [4월 2주차] 콘서트 티켓 충동 구매
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-2w-concert', 4, 2, '콘서트 티켓 충동 구매', 'STORY', NOW(), NOW());

SET @ep_4m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-4m-2w-concert');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m2w, 'scene-1', 1, 'concert', 'concert_poster', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m2w, 'scene-2', 2, 'concert', 'concert_poster', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m2w, 'scene-3', 3, 'concert', 'concert_poster', NOW(), NOW());

SET @a_4m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m2w AND scene_key = 'scene-1');
SET @a_4m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m2w AND scene_key = 'scene-2');
SET @a_4m2w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m2w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_1, 1, 'ME', '어? 내가 좋아하는 가수 콘서트 광고다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_1, 2, 'ME', '콘서트 예전부터 가고 싶었는데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_2, 1, 'ME', '가서 보면 재미있을 것 같아', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_2, 2, 'ME', '티켓 가격은 10만 원이네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_3, 1, 'ME', '콘서트에 가면 정말 재밌을거야!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_3, 2, 'ME', '하지만 노트북 사야 하는데…돈을 아껴야 하나?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m2w_3, 3, 'ME', '어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m2w, 'A', '10만원 소비', '좋아하는 가수니까 가고 싶다.', -100000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m2w, 'B', '0원', '지금은 돈을 아껴야 한다.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_4m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m2w AND option_label = 'A');
SET @cho_4m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m2w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m2w_a, 1, 'ME', '콘서트 분위기가 정말 좋다.', NULL, NULL, NULL, 'concert', 'concert_hall', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m2w_a, 2, 'ME', '노래도 들으니 감동이야.', NULL, NULL, NULL, 'concert', 'concert_hall', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m2w_a, 3, 'ME', '하지만 이번 달은 돈을 아껴야겠다.', NULL, NULL, NULL, 'concert', 'concert_hall', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m2w_b, 1, 'ME', '콘서트 가고 싶었는데 조금 아쉽다.', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m2w_b, 2, 'ME', '그래도 노트북을 사려면 아껴야지!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW());

-- ============================================================
-- [4월 3주차] 기관 사칭 보이스피싱
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-3w-voice-phishing', 4, 3, '기관 사칭 보이스피싱', 'STORY', NOW(), NOW());

SET @ep_4m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-4m-3w-voice-phishing');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'scene-1', 1, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'scene-2', 2, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'scene-3', 3, 'room', 'incoming_call', NOW(), NOW());

SET @a_4m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m3w AND scene_key = 'scene-1');
SET @a_4m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m3w AND scene_key = 'scene-2');
SET @a_4m3w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_4m3w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_1, 1, 'ME', '어? 모르는 번호로 전화가 오네', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_1, 2, 'ME', '누구지? 일단 받아볼까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_2, 1, 'NPC', '서울중앙지검입니다.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_2, 2, 'NPC', '당신의 계좌가 범죄에 사용됐습니다.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_2, 3, 'NPC', '지금 바로 조치해야 합니다.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_3, 1, 'NPC', '지금 100만 원을 안전 계좌로 보내세요.', 'anonymous', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_3, 2, 'ME', '보통 서울중앙지검에서 전화로 돈을 보내라고 하나', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_4m3w_3, 3, 'ME', '어떻게 해야 하지?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'A', '100만원 보내기', '정말 내 계좌가 범죄에 사용 됐으면 큰일이다.', -1000000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'B', '0원', '경찰에 신고해서 먼저 확인하자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_4m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m3w AND option_label = 'A');
SET @cho_4m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_4m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m3w_a, 1, 'ME', '돈을 보냈는데 왜 전화를 다시 안 받지?', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m3w_a, 2, 'ME', '사기였잖아..!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m3w_b, 1, 'ME', '역시 사기 전화였구나', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_4m3w_b, 2, 'ME', '속지 않고 돈을 지켰어!', NULL, NULL, NULL, 'room', 'evening', NOW(), NOW());

-- ============================================================
-- [5월 1주차] 인형 뽑기 충동 소비
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-1w-claw-machine', 5, 1, '인형 뽑기 충동 소비', 'STORY', NOW(), NOW());

SET @ep_5m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-5m-1w-claw-machine');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'scene-1', 1, 'road', 'in_front_of_arcade', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'scene-2', 2, 'road', 'claw_machine_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'scene-3', 3, 'road', 'wallet_closeup', NOW(), NOW());

SET @a_5m1w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m1w AND scene_key = 'scene-1');
SET @a_5m1w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m1w AND scene_key = 'scene-2');
SET @a_5m1w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m1w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_1, 1, 'ME', '저 인형 귀엽다.', NULL, NULL, 'claw_machine_game', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_1, 2, 'ME', '금방 뽑을 거 같은데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_2, 1, 'ME', '조금만 더 하면 나오겠다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_2, 2, 'ME', '몇 번 더 하면 될 것 같은데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_2, 3, 'ME', '3천 원만 더 넣어 볼까.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_3, 1, 'ME', '이번엔 진짜 잡힐 것 같다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_3, 2, 'ME', '아, 노트북 사려면 돈 모아야 하는데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m1w_3, 3, 'ME', '어떻게 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'A', '3만원 소비', '한 번만 더 해 보자.', -30000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'B', '0원', '괜히 돈만 날릴 것 같아.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_5m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m1w AND option_label = 'A');
SET @cho_5m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_a, 1, 'ME', '계속 돈 넣어 봐야지.', NULL, NULL, NULL, 'road', 'claw_machine_wallet_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_a, 2, 'ME', '아, 왜 인형이 안 뽑히지?', NULL, NULL, NULL, 'road', 'claw_machine_wallet_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_a, 3, 'ME', '3만 원이나 썼네….', NULL, NULL, NULL, 'road', 'claw_machine_wallet_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_b, 1, 'ME', '에이, 그냥 포기할래.', NULL, NULL, NULL, 'road', 'in_front_of_arcade', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_b, 2, 'ME', '괜히 돈 쓸 뻔했다.', NULL, NULL, NULL, 'road', 'in_front_of_arcade', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m1w_b, 3, 'ME', '돈 아껴야지.', NULL, NULL, NULL, 'road', 'in_front_of_arcade', NOW(), NOW());

-- ============================================================
-- [5월 2주차] 어버이날 선물 고민
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-2w-parents-day', 5, 2, '어버이날 선물 고민', 'STORY', NOW(), NOW());

SET @ep_5m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-5m-2w-parents-day');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m2w, 'scene-1', 1, 'living_room', 'calendar_view', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m2w, 'scene-2', 2, 'living_room', 'massager_view', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m2w, 'scene-3', 3, 'living_room', 'massager_carnation_comparison', NOW(), NOW());

SET @a_5m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m2w AND scene_key = 'scene-1');
SET @a_5m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m2w AND scene_key = 'scene-2');
SET @a_5m2w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m2w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_1, 1, 'ME', '이번 주가 어버이날이네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_1, 2, 'ME', '부모님 선물을 사드려야 되겠는데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_1, 3, 'ME', '뭘 사 드리면 좋을까?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_2, 1, 'ME', '안마기가 보인다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_2, 2, 'ME', '엄마랑 아빠 허리가 아프다고 했었던 거 같은데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_2, 3, 'ME', '가격이 20만 원씩이나 하네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_3, 1, 'ME', '카네이션과 케이크도 있는데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_3, 2, 'ME', '두 개 합쳐서 3만 원 정도다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m2w_3, 3, 'ME', '어떤 선물을 사야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m2w, 'A', '20만원 소비', '좋은 선물 드려야지.', -200000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m2w, 'B', '3만원 소비', '선물보다는 마음이야.', -30000, 'FINANCIAL', NOW(), NOW());

SET @cho_5m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m2w AND option_label = 'A');
SET @cho_5m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m2w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_a, 1, 'ME', '안마기 쓰시라고 샀어요.', NULL, NULL, NULL, 'living_room', 'massager', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_a, 2, 'MOM', '이게 20만 원이라고?', 'mom', 'uncomfortable', NULL, 'living_room', 'massager', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_a, 3, 'ME', '어라, 괜히 너무 비싼 걸 샀나.', NULL, NULL, NULL, 'living_room', 'massager', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_b, 1, 'ME', '카네이션과 케이크예요.', NULL, NULL, NULL, 'living_room', 'carnation', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_b, 2, 'MOM', '정말 고맙다.', 'mom', 'joy', NULL, 'living_room', 'carnation', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m2w_b, 3, 'ME', '엄마가 웃어서 다행이다.', NULL, NULL, NULL, 'living_room', 'carnation', NOW(), NOW());

-- ============================================================
-- [5월 3주차] 투자 사기
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-3w-investment-scam', 5, 3, '투자 사기', 'STORY', NOW(), NOW());

SET @ep_5m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-5m-3w-investment-scam');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'scene-1', 1, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'scene-2', 2, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'scene-3', 3, 'living_room', 'message_screen', NOW(), NOW());

SET @a_5m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m3w AND scene_key = 'scene-1');
SET @a_5m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m3w AND scene_key = 'scene-2');
SET @a_5m3w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_5m3w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_1, 1, 'ME', '피곤하다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_1, 2, 'ME', '어?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_1, 3, 'ME', '메시지 왔네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_2, 1, 'NPC', '지금 좋은 투자 정보가 있어.', 'acquaintance', 'default', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_2, 2, 'NPC', '150만 원 넣으면 돈이 3배 되는데 할래?', 'acquaintance', 'default', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_2, 3, 'ME', '정말 그런가?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_3, 1, 'ME', '150만 원이면 큰 돈인데.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_3, 2, 'ME', '노트북 살 돈도 모으는 중이고.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_5m3w_3, 3, 'ME', '어떻게 해야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'A', '150만원 보내기', '정말 돈이 늘어날지도 모르잖아.', -1500000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'B', '0원', '말이 안 되는 것 같아. 너무 위험하지 않을까?', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_5m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m3w AND option_label = 'A');
SET @cho_5m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_5m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_a, 1, 'ME', '돈 보낼게요.', NULL, NULL, NULL, 'living_room', 'transfer_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_a, 2, 'ME', '어라, 왜 연락 안 되지?', NULL, NULL, NULL, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_a, 3, 'ME', '사기였어?!', NULL, NULL, NULL, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_b, 1, 'ME', '투자는 못 할 것 같아요.', NULL, NULL, NULL, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_b, 2, 'ME', '조금 아쉽긴 한데.', NULL, NULL, NULL, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_5m3w_b, 3, 'ME', '괜히 돈 잃었을 수도 있을 거니까.', NULL, NULL, NULL, 'living_room', 'message_screen', NOW(), NOW());

-- ============================================================
-- [6월 1주차] 여름 옷 쇼핑
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-1w-summer-shopping', 6, 1, '여름 옷 쇼핑', 'STORY', NOW(), NOW());

SET @ep_6m1w = (SELECT id FROM episodes WHERE episode_key = 'episode-6m-1w-summer-shopping');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'scene-1', 1, 'department_store', 'default', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'scene-2', 2, 'department_store', 'price_tag_closeup', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'scene-3', 3, 'department_store', 'shopping_cart', NOW(), NOW());

SET @a_6m1w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m1w AND scene_key = 'scene-1');
SET @a_6m1w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m1w AND scene_key = 'scene-2');
SET @a_6m1w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m1w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_1, 1, 'ME', '벌써 여름이네.. 여름 옷 하나 사야겠다.', NULL, NULL, 'clothes_shopping', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_1, 2, 'ME', '이 셔츠 괜찮다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_2, 1, 'ME', '가격은 3만 원이다. 하나만 사도 충분한데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_2, 2, 'ME', '그런데 다른 옷도 눈에 들어온다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_3, 1, 'ME', '다 합해서 20만 원 정도네.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_3, 2, 'ME', '하지만 노트북 살 돈도 모으는 중인데..', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m1w_3, 3, 'ME', '어떻게 하지?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'A', '20만원 소비', '여름 옷이 많으면 좋겠다.', -200000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'B', '3만원 소비', '필요한 것만 사자.', -30000, 'FINANCIAL', NOW(), NOW());

SET @cho_6m1w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m1w AND option_label = 'A');
SET @cho_6m1w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m1w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_a, 1, 'ME', '여러 벌 옷을 샀다. 옷장이 풍성해졌다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_full', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_a, 2, 'ME', '주변에서 옷 이쁘다고 칭찬해준다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_full', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_a, 3, 'ME', '하지만 돈이 많이 줄었다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_full', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_b, 1, 'ME', '셔츠 한 벌만 샀다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_sparse', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_b, 2, 'ME', '이거 하나면 충분하다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_sparse', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m1w_b, 3, 'ME', '노트북 목표에 더 가까워졌다.', NULL, NULL, NULL, 'wardrobe', 'wardrobe_sparse', NOW(), NOW());

-- ============================================================
-- [6월 2주차] 100일 기념 선물 (gender 분기 포함)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-2w-anniversary', 6, 2, '100일 기념 선물', 'STORY', NOW(), NOW());

SET @ep_6m2w = (SELECT id FROM episodes WHERE episode_key = 'episode-6m-2w-anniversary');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m2w, 'scene-1', 1, 'living_room', 'calendar_view', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m2w, 'scene-2', 2, 'wardrobe', 'luxury_perfume', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m2w, 'scene-3', 3, 'wardrobe', 'budget_perfume', NOW(), NOW());

SET @a_6m2w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m2w AND scene_key = 'scene-1');
SET @a_6m2w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m2w AND scene_key = 'scene-2');
SET @a_6m2w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m2w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_1, 1, 'ME', '이번 주가 100일이네? 벌써 100일 이라니!', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_1, 2, 'ME', '선물을 준비해야겠다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_1, 3, 'ME', '향수 괜찮겠다', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_2, 1, 'ME', '고급 향수가 보인다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_2, 2, 'ME', '가격은 22만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_2, 3, 'ME', '생각보다 비싸다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_3, 1, 'ME', '향수 세트는 10만 원이다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_3, 2, 'ME', '편지도 같이 쓰면 좋겠다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m2w_3, 3, 'ME', '어떤 선물을 해야 할까?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m2w, 'A', '22만원 소비', '그래, 비싼 향수가 좋지! 좋은 걸로 사주자!', -220000, 'IMPULSE', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m2w, 'B', '10만원 소비', '저렴하지만 마음을 같이 전하자.', -100000, 'FINANCIAL', NOW(), NOW());

SET @cho_6m2w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m2w AND option_label = 'A');
SET @cho_6m2w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m2w AND option_label = 'B');

-- 선택지 A 결과 — 여자친구 버전 (gender = 'MAN')
INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 1, 'ME', '향수를 선물했다.', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 2, 'PARTNER', '고마워…', 'girl_friend', 'uncomfortable', NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 3, 'ME', '표정이 조금 애매하다. 향이 별로였나..', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW());
-- 선택지 A 결과 — 남자친구 버전 (gender = 'WOMAN')
INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 1, 'ME', '향수를 선물했다.', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 2, 'PARTNER', '고마워…', 'boy_friend', 'uncomfortable', NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_a, 3, 'ME', '표정이 조금 애매하다. 향이 별로였나..', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW());

-- 선택지 B 결과 — 여자친구 버전 (gender = 'MAN')
INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 1, 'ME', '향수와 편지를 선물했다.', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 2, 'PARTNER', '어? 향 너무 좋다! 편지도 감동이야!', 'girl_friend', 'joy', NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 3, 'ME', '다행이다. 기분 좋다 ㅎㅎ', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW());
-- 선택지 B 결과 — 남자친구 버전 (gender = 'WOMAN')
INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 1, 'ME', '향수와 편지를 선물했다.', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 2, 'PARTNER', '어? 향 너무 좋다! 편지도 감동이야!', 'boy_friend', 'joy', NULL, 'road', 'daytime', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m2w_b, 3, 'ME', '다행이다. 기분 좋다 ㅎㅎ', NULL, NULL, NULL, 'road', 'daytime', NOW(), NOW());

-- ============================================================
-- [6월 3주차] 메신저 피싱
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at)
VALUES (UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-3w-messenger-phishing', 6, 3, '메신저 피싱', 'STORY', NOW(), NOW());

SET @ep_6m3w = (SELECT id FROM episodes WHERE episode_key = 'episode-6m-3w-messenger-phishing');

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, background_sub_key, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'scene-1', 1, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'scene-2', 2, 'living_room', 'message_screen', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'scene-3', 3, 'living_room', 'message_screen', NOW(), NOW());

SET @a_6m3w_1 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m3w AND scene_key = 'scene-1');
SET @a_6m3w_2 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m3w AND scene_key = 'scene-2');
SET @a_6m3w_3 = (SELECT id FROM episode_assets WHERE episode_id = @ep_6m3w AND scene_key = 'scene-3');

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_1, 1, 'ME', '어?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_1, 2, 'ME', '엄마에게 메시지가 왔다.', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_2, 1, 'NPC', '아들. 엄마 휴대폰 액정이 깨졌어..ㅠㅠ', 'mom', 'uncomfortable', 'smishing_scam_text_alert', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_2, 2, 'NPC', '지금 휴대폰이 잘 안돼….수리비가 필요한데..', 'mom', 'uncomfortable', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_2, 3, 'NPC', '바로 50만 원만 보내 줄래? 금방 돌려줄게', 'mom', 'uncomfortable', NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_3, 1, 'ME', '엄마 휴대폰이 고장났다고?', NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_3, 2, 'ME', '50만 원이면 큰 돈인데…노트북 사려면 돈 모아야 하는데…..',NULL, NULL, NULL, NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @a_6m3w_3, 3, 'ME', '어떻게 해야 할까…? 근데 엄마가 원래 이런 말투였나…?', NULL, NULL, NULL, NOW(), NOW());

INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at)
VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'A', '50만원 보내기', '엄마니까 보내 드리자.', -500000, 'FRAUD', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'B', '0원', '먼저 직접 확인하자.', 0, 'FINANCIAL', NOW(), NOW());

SET @cho_6m3w_a = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m3w AND option_label = 'A');
SET @cho_6m3w_b = (SELECT id FROM story_choice_options WHERE episode_id = @ep_6m3w AND option_label = 'B');

INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, background_key, background_sub_key, created_at, updated_at) VALUES
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_a, 1, 'ME', '돈 보냈어.', NULL, NULL, 'mom_phone_ringtone', 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_a, 2, 'MOM', '무슨 돈?', 'mom', 'default', NULL, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_a, 3, 'ME', '휴대폰 고장 났다고 했잖아!', NULL, NULL, NULL, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_a, 4, 'MOM', '나 그런 문자 보낸 적 없는데? 어디에 돈 보낸거니?', 'mom', 'uncomfortable', NULL, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_a, 5, 'ME', '사기였구나..!', NULL, NULL, NULL, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_b, 1, 'ME', '엄마, 핸드폰 고장났어? 문자 보냈길래', NULL, NULL, 'mom_phone_ringtone', 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_b, 2, 'MOM', '나는 그런 문자 보낸 적 없다.', 'mom', 'default', NULL, 'room', 'incoming_call', NOW(), NOW()),
  (UNHEX(REPLACE(UUID(), '-', '')), @cho_6m3w_b, 3, 'ME', '왠지 사기 같았어! 다행이다', NULL, NULL, NULL, 'room', 'incoming_call', NOW(), NOW());

-- ============================================================
-- episode_fixed_events
--    월급: 각 월 1주차 에피소드  +1,800,000
--    월세: 각 월 3주차 에피소드  -500,000
--    6월 3주: 노트북 구매 -800,000 (apply_order=2)
-- ============================================================
INSERT INTO episode_fixed_events (id, episode_id, entry_type, title, description, amount, apply_order, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_1m1w, 'INCOME',        '월급',    '첫 번째 월급',          1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_1m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_2m1w, 'INCOME',        '월급',    '두 번째 월급',          1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_2m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_3m1w, 'INCOME',        '월급',    '세 번째 월급',          1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_3m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_4m1w, 'INCOME',        '월급',    '네 번째 월급',          1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_4m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_5m1w, 'INCOME',        '월급',    '다섯 번째 월급',        1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_5m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(UUID(), '-', '')), @ep_6m1w, 'INCOME',        '월급',    '여섯 번째 월급',        1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'FIXED_EXPENSE', '월세',    '이번 달 월세',          -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'FIXED_EXPENSE', '생활비',  '이번 달 생활비',        -700000,  2, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), @ep_6m3w, 'ADJUSTMENT',    '노트북 구매','목표 달성! 노트북 구매', -800000, 3, NOW(), NOW());

-- ============================================================
-- 7. 퀴즈 에피소드 episodes (6개 — 2월~6월 퀴즈, episode_week=0)
--    게임 구조: 매월 0주차 = 전달 학습 복습 퀴즈
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
-- 2월 퀴즈 (1월 학습 복습: 돈의 기본 개념)
(UNHEX(REPLACE(UUID(),'-','')), 'episode-2m-0w-quiz', 2, 0, '돈이 무엇인지 알아요?',     'QUIZ', NOW(), NOW()),
-- 3월 퀴즈 (2월 학습 복습: 예산/계획)
(UNHEX(REPLACE(UUID(),'-','')), 'episode-3m-0w-quiz', 3, 0, '돈 계획을 세울 수 있어요?', 'QUIZ', NOW(), NOW()),
-- 4월 퀴즈 (3월 학습 복습: 소비 판단)
(UNHEX(REPLACE(UUID(),'-','')), 'episode-4m-0w-quiz', 4, 0, '필요한 것을 고를 수 있어요?','QUIZ', NOW(), NOW()),
-- 5월 퀴즈 (4월 학습 복습: 금융 사기 기초)
(UNHEX(REPLACE(UUID(),'-','')), 'episode-5m-0w-quiz', 5, 0, '내 정보를 지킬 수 있어요?', 'QUIZ', NOW(), NOW()),
-- 6월 퀴즈 (5월 학습 복습: 메신저/보이스피싱)
(UNHEX(REPLACE(UUID(),'-','')), 'episode-6m-0w-quiz', 6, 0, '사기 문자를 알아챌 수 있어요?','QUIZ', NOW(), NOW());


-- ============================================================
-- 8. quiz_questions (5개월 × 4문항 = 20개)
--    episode_id : episodes.episode_key 서브쿼리
-- ============================================================
INSERT INTO quiz_questions (id, episode_id, question_number, question_text, explanation, created_at, updated_at) VALUES
-- [2월 퀴즈] 1월 학습 복습
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 1, '돈은 무엇에 사용하나요?',       '돈은 물건을 사기 위해 사용해요. 음식, 옷, 필요한 물건을 살 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 2, '왜 돈이 필요할까요?',           '우리는 필요한 물건을 사기 위해 돈이 필요해요. 돈이 있어야 생활이 편해져요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 3, '옛날에는 돈 대신 무엇을 했나요?', '옛날에는 돈이 없어서 물건과 물건을 바꿨어요. 이것을 "물물교환"이라고 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 4, '돈이 있으면 좋은 점은 무엇인가요?', '돈이 있으면 원하는 물건을 쉽게 살 수 있어요. 그래서 생활이 더 편해져요.', NOW(), NOW()),
-- [3월 퀴즈] 2월 학습 복습
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 1, '돈을 사용할 때 어떻게 해야 할까요?', '내가 가진 돈 안에서 써야 해요. 돈보다 많이 쓰면 문제가 생겨요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 2, '돈이 부족할 때는 어떻게 해야 할까요?', '돈이 부족하면 하나만 골라야 해요. 꼭 필요한 것을 먼저 선택해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 3, '돈이 없으면 어떤 일이 생길까요?',  '돈이 없으면 물건을 살 수 없어요. 그래서 불편해질 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 4, '돈을 쓰기 전에 해야 할 일은?',    '먼저 계획을 세우고 돈을 써야 해요. 생각하고 쓰면 돈을 아낄 수 있어요.', NOW(), NOW()),
-- [4월 퀴즈] 3월 학습 복습
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 1, '물건을 살 때 먼저 해야 할 것은?',  '꼭 필요한 것을 먼저 사야 해요. 그래야 돈을 아낄 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 2, '충동구매를 하면 어떻게 될까요?',   '생각 없이 사면 나중에 후회해요. 돈도 금방 없어질 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 3, '돈을 쓰기 전에 해야 할 일은?',    '먼저 계획을 세우고 돈을 써야 해요. 계획하면 돈을 잘 쓸 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 4, '가계부를 쓰는 이유는 무엇인가요?', '가계부를 쓰면 어디에 돈을 썼는지 알 수 있어요. 다음에 더 잘 쓸 수 있어요.', NOW(), NOW()),
-- [5월 퀴즈] 4월 학습 복습
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 1, '다음 중 절대 알려주면 안 되는 것은?',         '카드번호는 매우 중요한 정보예요. 알려주면 다른 사람이 돈을 쓸 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 2, '모르는 사람이 메시지로 돈을 보내달라고 하면 어떻게 해야 할까요?', '모르는 사람의 메시지는 사기일 수 있어요. 돈은 절대 바로 보내면 안 돼요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 3, '전화로 "돈 보내세요"라고 하면 어떻게 해야 할까요?', '돈을 요구하는 전화는 사기일 수 있어요. 전화를 끊고 다시 확인해야 안전해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 4, '이상한 상황이 생기면 어떻게 해야 할까요?',     '혼자 판단하면 실수할 수 있어요. 꼭 믿을 수 있는 어른에게 물어보세요.', NOW(), NOW()),
-- [6월 퀴즈] 5월 학습 복습
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 1, '카톡으로 "나야, 돈 보내줘"라고 하면 어떻게 해야 할까요?', '카톡 메시지는 다른 사람이 보낸 것일 수도 있어요. 꼭 전화해서 진짜인지 확인해야 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 2, '모르는 문자에 있는 링크는 어떻게 해야 할까요?', '모르는 링크는 위험할 수 있어요. 누르면 휴대폰이나 돈에 피해가 생길 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 3, '"쉽게 돈 빌려드립니다"라는 말은 어떻게 해야 할까요?', '쉽게 돈을 빌려준다는 말은 사기일 수 있어요. 바로 믿지 말고 꼭 확인해야 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 4, '이상한 상황이 생기면 어떻게 해야 할까요?',     '이상한 상황은 혼자 해결하면 위험할 수 있어요. 믿을 수 있는 어른에게 바로 말해야 해요.', NOW(), NOW());


-- ============================================================
-- 9. quiz_choices (20문항 × 4보기 = 80개)
--    question_id : quiz_questions 서브쿼리
--                  (episode_key + question_number 조합으로 참조)
-- ============================================================
INSERT INTO quiz_choices (id, question_id, choice_text, is_correct, created_at, updated_at) VALUES
-- [2월Q1] 돈은 무엇에 사용하나요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '친구와 놀 때',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '물건을 살 때',     TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '잠을 잘 때',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '운동할 때',        FALSE, NOW(), NOW()),
-- [2월Q2] 왜 돈이 필요할까요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '게임을 하기 위해', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '물건을 사기 위해', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '잠을 자기 위해',   FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '노래를 부르기 위해', FALSE, NOW(), NOW()),
-- [2월Q3] 옛날에는 돈 대신 무엇을 했나요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '게임을 했다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '물건을 버렸다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '물건을 서로 바꿨다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '돈을 숨겼다',        FALSE, NOW(), NOW()),
-- [2월Q4] 돈이 있으면 좋은 점은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '물건을 쉽게 살 수 있다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '물건을 못 산다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '친구가 없어진다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '더 불편해진다',        FALSE, NOW(), NOW()),
-- [3월Q1] 돈을 사용할 때 어떻게 해야 할까요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '마음대로 다 쓴다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '돈보다 많이 쓴다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '정해진 돈 안에서 쓴다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '친구 돈을 쓴다',          FALSE, NOW(), NOW()),
-- [3월Q2] 돈이 부족할 때는 어떻게 해야 할까요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '모두 다 산다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '아무것도 안 한다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '하나만 선택한다',  TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '친구에게 맡긴다',  FALSE, NOW(), NOW()),
-- [3월Q3] 돈이 없으면 어떤 일이 생길까요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '더 많은 것을 산다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '원하는 것을 못 산다', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '돈이 늘어난다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '더 편해진다',       FALSE, NOW(), NOW()),
-- [3월Q4] 돈을 쓰기 전에 해야 할 일은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '바로 쓴다',            FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '아무 생각 없이 산다',  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '먼저 계획한다',        TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '친구 따라 산다',       FALSE, NOW(), NOW()),
-- [4월Q1] 물건을 살 때 먼저 해야 할 것은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '사고 싶은 것을 먼저 산다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '친구가 사는 것을 따라 산다',  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '필요한 것을 먼저 생각한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '아무거나 고른다',            FALSE, NOW(), NOW()),
-- [4월Q2] 충동구매를 하면 어떻게 될까요?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '돈이 더 많아진다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '후회할 수 있다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '돈이 늘어난다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '더 편해진다',      FALSE, NOW(), NOW()),
-- [4월Q3] 돈을 쓰기 전에 해야 할 일은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '바로 사용한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '계획을 세운다',      TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '친구에게 맡긴다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '아무 생각 없이 쓴다', FALSE, NOW(), NOW()),
-- [4월Q4] 가계부를 쓰는 이유는?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '돈을 숨기기 위해',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '돈을 더 쓰기 위해',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '내가 쓴 돈을 확인하기 위해', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '친구에게 보여주기 위해',  FALSE, NOW(), NOW()),
-- [5월Q1] 절대 알려주면 안 되는 것은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '내 이름',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '내 취미',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '카드번호',      TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '좋아하는 음식', FALSE, NOW(), NOW()),
-- [5월Q2] 모르는 사람이 메시지로 돈을 보내달라고 하면?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '친구에게 자랑한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '의심하고 보내지 않는다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '아무 생각 없이 따른다',  FALSE, NOW(), NOW()),
-- [5월Q3] 전화로 "돈 보내세요"라고 하면?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '전화를 끊고 확인한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '화를 낸다',              FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '그냥 무시하고 잔다',     FALSE, NOW(), NOW()),
-- [5월Q4] 이상한 상황이 생기면?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '혼자 결정한다',           FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '그냥 믿는다',             FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '가족이나 어른에게 물어본다', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '바로 돈을 보낸다',        FALSE, NOW(), NOW()),
-- [6월Q1] 카톡으로 "나야, 돈 보내줘"라고 하면?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '친구에게 자랑한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '전화로 확인한다',         TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '아무 생각 없이 따른다',  FALSE, NOW(), NOW()),
-- [6월Q2] 모르는 문자에 있는 링크는?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '바로 누른다',                  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '친구에게 대신 눌러달라고 한다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '절대 누르지 않는다',           TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '여러 번 눌러본다',             FALSE, NOW(), NOW()),
-- [6월Q3] "쉽게 돈 빌려드립니다"라는 말은?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '바로 돈을 빌린다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '믿고 신청한다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '의심하고 확인한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '아무 생각 없이 따른다', FALSE, NOW(), NOW()),
-- [6월Q4] 이상한 상황이 생기면?
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '혼자 해결한다',              FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '그냥 믿는다',                FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '부모님이나 어른에게 말한다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '바로 돈을 보낸다',           FALSE, NOW(), NOW());

-- ============================================================
-- 10. 세미나 에피소드 (1월~6월, episode_week=4)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(),'-','')), 'episode-1m-4w-seminar', 1, 4, '돈이 무엇인지 알아보기',                 'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), 'episode-2m-4w-seminar', 2, 4, '돈을 어떻게 써야 할까?',                 'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), 'episode-3m-4w-seminar', 3, 4, '돈을 잘 쓰는 방법',                      'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), 'episode-4m-4w-seminar', 4, 4, '금융사기 예방',                          'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), 'episode-5m-4w-seminar', 5, 4, '사기 상황에서 안전하게 행동하기',         'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), 'episode-6m-4w-seminar', 6, 4, '내 정보와 돈 지키기',                    'SEMINAR', NOW(), NOW());

-- ============================================================
-- 11. seminars
-- ============================================================
INSERT INTO seminars (episode_id, seminar_title, summary, created_at, updated_at) VALUES
((SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), '1월 학습 (돈이 무엇인지 알아보기)',             NULL, NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), '2월 학습 (돈을 어떻게 써야 할까?)',             NULL, NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), '3월 학습 (돈을 잘 쓰는 방법)',                  NULL, NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), '4월 학습 (금융사기 예방)',                      NULL, NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), '5월 학습 (사기 상황에서 안전하게 행동하기)',     NULL, NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), '6월 학습 (내 정보와 돈 지키기)',                NULL, NOW(), NOW());

-- ============================================================
-- 12. seminar_sections (6개월 × 4섹션 = 24개)
-- ============================================================
SET @ss_1_1=UUID(), @ss_1_2=UUID(), @ss_1_3=UUID(), @ss_1_4=UUID();
SET @ss_2_1=UUID(), @ss_2_2=UUID(), @ss_2_3=UUID(), @ss_2_4=UUID();
SET @ss_3_1=UUID(), @ss_3_2=UUID(), @ss_3_3=UUID(), @ss_3_4=UUID();
SET @ss_4_1=UUID(), @ss_4_2=UUID(), @ss_4_3=UUID(), @ss_4_4=UUID();
SET @ss_5_1=UUID(), @ss_5_2=UUID(), @ss_5_3=UUID(), @ss_5_4=UUID();
SET @ss_6_1=UUID(), @ss_6_2=UUID(), @ss_6_3=UUID(), @ss_6_4=UUID();

INSERT INTO seminar_sections (id, episode_id, display_order, title, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(@ss_1_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 1, '돈은 무엇일까?',              NOW(), NOW()),
(UNHEX(REPLACE(@ss_1_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 2, '왜 돈이 필요할까?',           NOW(), NOW()),
(UNHEX(REPLACE(@ss_1_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 3, '돈이 없을 때는 어땠을까?',    NOW(), NOW()),
(UNHEX(REPLACE(@ss_1_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 4, '돈이 있으면 좋은 점',         NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(@ss_2_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 1, '돈은 정해서 써야 해요',       NOW(), NOW()),
(UNHEX(REPLACE(@ss_2_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 2, '여러 가지 중에서 고르기',     NOW(), NOW()),
(UNHEX(REPLACE(@ss_2_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 3, '돈이 부족하면 생기는 일',     NOW(), NOW()),
(UNHEX(REPLACE(@ss_2_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 4, '계획하고 쓰기',               NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(@ss_3_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 1, '사고 싶은 것 vs 필요한 것',   NOW(), NOW()),
(UNHEX(REPLACE(@ss_3_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 2, '충동구매 하지 않기',          NOW(), NOW()),
(UNHEX(REPLACE(@ss_3_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 3, '돈 쓰기 전에 계획하기',       NOW(), NOW()),
(UNHEX(REPLACE(@ss_3_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 4, '가계부로 확인하기',           NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(@ss_4_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 1, '개인정보는 절대 주면 안 돼요', NOW(), NOW()),
(UNHEX(REPLACE(@ss_4_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 2, '돈을 빌려달라는 메시지 조심', NOW(), NOW()),
(UNHEX(REPLACE(@ss_4_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 3, '전화로 돈 요구하면 의심하기', NOW(), NOW()),
(UNHEX(REPLACE(@ss_4_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 4, '이상하면 바로 확인하기',      NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(@ss_5_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 1, '가족·지인 사칭 메시지 조심',  NOW(), NOW()),
(UNHEX(REPLACE(@ss_5_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 2, '문자 링크 절대 누르지 않기',  NOW(), NOW()),
(UNHEX(REPLACE(@ss_5_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 3, '돈 빌릴 때는 꼭 확인하기',    NOW(), NOW()),
(UNHEX(REPLACE(@ss_5_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 4, '이상하면 바로 도움 요청',     NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(@ss_6_1,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 1, '내 신분증은 절대 빌려주지 않기', NOW(), NOW()),
(UNHEX(REPLACE(@ss_6_2,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 2, '통장과 비밀번호는 비밀',         NOW(), NOW()),
(UNHEX(REPLACE(@ss_6_3,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 3, '쉽게 돈 벌 수 있다는 말은 위험', NOW(), NOW()),
(UNHEX(REPLACE(@ss_6_4,'-','')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 4, '의심되면 바로 행동하기',         NOW(), NOW());

-- ============================================================
-- 13. seminar_slide_points (섹션당 1개 = 24개)
-- ============================================================
SET @sp_1_1=UUID(), @sp_1_2=UUID(), @sp_1_3=UUID(), @sp_1_4=UUID();
SET @sp_2_1=UUID(), @sp_2_2=UUID(), @sp_2_3=UUID(), @sp_2_4=UUID();
SET @sp_3_1=UUID(), @sp_3_2=UUID(), @sp_3_3=UUID(), @sp_3_4=UUID();
SET @sp_4_1=UUID(), @sp_4_2=UUID(), @sp_4_3=UUID(), @sp_4_4=UUID();
SET @sp_5_1=UUID(), @sp_5_2=UUID(), @sp_5_3=UUID(), @sp_5_4=UUID();
SET @sp_6_1=UUID(), @sp_6_2=UUID(), @sp_6_3=UUID(), @sp_6_4=UUID();

INSERT INTO seminar_slide_points (id, section_id, display_order, header, description, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(@sp_1_1,'-','')), UNHEX(REPLACE(@ss_1_1,'-','')), 1, '돈은 물건을 살 때 쓰는 것',            NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_1_2,'-','')), UNHEX(REPLACE(@ss_1_2,'-','')), 1, '필요한 물건을 사기 위해 필요해요',     NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_1_3,'-','')), UNHEX(REPLACE(@ss_1_3,'-','')), 1, '옛날에는 물건을 서로 바꿨어요',        NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_1_4,'-','')), UNHEX(REPLACE(@ss_1_4,'-','')), 1, '물건을 쉽게 살 수 있어요',             NULL, NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(@sp_2_1,'-','')), UNHEX(REPLACE(@ss_2_1,'-','')), 1, '돈은 마음대로 다 쓰면 안 돼요',       NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_2_2,'-','')), UNHEX(REPLACE(@ss_2_2,'-','')), 1, '돈이 부족하면 하나만 선택해요',        NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_2_3,'-','')), UNHEX(REPLACE(@ss_2_3,'-','')), 1, '돈이 없으면 원하는 것을 못 사요',      NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_2_4,'-','')), UNHEX(REPLACE(@ss_2_4,'-','')), 1, '먼저 생각하고 돈을 써요',              NULL, NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(@sp_3_1,'-','')), UNHEX(REPLACE(@ss_3_1,'-','')), 1, '꼭 필요한 것부터 사요',                NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_3_2,'-','')), UNHEX(REPLACE(@ss_3_2,'-','')), 1, '갑자기 사고 싶어도 참아요',            NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_3_3,'-','')), UNHEX(REPLACE(@ss_3_3,'-','')), 1, '먼저 계획을 세워요',                   NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_3_4,'-','')), UNHEX(REPLACE(@ss_3_4,'-','')), 1, '내가 쓴 돈을 기록해요',                NULL, NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(@sp_4_1,'-','')), UNHEX(REPLACE(@ss_4_1,'-','')), 1, '내 정보는 나만 사용해요',              NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_4_2,'-','')), UNHEX(REPLACE(@ss_4_2,'-','')), 1, 'SNS 메시지는 믿으면 안 돼요',          NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_4_3,'-','')), UNHEX(REPLACE(@ss_4_3,'-','')), 1, '은행, 경찰은 돈을 요구하지 않아요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_4_4,'-','')), UNHEX(REPLACE(@ss_4_4,'-','')), 1, '혼자 결정하지 말아요',                 NULL, NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(@sp_5_1,'-','')), UNHEX(REPLACE(@ss_5_1,'-','')), 1, '카톡으로 돈 요구하면 의심해요',        NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_5_2,'-','')), UNHEX(REPLACE(@ss_5_2,'-','')), 1, '이상한 링크는 위험해요',               NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_5_3,'-','')), UNHEX(REPLACE(@ss_5_3,'-','')), 1, '쉽게 빌려주는 돈은 위험해요',          NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_5_4,'-','')), UNHEX(REPLACE(@ss_5_4,'-','')), 1, '혼자 해결하지 않아요',                 NULL, NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(@sp_6_1,'-','')), UNHEX(REPLACE(@ss_6_1,'-','')), 1, '주민등록증은 매우 중요한 정보예요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_6_2,'-','')), UNHEX(REPLACE(@ss_6_2,'-','')), 1, '통장은 나만 사용하는 것',              NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_6_3,'-','')), UNHEX(REPLACE(@ss_6_3,'-','')), 1, '"돈 쉽게 벌게 해줄게"는 의심하기',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(@sp_6_4,'-','')), UNHEX(REPLACE(@ss_6_4,'-','')), 1, '혼자 판단하지 않기',                   NULL, NOW(), NOW());

-- ============================================================
-- 14. seminar_slide_items (슬라이드 포인트당 3개 = 72개)
-- ============================================================
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
-- [1월 S1] 돈은 무엇일까?
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_1,'-','')), 1, '돈으로 물건을 살 수 있어요',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_1,'-','')), 2, '돈이 없으면 물건을 사기 어려워요',        NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_1,'-','')), 3, '우리는 매일 돈을 사용해요',               NOW(), NOW()),
-- [1월 S2] 왜 돈이 필요할까?
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_2,'-','')), 1, '음식, 옷, 물건을 살 수 있어요',           NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_2,'-','')), 2, '필요한 것을 쉽게 구할 수 있어요',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_2,'-','')), 3, '돈이 있으면 생활이 편해져요',             NOW(), NOW()),
-- [1월 S3] 돈이 없을 때는 어땠을까?
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_3,'-','')), 1, '물건과 물건을 바꿨어요',                  NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_3,'-','')), 2, '내가 원하는 것을 못 구할 수도 있어요',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_3,'-','')), 3, '그래서 불편했어요',                       NOW(), NOW()),
-- [1월 S4] 돈이 있으면 좋은 점
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_4,'-','')), 1, '원하는 물건을 바로 살 수 있어요',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_4,'-','')), 2, '물건을 찾기 쉬워요',                      NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_1_4,'-','')), 3, '생활이 더 편해져요',                      NOW(), NOW()),
-- [2월 S1] 돈은 정해서 써야 해요
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_1,'-','')), 1, '내가 가진 돈이 있어요',                   NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_1,'-','')), 2, '돈보다 많이 쓰면 안 돼요',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_1,'-','')), 3, '돈 안에서 써야 해요',                     NOW(), NOW()),
-- [2월 S2] 여러 가지 중에서 고르기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_2,'-','')), 1, '영화, 게임, 음식 중 고르기',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_2,'-','')), 2, '다 하고 싶어도 하나만 선택',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_2,'-','')), 3, '돈에 맞게 고르기',                        NOW(), NOW()),
-- [2월 S3] 돈이 부족하면 생기는 일
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_3,'-','')), 1, '음식이나 물건을 못 살 수 있어요',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_3,'-','')), 2, '친구와 놀기 어려울 수 있어요',             NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_3,'-','')), 3, '불편해져요',                              NOW(), NOW()),
-- [2월 S4] 계획하고 쓰기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_4,'-','')), 1, '무엇을 살지 먼저 생각',                   NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_4,'-','')), 2, '필요한 것부터 사기',                      NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_2_4,'-','')), 3, '돈을 아껴 쓰기',                          NOW(), NOW()),
-- [3월 S1] 사고 싶은 것 vs 필요한 것
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_1,'-','')), 1, '먹을 것, 생활용품 → 필요',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_1,'-','')), 2, '장난감, 취미 물건 → 나중에',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_1,'-','')), 3, '필요한 것 먼저 사기',                     NOW(), NOW()),
-- [3월 S2] 충동구매 하지 않기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_2,'-','')), 1, '생각 없이 사면 후회해요',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_2,'-','')), 2, '돈이 금방 없어져요',                      NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_2,'-','')), 3, '한 번 더 생각하고 사요',                  NOW(), NOW()),
-- [3월 S3] 돈 쓰기 전에 계획하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_3,'-','')), 1, '얼마 쓸지 정하기',                        NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_3,'-','')), 2, '음식, 교통, 물건 나누기',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_3,'-','')), 3, '계획 안에서 쓰기',                        NOW(), NOW()),
-- [3월 S4] 가계부로 확인하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_4,'-','')), 1, '언제, 무엇을 샀는지 쓰기',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_4,'-','')), 2, '남은 돈 확인하기',                        NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_3_4,'-','')), 3, '다음에 더 잘 쓰기',                       NOW(), NOW()),
-- [4월 S1] 개인정보는 절대 주면 안 돼요
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_1,'-','')), 1, '주민등록번호, 카드번호는 비밀',            NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_1,'-','')), 2, '친구라도 알려주면 안 돼요',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_1,'-','')), 3, '다른 사람이 쓰면 돈이 사라질 수 있어요',  NOW(), NOW()),
-- [4월 S2] 돈을 빌려달라는 메시지 조심
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_2,'-','')), 1, '모르는 사람이 돈을 요구함',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_2,'-','')), 2, '급하게 돈 보내라고 함',                    NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_2,'-','')), 3, '대부분 사기일 수 있어요',                  NOW(), NOW()),
-- [4월 S3] 전화로 돈 요구하면 의심하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_3,'-','')), 1, '"돈 보내세요" → 사기 가능성',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_3,'-','')), 2, '"계좌 확인해요" → 의심하기',               NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_3,'-','')), 3, '전화를 끊고 확인하기',                     NOW(), NOW()),
-- [4월 S4] 이상하면 바로 확인하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_4,'-','')), 1, '가족, 선생님에게 물어보기',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_4,'-','')), 2, '은행이나 경찰에 확인하기',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_4_4,'-','')), 3, '바로 행동하지 않기',                       NOW(), NOW()),
-- [5월 S1] 가족·지인 사칭 메시지 조심
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_1,'-','')), 1, '"나야, 돈 보내줘" → 바로 믿지 않기',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_1,'-','')), 2, '진짜인지 전화로 확인하기',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_1,'-','')), 3, '급하게 보내라고 하면 더 의심하기',         NOW(), NOW()),
-- [5월 S2] 문자 링크 절대 누르지 않기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_2,'-','')), 1, '택배, 이벤트 문자 조심',                   NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_2,'-','')), 2, '링크 누르면 돈이 빠질 수 있어요',          NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_2,'-','')), 3, '모르면 절대 클릭하지 않기',                NOW(), NOW()),
-- [5월 S3] 돈 빌릴 때는 꼭 확인하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_3,'-','')), 1, '"바로 돈 빌려줌" → 의심하기',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_3,'-','')), 2, '이자가 매우 높을 수 있음',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_3,'-','')), 3, '나중에 더 많은 돈을 갚아야 함',            NOW(), NOW()),
-- [5월 S4] 이상하면 바로 도움 요청
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_4,'-','')), 1, '부모님, 선생님에게 말하기',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_4,'-','')), 2, '경찰(112), 금융기관에 문의',               NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_5_4,'-','')), 3, '빠르게 행동하면 피해 줄일 수 있음',        NOW(), NOW()),
-- [6월 S1] 내 신분증은 절대 빌려주지 않기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_1,'-','')), 1, '다른 사람이 카드 만들 수 있음',            NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_1,'-','')), 2, '내 이름으로 돈을 쓸 수 있음',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_1,'-','')), 3, '범죄에 사용될 수 있음',                    NOW(), NOW()),
-- [6월 S2] 통장과 비밀번호는 비밀
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_2,'-','')), 1, '통장 빌려주면 범죄에 사용됨',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_2,'-','')), 2, '비밀번호 알려주면 돈을 가져갈 수 있음',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_2,'-','')), 3, '절대 다른 사람에게 주지 않기',             NOW(), NOW()),
-- [6월 S3] 쉽게 돈 벌 수 있다는 말은 위험
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_3,'-','')), 1, '통장 빌려주면 돈 준다고 함',               NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_3,'-','')), 2, '대부분 사기일 가능성 높음',                NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_3,'-','')), 3, '나도 피해자가 될 수 있음',                 NOW(), NOW()),
-- [6월 S4] 의심되면 바로 행동하기
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_4,'-','')), 1, '가족, 어른에게 말하기',                    NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_4,'-','')), 2, '경찰(112), 금융기관 연락',                 NOW(), NOW()),
(UNHEX(REPLACE(UUID(),'-','')), UNHEX(REPLACE(@sp_6_4,'-','')), 3, '전화를 끊고 확인하기',                     NOW(), NOW());
