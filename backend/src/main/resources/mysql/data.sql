-- ============================================================
-- 노트북 마련 대작전 — 에피소드 데이터 INSERT
-- MySQL 전용 (BINARY(16) UUID)
--
-- [UUID 전략]
--   PK  : UNHEX(REPLACE(UUID(), '-', ''))  → BINARY(16)
--   FK  : 자연키(episode_key, scene_key, option_label) 서브쿼리로 참조
--         → 하드코딩 UUID 없음, 실행 순서만 지키면 됨
--
-- [인코딩]
--   UTF-8 (utf8mb4) — SET NAMES utf8mb4 선두 실행
-- ============================================================

SET NAMES utf8mb4;


-- ============================================================
-- 1. episodes (18개 — 6개월 × 3주)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-1w-earphone',   1, 1, '이어폰 분실',          'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-2w-birthday',   1, 2, '엄마 생일 선물',       'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-3w-smishing',   1, 3, '스미싱 문자',          'STORY', NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-1w-delivery',   2, 1, '배달 음식 충동 소비',  'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-2w-party',      2, 2, '회식 후 2차',          'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-3w-romance',    2, 3, '로맨스 스캠',          'STORY', NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-1w-watch',      3, 1, '스마트워치 충동 구매', 'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-2w-ott',        3, 2, 'OTT 자동 결제',        'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-3w-acquaint',   3, 3, '지인 돈 요청',         'STORY', NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-1w-wedding',    4, 1, '결혼식 옷 구매',       'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-2w-concert',    4, 2, '콘서트 티켓 충동 구매','STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-3w-voicephish', 4, 3, '기관 사칭 보이스피싱', 'STORY', NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-1w-doll',       5, 1, '인형 뽑기 충동 소비',  'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-2w-parents',    5, 2, '어버이날 선물 고민',   'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-3w-invest',     5, 3, '투자 사기',            'STORY', NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-1w-clothes',    6, 1, '여름 옷 쇼핑',         'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-2w-100days',    6, 2, '100일 기념 선물',      'STORY', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-3w-messenger',  6, 3, '메신저 피싱',          'STORY', NOW(), NOW());


-- ============================================================
-- 2. episode_assets (씬 3개 × 18 에피소드 = 54개)
--    episode_id : episodes.episode_key 서브쿼리
-- ============================================================
INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, bgm_key, created_at, updated_at) VALUES
-- 1월 1주 (이어폰 분실)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'scene-1', 1, 'bg-room-morning',     'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'scene-2', 2, 'bg-bus-inside',        'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'scene-3', 3, 'bg-room-morning',      'bgm-think',  NOW(), NOW()),
-- 1월 2주 (엄마 생일 선물)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-2w-birthday'),  'scene-1', 1, 'bg-office-desk',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-2w-birthday'),  'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-2w-birthday'),  'scene-3', 3, 'bg-phone-screen',      'bgm-think',  NOW(), NOW()),
-- 1월 3주 (스미싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'scene-1', 1, 'bg-bus-inside',        'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'scene-2', 2, 'bg-office-desk',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'scene-3', 3, 'bg-office-desk',       'bgm-tense',  NOW(), NOW()),
-- 2월 1주 (배달 음식)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'scene-1', 1, 'bg-home-kitchen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'scene-3', 3, 'bg-home-kitchen',      'bgm-think',  NOW(), NOW()),
-- 2월 2주 (회식 후 2차)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-2w-party'),     'scene-1', 1, 'bg-restaurant-front',  'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-2w-party'),     'scene-2', 2, 'bg-street-night',      'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-2w-party'),     'scene-3', 3, 'bg-street-night',      'bgm-think',  NOW(), NOW()),
-- 2월 3주 (로맨스 스캠)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'scene-3', 3, 'bg-phone-screen',      'bgm-tense',  NOW(), NOW()),
-- 3월 1주 (스마트워치)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'scene-1', 1, 'bg-office-elevator',   'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'scene-2', 2, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'scene-3', 3, 'bg-home-living',       'bgm-think',  NOW(), NOW()),
-- 3월 2주 (OTT)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-2w-ott'),       'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-2w-ott'),       'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-2w-ott'),       'scene-3', 3, 'bg-home-living',       'bgm-think',  NOW(), NOW()),
-- 3월 3주 (지인 돈 요청)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'scene-3', 3, 'bg-home-living',       'bgm-tense',  NOW(), NOW()),
-- 4월 1주 (결혼식 옷)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'scene-1', 1, 'bg-home-room',         'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'scene-2', 2, 'bg-clothing-store',    'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'scene-3', 3, 'bg-clothing-store',    'bgm-think',  NOW(), NOW()),
-- 4월 2주 (콘서트)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-2w-concert'),   'scene-1', 1, 'bg-home-living',       'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-2w-concert'),   'scene-2', 2, 'bg-phone-screen',      'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-2w-concert'),   'scene-3', 3, 'bg-home-living',       'bgm-think',  NOW(), NOW()),
-- 4월 3주 (보이스피싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'scene-2', 2, 'bg-phone-call',        'bgm-tense',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'scene-3', 3, 'bg-phone-call',        'bgm-tense',  NOW(), NOW()),
-- 5월 1주 (인형 뽑기)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'scene-1', 1, 'bg-arcade-front',      'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'scene-2', 2, 'bg-arcade-inside',     'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'scene-3', 3, 'bg-arcade-inside',     'bgm-think',  NOW(), NOW()),
-- 5월 2주 (어버이날)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-2w-parents'),   'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-2w-parents'),   'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-2w-parents'),   'scene-3', 3, 'bg-phone-screen',      'bgm-think',  NOW(), NOW()),
-- 5월 3주 (투자 사기)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'scene-3', 3, 'bg-home-living',       'bgm-tense',  NOW(), NOW()),
-- 6월 1주 (여름 옷)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'scene-1', 1, 'bg-clothing-store',    'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'scene-2', 2, 'bg-clothing-mirror',   'bgm-lively', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'scene-3', 3, 'bg-clothing-mirror',   'bgm-think',  NOW(), NOW()),
-- 6월 2주 (100일)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-2w-100days'),   'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-2w-100days'),   'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-2w-100days'),   'scene-3', 3, 'bg-phone-screen',      'bgm-think',  NOW(), NOW()),
-- 6월 3주 (메신저 피싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'scene-1', 1, 'bg-home-living',       'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'scene-2', 2, 'bg-phone-screen',      'bgm-daily',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'scene-3', 3, 'bg-phone-screen',      'bgm-tense',  NOW(), NOW());


-- ============================================================
-- 3. dialogues
--    episode_asset_id : (episode_key, scene_key) 복합 서브쿼리
-- ============================================================
INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES

-- [1월 1주] 이어폰 분실 —————————————————————————
-- 씬1: 집 방 (아침)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-1'), 1, 'ME', '어… 버즈가 안 보이네.', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-1'), 2, 'ME', '어제 지하철에 사람이 많았는데 그때 잃어버린 것 같은데...', 'char-me', 'sad', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-1'), 3, 'ME', '출퇴근할 때 음악 듣는 거 좋았는데 조금 아쉽다.', 'char-me', 'sad', NULL, NOW(), NOW()),
-- 씬2: 버스 안
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-2'), 1, 'ME', '새로운 버즈가 나왔네.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-2'), 2, 'ME', '디자인도 예쁘고 기능도 좋아 보이는데,', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-2'), 3, 'ME', '가격이 20만 원이다.', 'char-me', 'surprised', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-3'), 1, 'ME', '어, 줄 이어폰도 아직 있다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-3'), 2, 'ME', '당장 음악 듣는 데는 문제 없는데...', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone' AND ea.scene_key='scene-3'), 3, 'ME', '지금 새로 사야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [1월 2주] 엄마 생일 선물 —————————————————————————
-- 씬1: 회사
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-1'), 1, 'ME', '이번 주가 엄마 생일이네.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-1'), 2, 'ME', '첫 월급을 받았으니 선물을 하고 싶은데,', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-1'), 3, 'ME', '무엇을 사 드리면 좋을까?', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬2: 케이크 검색
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-2'), 1, 'ME', '호텔 케이크가 좋을 것 같다.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-2'), 2, 'ME', '모양도 예쁘고 화려하네.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-2'), 3, 'ME', '근데 가격이 15만 원?!', 'char-me', 'surprised', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-3'), 1, 'ME', '동네 빵집 케이크도 있네.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-3'), 2, 'ME', '이건 5만 원이다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday' AND ea.scene_key='scene-3'), 3, 'ME', '어떤 케이크를 사야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [1월 3주] 스미싱 문자 —————————————————————————
-- 씬1: 출근길 버스
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-1'), 1, 'ME', '어? 국세청 환급금 문자가 왔네.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-1'), 2, 'ME', '나라에서 나한테 돈을 다시 돌려준다고? 15만 원이나!', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-1'), 3, 'ME', '링크를 눌러 확인하라고..?', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬2: 회사 자리
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-2'), 1, 'ME', '돈을 빨리 받고 싶은데.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-2'), 2, 'ME', '하지만 주소가 조금 이상하네.', 'char-me', 'suspicious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-2'), 3, 'ME', '요즘 문자 사기가 많다던데.', 'char-me', 'worried', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-3'), 1, 'ME', '확인만 해 볼까?', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-3'), 2, 'ME', '아니면 그냥 삭제할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 해야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [2월 1주] 배달 음식 —————————————————————————
-- 씬1: 집 부엌
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-1'), 1, 'ME', '오늘 일이 많아서 정말 피곤하다.', 'char-me', 'tired', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-1'), 2, 'ME', '냉장고에 어제 먹다 남은 불고기가 있다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-1'), 3, 'ME', '데워 먹으면 저녁 해결할 수 있다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-1'), 4, 'ME', '음.. 근데 오늘 하루종일 치킨이 너무 먹고 싶었는데…', 'char-me', 'tempted', NULL, NOW(), NOW()),
-- 씬2: 배달 앱
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-2'), 1, 'ME', '치킨 할인 이벤트라고 한다.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-2'), 2, 'ME', '노릇노릇한 치킨 사진을 보니까 너무 맛있어 보인다.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-2'), 3, 'ME', '가격이 2만 원이다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-3'), 1, 'ME', '집에 음식이 이미 있는데 어떻게 하지?', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-3'), 2, 'ME', '치킨이 더 맛있을 것 같긴 한데.. 엄마가 챙겨주신 불고기 먼저 먹어야 되나.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery' AND ea.scene_key='scene-3'), 3, 'ME', '음… 어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [2월 2주] 회식 후 2차 —————————————————————————
-- 씬1: 고깃집 앞
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-1'), 1, 'ME', '오늘 회식 너무 좋았다! 음식도 많이 먹고, 너무 재미있었어.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-1'), 2, 'FRIEND', '오늘 회식 너무 즐겁네요! 다른 술집 가서 더 마시고 갈까요?', 'char-coworker', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-1'), 3, 'FRIEND', '근처에 아는 곳 있어요! OO씨도 같이 갈거죠?', 'char-coworker', 'happy', NULL, NOW(), NOW()),
-- 씬2: 길 위
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-2'), 1, 'ME', '2차 가면 돈을 더 써야 되는데..', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-2'), 2, 'ME', '그리고 시간이 너무 늦어서 지금 집에 안 가면 택시 타고 가야 해.', 'char-me', 'worried', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-3'), 1, 'FRIEND', 'OO씨? 같이 갈 거예요?', 'char-coworker', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-3'), 2, 'ME', '재미있어서 더 놀고 싶지만, 택시 타면 택시비가 많이 나올텐데..', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [2월 3주] 로맨스 스캠 —————————————————————————
-- 씬1: SNS 메시지
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-1'), 1, 'NPC', '프로필을 보고 인사했어요.', 'char-mike', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-1'), 2, 'NPC', '당신은 따뜻한 사람 같아요.', 'char-mike', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-1'), 3, 'ME', '응? 누구지? 처음 보는 사람인데 되게 친절하다.', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬2: 대화 진행
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-2'), 1, 'NPC', '당신을 위해 선물을 준비했어요.', 'char-mike', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-2'), 2, 'NPC', '시계와 향수를 보냈어요. 당신에게 잘 어울릴 것 같아요.', 'char-mike', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-2'), 3, 'ME', '누군데 나한테 선물을 보냈다는거지..?', 'char-me', 'confused', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-3'), 1, 'NPC', '선물이 한국에 도착했어요. 통관비 30만 원만 보내 주세요.', 'char-mike', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-3'), 2, 'ME', '통관비를 30만원이나 달라고?', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance' AND ea.scene_key='scene-3'), 3, 'ME', '이 돈을 보내야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [3월 1주] 스마트워치 —————————————————————————
-- 씬1: 회사 엘리베이터
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-1'), 1, 'FRIEND', '이거 갤럭시 워치야. 오늘 샀는데 생각보다 좋더라.', 'char-coworker', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-1'), 2, 'ME', '와, 디자인이 멋있다. 가격이 얼마야?', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-1'), 3, 'FRIEND', '30만 원 정도야.', 'char-coworker', 'neutral', NULL, NOW(), NOW()),
-- 씬2: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-2'), 1, 'ME', '화면도 크고 기능도 많네.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-2'), 2, 'ME', '운동 기록도 되고 알림도 바로 오고.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-2'), 3, 'ME', '근데 가격이 30만 원이다.', 'char-me', 'worried', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-3'), 1, 'ME', '친구도 샀으니까 나도 사고 싶은데.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-3'), 2, 'ME', '하지만 노트북도 사야 하는데….', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [3월 2주] OTT —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-1'), 1, 'ME', 'OTT 무료 체험이 끝났다고?', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-1'), 2, 'ME', '내일부터 15,000원이 결제되네.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-1'), 3, 'ME', '이 서비스 언제 가입했지?', 'char-me', 'confused', NULL, NOW(), NOW()),
-- 씬2: OTT 앱
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-2'), 1, 'ME', '영화와 드라마가 많이 있는데.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-2'), 2, 'ME', '하지만 최근에는 거의 보지 않았네.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-2'), 3, 'ME', '몇 주 전에 한 번 본 게 전부야.', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-3'), 1, 'ME', '한 달에 만오천 원이다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-3'), 2, 'ME', '1년이면 꽤 큰 돈이네.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott' AND ea.scene_key='scene-3'), 3, 'ME', '해지할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [3월 3주] 지인 돈 요청 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-1'), 1, 'FRIEND', '야, 오랜만이다. 잘 지내?', 'char-acquaint', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-1'), 2, 'ME', '어, 잘 지내.', 'char-me', 'neutral', NULL, NOW(), NOW()),
-- 씬2: 돈 요청
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-2'), 1, 'FRIEND', '사실 부탁이 있다.', 'char-acquaint', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-2'), 2, 'FRIEND', '10만 원만 빌려 줄 수 있어? 내일 바로 갚을게.', 'char-acquaint', 'neutral', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-3'), 1, 'ME', '갑자기 돈 빌려달라고?', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-3'), 2, 'ME', '요즘 연락도 거의 없었는데.', 'char-me', 'suspicious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [4월 1주] 결혼식 옷 —————————————————————————
-- 씬1: 집 방
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-1'), 1, 'ME', '이번 주말에 사촌 결혼식이다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-1'), 2, 'ME', '오랜만에 친척들도 보겠네.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-1'), 3, 'ME', '깔끔하게 입고 가야겠다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
-- 씬2: 옷가게
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-2'), 1, 'ME', '이 옷 정말 멋있다!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-2'), 2, 'ME', '헉 근데 가격이 40만 원이잖아..!', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-2'), 3, 'ME', '내 예산으로 괜찮을까..?', 'char-me', 'worried', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-3'), 1, 'ME', '이 옷도 괜찮다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-3'), 2, 'ME', '가격은 15만 원이네. 이정도면 가격도 괜찮은 것 같아.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding' AND ea.scene_key='scene-3'), 3, 'ME', '어떤 옷을 사야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [4월 2주] 콘서트 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-1'), 1, 'ME', '어? 내가 좋아하는 가수 콘서트 광고다.', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-1'), 2, 'ME', '콘서트 예전부터 가고 싶었는데..', 'char-me', 'tempted', NULL, NOW(), NOW()),
-- 씬2: 콘서트 정보 화면
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-2'), 1, 'ME', '가서 보면 정말 재미있을 것 같아.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-2'), 2, 'ME', '티켓 가격은 10만 원이네.', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-3'), 1, 'ME', '콘서트에 가면 정말 재밌을거야!', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-3'), 2, 'ME', '하지만 노트북 사야 하는데…돈을 아껴야 하나?', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [4월 3주] 보이스피싱 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-1'), 1, 'ME', '오늘도 피곤하다.', 'char-me', 'tired', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-1'), 2, 'ME', '어? 모르는 번호로 전화가 오네. 일단 받아볼까?', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬2: 전화 통화
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-2'), 1, 'NPC', '서울중앙지검입니다.', 'char-fraud', 'serious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-2'), 2, 'NPC', '당신 계좌가 범죄에 사용됐습니다.', 'char-fraud', 'serious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-2'), 3, 'NPC', '지금 바로 조치해야 합니다.', 'char-fraud', 'serious', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-3'), 1, 'NPC', '지금 100만 원을 안전 계좌로 보내세요.', 'char-fraud', 'pressuring', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-3'), 2, 'ME', '보통 서울중앙지검에서 전화로 돈을 보내라고 하나?', 'char-me', 'suspicious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 해야 하지?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [5월 1주] 인형 뽑기 —————————————————————————
-- 씬1: 오락실 앞
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-1'), 1, 'ME', '저 인형 귀엽다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-1'), 2, 'ME', '금방 뽑을 거 같은데.', 'char-me', 'tempted', NULL, NOW(), NOW()),
-- 씬2: 인형 뽑기 기계
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-2'), 1, 'ME', '조금만 더 하면 나오겠다.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-2'), 2, 'ME', '몇 번 더 하면 될 것 같은데.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-2'), 3, 'ME', '3천 원만 더 넣어 볼까.', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-3'), 1, 'ME', '이번엔 진짜 잡힐 것 같다.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-3'), 2, 'ME', '아, 노트북 사려면 돈 모아야 하는데.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [5월 2주] 어버이날 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-1'), 1, 'ME', '이번 주가 어버이날이네.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-1'), 2, 'ME', '부모님 선물을 사드려야 되겠는데.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-1'), 3, 'ME', '뭘 사 드리면 좋을까?', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- 씬2: 선물 검색
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-2'), 1, 'ME', '안마기가 보인다.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-2'), 2, 'ME', '엄마랑 아빠 허리가 아프다고 했었는데.', 'char-me', 'thoughtful', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-2'), 3, 'ME', '가격이 20만 원씩이나 하네.', 'char-me', 'surprised', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-3'), 1, 'ME', '카네이션과 케이크도 있는데.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-3'), 2, 'ME', '두 개 합쳐서 3만 원 정도다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents' AND ea.scene_key='scene-3'), 3, 'ME', '어떤 선물을 사야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [5월 3주] 투자 사기 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-1'), 1, 'ME', '피곤하다.', 'char-me', 'tired', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-1'), 2, 'ME', '어? 메시지 왔네.', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬2: 투자 제안
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-2'), 1, 'FRIEND', '지금 좋은 투자 정보가 있어.', 'char-acquaint', 'friendly', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-2'), 2, 'FRIEND', '150만 원 넣으면 돈이 3배 되는데 할래?', 'char-acquaint', 'tempting', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-2'), 3, 'ME', '정말 그런가?', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-3'), 1, 'ME', '150만 원이면 큰 돈인데.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-3'), 2, 'ME', '노트북 살 돈도 모으는 중이고.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 해야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [6월 1주] 여름 옷 —————————————————————————
-- 씬1: 의류 매장
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-1'), 1, 'ME', '벌써 여름이네.. 여름 옷 하나 사야겠다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-1'), 2, 'ME', '이 셔츠 괜찮다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- 씬2: 매장 거울 앞
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-2'), 1, 'ME', '가격은 3만 원이다. 하나만 사도 충분한데..', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-2'), 2, 'ME', '그런데 다른 옷도 눈에 들어온다.', 'char-me', 'tempted', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-3'), 1, 'ME', '여러 벌 사면 20만 원 정도다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-3'), 2, 'ME', '하지만 노트북 살 돈도 모으는 중이다.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [6월 2주] 100일 기념 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-1'), 1, 'ME', '이번 주가 100일이네? 벌써 100일이라니!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-1'), 2, 'ME', '선물을 준비해야겠다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-1'), 3, 'ME', '향수 괜찮겠다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- 씬2: 선물 검색
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-2'), 1, 'ME', '고급 향수가 보인다.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-2'), 2, 'ME', '가격은 22만 원이다.', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-2'), 3, 'ME', '생각보다 비싸다.', 'char-me', 'worried', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-3'), 1, 'ME', '향수 세트는 10만 원이다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-3'), 2, 'ME', '편지도 같이 쓰면 좋겠다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days' AND ea.scene_key='scene-3'), 3, 'ME', '어떤 선물을 해야 할까?', 'char-me', 'thinking', NULL, NOW(), NOW()),

-- [6월 3주] 메신저 피싱 —————————————————————————
-- 씬1: 집 거실
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-1'), 1, 'ME', '어? 엄마에게 메시지가 왔다.', 'char-me', 'curious', NULL, NOW(), NOW()),
-- 씬2: 메시지 대화
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-2'), 1, 'MOM', '아들. 엄마 휴대폰 액정이 깨졌어..', 'char-fraud-mom', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-2'), 2, 'MOM', '지금 휴대폰이 잘 안돼….수리비가 필요한데..', 'char-fraud-mom', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-2'), 3, 'MOM', '바로 50만 원만 보내 줄래? 금방 돌려줄께.', 'char-fraud-mom', 'urgent', NULL, NOW(), NOW()),
-- 씬3: 고민 상황
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-3'), 1, 'ME', '엄마 휴대폰이 고장났다고?', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-3'), 2, 'ME', '50만 원이면 큰 돈인데…노트북 사려면 돈 모아야 하는데….', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND ea.scene_key='scene-3'), 3, 'ME', '어떻게 해야 할까…? (엄마가 원래 이런 말투였나…?)', 'char-me', 'suspicious', NULL, NOW(), NOW());


-- ============================================================
-- 4. story_choice_options (에피소드당 2개 × 18 = 36개)
--    episode_id : episodes.episode_key 서브쿼리
-- ============================================================
INSERT INTO story_choice_options (id, episode_id, option_label, display_cost, description, balance_delta, report_category, created_at, updated_at) VALUES
-- 1월 1주 (이어폰 분실)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'A', '20만원 소비',               '새로 나온 버즈 기능도 좋다는데 그냥 살까?',            -200000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'B', '0원 소비',                  '줄 이어폰도 있으니까 당분간 이걸로 버텨 보자.',        0,        'FINANCIAL', NOW(), NOW()),
-- 1월 2주 (엄마 생일 선물)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-2w-birthday'),  'A', '호텔 케이크 구매 (-15만원)', '첫 월급인데 좋은 케이크 사 드리자.',                  -150000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-2w-birthday'),  'B', '동네 케이크 구매 (-5만원)',  '엄마가 좋아할 케이크로 준비하자.',                    -50000,   'FINANCIAL', NOW(), NOW()),
-- 1월 3주 (스미싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'A', '링크 클릭 (-15만원)',        '확인만 해 보면 되지 않을까?',                         -150000,  'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'B', '문자 삭제 (0원)',            '이상한 문자 같아. 그냥 삭제하자.',                    0,        'FINANCIAL', NOW(), NOW()),
-- 2월 1주 (배달 음식)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'A', '치킨 주문 (-2만원)',         '오늘 힘들었으니 그냥 시켜 먹자.',                     -20000,   'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'B', '집에 있는 불고기 먹기 (0원)','오늘까지 먹으라고 했으니까 집에 있는 음식 먼저 먹자.', 0,        'FINANCIAL', NOW(), NOW()),
-- 2월 2주 (회식 2차)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-2w-party'),     'A', '2차 참여 (-5만원)',          '오늘은 같이 가서 더 놀자.',                           -50000,   'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-2w-party'),     'B', '집으로 귀가 (0원)',          '오늘은 여기까지 하고 집에 가자.',                     0,        'FINANCIAL', NOW(), NOW()),
-- 2월 3주 (로맨스 스캠)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'A', '30만원 송금 (-30만원)',      '일단 선물을 보냈다는데 고마우니까 송금할까?',          -300000,  'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'B', '거절 (0원)',                 '모르는 사람에게 돈을 보낼 수는 없지.',                0,        'FINANCIAL', NOW(), NOW()),
-- 3월 1주 (스마트워치)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'A', '갤럭시 워치 구매 (-30만원)', '하나 있으면 편할 것 같다.',                           -300000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'B', '구매 보류 (0원)',            '지금은 노트북이 더 중요하다.',                        0,        'FINANCIAL', NOW(), NOW()),
-- 3월 2주 (OTT)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-2w-ott'),       'A', '구독 유지 (-1.5만원/월)',    '언젠가는 보게 될 것 같으니 냅둬야겠다.',              -15000,   'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-2w-ott'),       'B', '구독 해지 (0원)',            '지금은 거의 사용하지 않으니까 해지 해야지.',          0,        'FINANCIAL', NOW(), NOW()),
-- 3월 3주 (지인 돈 요청)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'A', '10만원 송금 (-10만원)',      '친구니까 도와줘야지.',                                -100000,  'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'B', '거절 (0원)',                 '갑작스러운 돈 요청은 조심해야 한다 그랬어.',          0,        'FINANCIAL', NOW(), NOW()),
-- 4월 1주 (결혼식 옷)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'A', '비싼 옷 구매 (-40만원)',     '결혼식이니까 멋있게 입고 가자.',                      -400000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'B', '적당한 옷 구매 (-15만원)',   '이 옷도 충분히 괜찮다.',                              -150000,  'FINANCIAL', NOW(), NOW()),
-- 4월 2주 (콘서트)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-2w-concert'),   'A', '콘서트 티켓 구매 (-10만원)', '좋아하는 가수니까 가고 싶다.',                        -100000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-2w-concert'),   'B', '가지 않는다 (0원)',          '지금은 돈을 아껴야 한다.',                            0,        'FINANCIAL', NOW(), NOW()),
-- 4월 3주 (보이스피싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'A', '돈 이체 (-100만원)',         '정말 내 계좌가 범죄에 사용 됐으면 큰일이다.',         -1000000, 'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'B', '전화 끊고 확인 (0원)',       '경찰에 신고해서 먼저 확인하자.',                      0,        'FINANCIAL', NOW(), NOW()),
-- 5월 1주 (인형 뽑기)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'A', '계속 도전 (-3만원)',         '한 번만 더 해 보자.',                                 -30000,   'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'B', '그냥 간다 (0원)',            '괜히 돈만 날릴 것 같아.',                             0,        'FINANCIAL', NOW(), NOW()),
-- 5월 2주 (어버이날)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-2w-parents'),   'A', '안마기 구매 (-20만원)',      '좋은 선물 드려야지.',                                 -200000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-2w-parents'),   'B', '카네이션 + 케이크 (-3만원)', '선물보다는 마음이야.',                                -30000,   'FINANCIAL', NOW(), NOW()),
-- 5월 3주 (투자 사기)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'A', '투자한다 (-150만원)',        '정말 돈이 늘어날지도 모르잖아.',                      -1500000, 'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'B', '거절한다 (0원)',             '말이 안 되는 것 같아. 너무 위험하지 않을까?',         0,        'FINANCIAL', NOW(), NOW()),
-- 6월 1주 (여름 옷)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'A', '여러 벌 구매 (-20만원)',     '여름 옷이 많으면 좋겠다.',                            -200000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'B', '셔츠 한 벌만 구매 (-3만원)', '필요한 것만 사자.',                                   -30000,   'FINANCIAL', NOW(), NOW()),
-- 6월 2주 (100일)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-2w-100days'),   'A', '고급 향수 구매 (-22만원)',   '비싼 향수가 좋지! 좋은 걸로 사주자!',                -220000,  'IMPULSE',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-2w-100days'),   'B', '향수 + 편지 (-10만원)',      '저렴하지만 마음을 같이 전하자.',                      -100000,  'FINANCIAL', NOW(), NOW()),
-- 6월 3주 (메신저 피싱)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'A', '돈 송금 (-50만원)',          '엄마니까 보내 드리자.',                               -500000,  'FRAUD',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'B', '전화로 확인 (0원)',          '먼저 전화로 확인하자.',                               0,        'FINANCIAL', NOW(), NOW());


-- ============================================================
-- 5. choice_result_dialogues
--    story_choice_option_id : (episode_key, option_label) 복합 서브쿼리
-- ============================================================
INSERT INTO choice_result_dialogues (id, story_choice_option_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
-- [1월 1주] A: 버즈 구매
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone'  AND sco.option_label='A'), 1, 'ME', '결국 버즈를 샀다!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone'  AND sco.option_label='A'), 2, 'ME', '노래 소리가 엄청 깨끗하게 들려서 좋은데… 남아있는 돈이 얼마 없네.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone'  AND sco.option_label='A'), 3, 'ME', '조금 아쉽다.', 'char-me', 'sad', NULL, NOW(), NOW()),
-- [1월 1주] B: 줄 이어폰 유지
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone'  AND sco.option_label='B'), 1, 'ME', '줄 이어폰으로 음악을 듣는데 생각보다 괜찮다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-1w-earphone'  AND sco.option_label='B'), 2, 'ME', '돈을 아껴서 마음이 편해!', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [1월 2주] A: 호텔 케이크
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='A'), 1, 'MOM', '고맙긴 한데… 왜 이렇게 비싼 걸 샀어?', 'char-mom', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='A'), 2, 'MOM', '너 돈도 아껴야 하지 않니?', 'char-mom', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='A'), 3, 'ME', '아.. 괜히 너무 비싼 걸 샀나.', 'char-me', 'regret', NULL, NOW(), NOW()),
-- [1월 2주] B: 동네 케이크
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='B'), 1, 'MOM', '고맙다!', 'char-mom', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='B'), 2, 'MOM', '내가 좋아하는 케이크야.', 'char-mom', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-2w-birthday'  AND sco.option_label='B'), 3, 'ME', '엄마가 좋아하셔서 다행이에요.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [1월 3주] A: 링크 클릭 (스미싱 피해)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='A'), 1, 'ME', '링크를 눌러 보자.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='A'), 2, 'ME', '어? 갑자기 휴대폰이 이상해졌는데?!', 'char-me', 'shocked', 'sfx-alarm', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='A'), 3, 'ME', '계좌에서 돈이 빠져나갔어!!', 'char-me', 'panic', 'sfx-alarm', NOW(), NOW()),
-- [1월 3주] B: 문자 삭제
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='B'), 1, 'ME', '문자를 삭제해야겠다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='B'), 2, 'ME', '요즘 이런 사기가 많다던데.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-1m-3w-smishing'  AND sco.option_label='B'), 3, 'ME', '앞으로도 조심해야겠다.', 'char-me', 'relieved', NULL, NOW(), NOW()),
-- [2월 1주] A: 치킨 주문
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery'  AND sco.option_label='A'), 1, 'ME', '오늘은 그냥 맛있게 먹자!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery'  AND sco.option_label='A'), 2, 'ME', '아 배부르다!!! 맛있게 먹긴 했는데 조금 남았네.. 좀 아깝다.', 'char-me', 'satisfied', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery'  AND sco.option_label='A'), 3, 'ME', '헉 남은 불고기는 어떻게 해야 되지.. 엄마한테 혼나겠다.', 'char-me', 'regret', NULL, NOW(), NOW()),
-- [2월 1주] B: 불고기 먹기
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery'  AND sco.option_label='B'), 1, 'ME', '생각보다 맛있는데?? 그냥 불고기 먹기를 잘했네.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-1w-delivery'  AND sco.option_label='B'), 2, 'ME', '돈도 아꼈고, 엄마랑 약속도 지켰고, 기분 좋다!', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [2월 2주] A: 2차 참여
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='A'), 1, 'ME', '너무 재미있었다!!!!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='A'), 2, 'ME', '벌써 새벽 1시네.. 지하철은 안 다니고.. 택시 얼른 타야겠다.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='A'), 3, 'ME', '택시비가 5만원이나 나왔네????????? 예상한 것 보다 더 많이 나왔잖아..!', 'char-me', 'shocked', NULL, NOW(), NOW()),
-- [2월 2주] B: 귀가
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='B'), 1, 'ME', '죄송하지만 시간이 너무 늦어서 먼저 들어가보겠습니다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='B'), 2, 'ME', '휴 다행히 지하철은 아직 탈 수 있네.', 'char-me', 'relieved', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-2w-party'     AND sco.option_label='B'), 3, 'ME', '돈도 아끼고 마음 편하다!', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [2월 3주] A: 로맨스 스캠 송금
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance'   AND sco.option_label='A'), 1, 'ME', '돈 송금하자!', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance'   AND sco.option_label='A'), 2, 'ME', '어..? 왜 아무 말도 없지? 선물도 안 오고…', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance'   AND sco.option_label='A'), 3, 'ME', '어?? 계정이 사라졌네??? 나 30만원 그냥 없어진거야? 내 돈 어떡해…', 'char-me', 'panic', 'sfx-alarm', NOW(), NOW()),
-- [2월 3주] B: 거절
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance'   AND sco.option_label='B'), 1, 'ME', '모르는 사람한테 돈을 보내면 안 된다고 들었던 것 같아.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-2m-3w-romance'   AND sco.option_label='B'), 2, 'ME', '휴 더 이상 연락이 없는 것 보니까 역시 이상한 일이었던 것 같아.', 'char-me', 'relieved', NULL, NOW(), NOW()),
-- [3월 1주] A: 워치 구매
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='A'), 1, 'ME', '오, 워치가 도착했다!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='A'), 2, 'ME', '와, 디자인은 정말 멋있다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='A'), 3, 'ME', '하지만 통장 잔고가 많이 줄었네...', 'char-me', 'worried', NULL, NOW(), NOW()),
-- [3월 1주] B: 구매 보류
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='B'), 1, 'ME', '쇼핑 앱을 꺼버려야지.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='B'), 2, 'ME', '지금은 꼭 필요한 물건이 아니니까.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-1w-watch'     AND sco.option_label='B'), 3, 'ME', '돈을 아껴서 마음이 편하다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [3월 2주] A: OTT 유지
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='A'), 1, 'ME', '자동 결제가 되었네.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='A'), 2, 'ME', '하지만 여전히 거의 보지 않는 것 같은데.', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='A'), 3, 'ME', '돈이 조금 아까운 것 같아.', 'char-me', 'regret', NULL, NOW(), NOW()),
-- [3월 2주] B: OTT 해지
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='B'), 1, 'ME', '구독을 바로 해지 해야지.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='B'), 2, 'ME', '필요하면 다시 가입하면 되지 뭐.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-2w-ott'       AND sco.option_label='B'), 3, 'ME', '돈을 아껴서 기분이 좋다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [3월 3주] A: 지인 송금
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='A'), 1, 'ME', '돈을 보낼게.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='A'), 2, 'ME', '왜 답장이 없지?', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='A'), 3, 'ME', '며칠이 지나도 연락이 없다고?', 'char-me', 'worried', 'sfx-alarm', NOW(), NOW()),
-- [3월 3주] B: 거절
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='B'), 1, 'ME', '미안 돈 못 빌려줄 것 같아.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='B'), 2, 'ME', '요즘 지인 사기도 많다던데.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-3m-3w-acquaint'  AND sco.option_label='B'), 3, 'ME', '조심하는 게 좋겠다.', 'char-me', 'relieved', NULL, NOW(), NOW()),
-- [4월 1주] A: 비싼 옷
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding'   AND sco.option_label='A'), 1, 'ME', '사람들이 모두 내 옷을 보고 칭찬해주잖아!', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding'   AND sco.option_label='A'), 2, 'ME', '기분이 매우 좋다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding'   AND sco.option_label='A'), 3, 'ME', '하지만 내 예산보다 더 많은 지출이 생겼어…', 'char-me', 'worried', NULL, NOW(), NOW()),
-- [4월 1주] B: 적당한 옷
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding'   AND sco.option_label='B'), 1, 'ME', '아무도 내 옷을 크게 신경 쓰지 않네.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-1w-wedding'   AND sco.option_label='B'), 2, 'ME', '돈을 아껴서 마음이 편하다. 옷도 나쁘지 않아!', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [4월 2주] A: 콘서트 구매
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert'   AND sco.option_label='A'), 1, 'ME', '콘서트 분위기가 정말 좋다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert'   AND sco.option_label='A'), 2, 'ME', '노래도 들으니 감동이야.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert'   AND sco.option_label='A'), 3, 'ME', '하지만 이번 달은 돈을 아껴야겠다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
-- [4월 2주] B: 콘서트 안 감
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert'   AND sco.option_label='B'), 1, 'ME', '콘서트 가고 싶었는데 조금 아쉽다.', 'char-me', 'sad', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-2w-concert'   AND sco.option_label='B'), 2, 'ME', '그래도 노트북을 사려면 아껴야지!', 'char-me', 'determined', NULL, NOW(), NOW()),
-- [4월 3주] A: 보이스피싱 이체
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND sco.option_label='A'), 1, 'ME', '돈을 보냈는데 왜 전화를 다시 안 받지?', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND sco.option_label='A'), 2, 'ME', '사기였잖아..!', 'char-me', 'panic', 'sfx-alarm', NOW(), NOW()),
-- [4월 3주] B: 확인 후 거절
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND sco.option_label='B'), 1, 'ME', '역시 사기 전화였구나.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-4m-3w-voicephish' AND sco.option_label='B'), 2, 'ME', '속지 않고 돈을 지켰어!', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [5월 1주] A: 인형 뽑기 계속
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='A'), 1, 'ME', '계속 돈 넣어 봐야지.', 'char-me', 'tempted', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='A'), 2, 'ME', '아, 왜 인형이 안 뽑히지?', 'char-me', 'frustrated', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='A'), 3, 'ME', '3만 원이나 썼네….', 'char-me', 'regret', NULL, NOW(), NOW()),
-- [5월 1주] B: 포기
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='B'), 1, 'ME', '에이, 그냥 포기할래.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='B'), 2, 'ME', '괜히 돈 쓸 뻔했다.', 'char-me', 'relieved', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-1w-doll'      AND sco.option_label='B'), 3, 'ME', '돈 아껴야지.', 'char-me', 'determined', NULL, NOW(), NOW()),
-- [5월 2주] A: 안마기
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='A'), 1, 'ME', '안마기 쓰시라고 샀어요.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='A'), 2, 'MOM', '이게 20만 원이라고?', 'char-mom', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='A'), 3, 'ME', '어라, 괜히 너무 비싼 걸 샀나.', 'char-me', 'regret', NULL, NOW(), NOW()),
-- [5월 2주] B: 카네이션
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='B'), 1, 'ME', '카네이션과 케이크예요.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='B'), 2, 'MOM', '정말 고맙다.', 'char-mom', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-2w-parents'   AND sco.option_label='B'), 3, 'ME', '엄마가 웃어서 다행이다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [5월 3주] A: 투자 사기
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='A'), 1, 'ME', '돈 보낼게요.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='A'), 2, 'ME', '어라, 왜 연락 안 되지?', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='A'), 3, 'ME', '사기였어?!', 'char-me', 'panic', 'sfx-alarm', NOW(), NOW()),
-- [5월 3주] B: 거절
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='B'), 1, 'ME', '투자는 못 할 것 같아요.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='B'), 2, 'ME', '조금 아쉽긴 한데.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-5m-3w-invest'    AND sco.option_label='B'), 3, 'ME', '괜히 돈 잃었을 수도 있으니까.', 'char-me', 'relieved', NULL, NOW(), NOW()),
-- [6월 1주] A: 여러 벌 구매
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='A'), 1, 'ME', '여러 벌 옷을 샀다. 옷장이 풍성해졌다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='A'), 2, 'ME', '주변에서 옷 이쁘다고 칭찬해준다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='A'), 3, 'ME', '하지만 돈이 많이 줄었다.', 'char-me', 'worried', NULL, NOW(), NOW()),
-- [6월 1주] B: 한 벌만
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='B'), 1, 'ME', '셔츠 한 벌만 샀다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='B'), 2, 'ME', '이거 하나면 충분하다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-1w-clothes'   AND sco.option_label='B'), 3, 'ME', '노트북 목표에 더 가까워졌다.', 'char-me', 'determined', NULL, NOW(), NOW()),
-- [6월 2주] A: 고급 향수
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='A'), 1, 'ME', '향수를 선물했다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='A'), 2, 'PARTNER', '고마워…', 'char-partner', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='A'), 3, 'ME', '표정이 조금 애매하다. 향이 별로였나..', 'char-me', 'worried', NULL, NOW(), NOW()),
-- [6월 2주] B: 향수 + 편지
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='B'), 1, 'ME', '향수와 편지를 선물했다.', 'char-me', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='B'), 2, 'PARTNER', '어? 향 너무 좋다! 편지도 감동이야!', 'char-partner', 'happy', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-2w-100days'   AND sco.option_label='B'), 3, 'ME', '다행이다. 기분이 좋아졌다.', 'char-me', 'happy', NULL, NOW(), NOW()),
-- [6월 3주] A: 메신저 피싱 송금
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='A'), 1, 'MOM', '아들, 무슨 일로 전화했어?', 'char-mom', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='A'), 2, 'ME', '엄마, 돈 보냈어. 휴대폰 고장 났다고 했잖아!', 'char-me', 'confused', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='A'), 3, 'MOM', '나 그런 문자 보낸 적 없는데? 어디에 돈 보낸거니?', 'char-mom', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='A'), 4, 'ME', '사기였구나..!', 'char-me', 'panic', 'sfx-alarm', NOW(), NOW()),
-- [6월 3주] B: 전화로 확인
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='B'), 1, 'MOM', '아들, 무슨 일로 전화했어?', 'char-mom', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='B'), 2, 'ME', '엄마, 핸드폰 고장났어? 문자 보냈길래.', 'char-me', 'curious', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='B'), 3, 'MOM', '나는 그런 문자 보낸 적 없다.', 'char-mom', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT sco.id FROM story_choice_options sco JOIN episodes e ON sco.episode_id=e.id WHERE e.episode_key='episode-6m-3w-messenger' AND sco.option_label='B'), 4, 'ME', '왠지 사기 같았어! 다행이다.', 'char-me', 'relieved', NULL, NOW(), NOW());


-- ============================================================
-- 6. episode_fixed_events
--    월급: 각 월 1주차 에피소드  +1,800,000
--    월세: 각 월 3주차 에피소드  -500,000
--    6월 3주: 노트북 구매 -800,000 (apply_order=2)
-- ============================================================
INSERT INTO episode_fixed_events (id, episode_id, entry_type, title, description, amount, apply_order, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-1w-earphone'),  'INCOME',        '월급',       '첫 번째 월급',       1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-3w-smishing'),  'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-1w-delivery'),  'INCOME',        '월급',       '두 번째 월급',       1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-3w-romance'),   'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-1w-watch'),     'INCOME',        '월급',       '세 번째 월급',       1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-3w-acquaint'),  'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-1w-wedding'),   'INCOME',        '월급',       '네 번째 월급',       1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-3w-voicephish'),'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-1w-doll'),      'INCOME',        '월급',       '다섯 번째 월급',     1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-3w-invest'),    'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-1w-clothes'),   'INCOME',        '월급',       '여섯 번째 월급',     1800000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'FIXED_EXPENSE', '월세',       '이번 달 월세',       -500000,  1, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-3w-messenger'), 'ADJUSTMENT',    '노트북 구매','목표 달성! 노트북 구매', -800000, 2, NOW(), NOW());


-- ============================================================
-- 7. 퀴즈 에피소드 episodes (6개 — 2월~6월 퀴즈, episode_week=0)
--    게임 구조: 매월 0주차 = 전달 학습 복습 퀴즈
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
-- 2월 퀴즈 (1월 학습 복습: 돈의 기본 개념)
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-0w-quiz', 2, 0, '돈이 무엇인지 알아요?',     'QUIZ', NOW(), NOW()),
-- 3월 퀴즈 (2월 학습 복습: 예산/계획)
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-0w-quiz', 3, 0, '돈 계획을 세울 수 있어요?', 'QUIZ', NOW(), NOW()),
-- 4월 퀴즈 (3월 학습 복습: 소비 판단)
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-0w-quiz', 4, 0, '필요한 것을 고를 수 있어요?','QUIZ', NOW(), NOW()),
-- 5월 퀴즈 (4월 학습 복습: 금융 사기 기초)
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-0w-quiz', 5, 0, '내 정보를 지킬 수 있어요?', 'QUIZ', NOW(), NOW()),
-- 6월 퀴즈 (5월 학습 복습: 메신저/보이스피싱)
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-0w-quiz', 6, 0, '사기 문자를 알아챌 수 있어요?','QUIZ', NOW(), NOW());


-- ============================================================
-- 8. quiz_questions (5개월 × 4문항 = 20개)
--    episode_id : episodes.episode_key 서브쿼리
-- ============================================================
INSERT INTO quiz_questions (id, episode_id, question_number, question_text, explanation, created_at, updated_at) VALUES
-- [2월 퀴즈] 1월 학습 복습
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 1, '돈은 무엇에 사용하나요?',       '돈은 물건을 사기 위해 사용해요. 음식, 옷, 필요한 물건을 살 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 2, '왜 돈이 필요할까요?',           '우리는 필요한 물건을 사기 위해 돈이 필요해요. 돈이 있어야 생활이 편해져요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 3, '옛날에는 돈 대신 무엇을 했나요?', '옛날에는 돈이 없어서 물건과 물건을 바꿨어요. 이것을 "물물교환"이라고 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-0w-quiz'), 4, '돈이 있으면 좋은 점은 무엇인가요?', '돈이 있으면 원하는 물건을 쉽게 살 수 있어요. 그래서 생활이 더 편해져요.', NOW(), NOW()),
-- [3월 퀴즈] 2월 학습 복습
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 1, '돈을 사용할 때 어떻게 해야 할까요?', '내가 가진 돈 안에서 써야 해요. 돈보다 많이 쓰면 문제가 생겨요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 2, '돈이 부족할 때는 어떻게 해야 할까요?', '돈이 부족하면 하나만 골라야 해요. 꼭 필요한 것을 먼저 선택해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 3, '돈이 없으면 어떤 일이 생길까요?',  '돈이 없으면 물건을 살 수 없어요. 그래서 불편해질 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-0w-quiz'), 4, '돈을 쓰기 전에 해야 할 일은?',    '먼저 계획을 세우고 돈을 써야 해요. 생각하고 쓰면 돈을 아낄 수 있어요.', NOW(), NOW()),
-- [4월 퀴즈] 3월 학습 복습
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 1, '물건을 살 때 먼저 해야 할 것은?',  '꼭 필요한 것을 먼저 사야 해요. 그래야 돈을 아낄 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 2, '충동구매를 하면 어떻게 될까요?',   '생각 없이 사면 나중에 후회해요. 돈도 금방 없어질 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 3, '돈을 쓰기 전에 해야 할 일은?',    '먼저 계획을 세우고 돈을 써야 해요. 계획하면 돈을 잘 쓸 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-0w-quiz'), 4, '가계부를 쓰는 이유는 무엇인가요?', '가계부를 쓰면 어디에 돈을 썼는지 알 수 있어요. 다음에 더 잘 쓸 수 있어요.', NOW(), NOW()),
-- [5월 퀴즈] 4월 학습 복습
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 1, '다음 중 절대 알려주면 안 되는 것은?',         '카드번호는 매우 중요한 정보예요. 알려주면 다른 사람이 돈을 쓸 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 2, '모르는 사람이 메시지로 돈을 보내달라고 하면 어떻게 해야 할까요?', '모르는 사람의 메시지는 사기일 수 있어요. 돈은 절대 바로 보내면 안 돼요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 3, '전화로 "돈 보내세요"라고 하면 어떻게 해야 할까요?', '돈을 요구하는 전화는 사기일 수 있어요. 전화를 끊고 다시 확인해야 안전해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-0w-quiz'), 4, '이상한 상황이 생기면 어떻게 해야 할까요?',     '혼자 판단하면 실수할 수 있어요. 꼭 믿을 수 있는 어른에게 물어보세요.', NOW(), NOW()),
-- [6월 퀴즈] 5월 학습 복습
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 1, '카톡으로 "나야, 돈 보내줘"라고 하면 어떻게 해야 할까요?', '카톡 메시지는 다른 사람이 보낸 것일 수도 있어요. 꼭 전화해서 진짜인지 확인해야 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 2, '모르는 문자에 있는 링크는 어떻게 해야 할까요?', '모르는 링크는 위험할 수 있어요. 누르면 휴대폰이나 돈에 피해가 생길 수 있어요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 3, '"쉽게 돈 빌려드립니다"라는 말은 어떻게 해야 할까요?', '쉽게 돈을 빌려준다는 말은 사기일 수 있어요. 바로 믿지 말고 꼭 확인해야 해요.', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-0w-quiz'), 4, '이상한 상황이 생기면 어떻게 해야 할까요?',     '이상한 상황은 혼자 해결하면 위험할 수 있어요. 믿을 수 있는 어른에게 바로 말해야 해요.', NOW(), NOW());


-- ============================================================
-- 9. quiz_choices (20문항 × 4보기 = 80개)
--    question_id : quiz_questions 서브쿼리
--                  (episode_key + question_number 조합으로 참조)
-- ============================================================
INSERT INTO quiz_choices (id, question_id, choice_text, is_correct, created_at, updated_at) VALUES
-- [2월Q1] 돈은 무엇에 사용하나요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '친구와 놀 때',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '물건을 살 때',     TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '잠을 잘 때',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=1), '운동할 때',        FALSE, NOW(), NOW()),
-- [2월Q2] 왜 돈이 필요할까요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '게임을 하기 위해', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '물건을 사기 위해', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '잠을 자기 위해',   FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=2), '노래를 부르기 위해', FALSE, NOW(), NOW()),
-- [2월Q3] 옛날에는 돈 대신 무엇을 했나요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '게임을 했다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '물건을 버렸다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '물건을 서로 바꿨다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=3), '돈을 숨겼다',        FALSE, NOW(), NOW()),
-- [2월Q4] 돈이 있으면 좋은 점은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '물건을 쉽게 살 수 있다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '물건을 못 산다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '친구가 없어진다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-2m-0w-quiz' AND qq.question_number=4), '더 불편해진다',        FALSE, NOW(), NOW()),
-- [3월Q1] 돈을 사용할 때 어떻게 해야 할까요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '마음대로 다 쓴다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '돈보다 많이 쓴다',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '정해진 돈 안에서 쓴다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=1), '친구 돈을 쓴다',          FALSE, NOW(), NOW()),
-- [3월Q2] 돈이 부족할 때는 어떻게 해야 할까요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '모두 다 산다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '아무것도 안 한다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '하나만 선택한다',  TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=2), '친구에게 맡긴다',  FALSE, NOW(), NOW()),
-- [3월Q3] 돈이 없으면 어떤 일이 생길까요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '더 많은 것을 산다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '원하는 것을 못 산다', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '돈이 늘어난다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=3), '더 편해진다',       FALSE, NOW(), NOW()),
-- [3월Q4] 돈을 쓰기 전에 해야 할 일은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '바로 쓴다',            FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '아무 생각 없이 산다',  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '먼저 계획한다',        TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-3m-0w-quiz' AND qq.question_number=4), '친구 따라 산다',       FALSE, NOW(), NOW()),
-- [4월Q1] 물건을 살 때 먼저 해야 할 것은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '사고 싶은 것을 먼저 산다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '친구가 사는 것을 따라 산다',  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '필요한 것을 먼저 생각한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=1), '아무거나 고른다',            FALSE, NOW(), NOW()),
-- [4월Q2] 충동구매를 하면 어떻게 될까요?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '돈이 더 많아진다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '후회할 수 있다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '돈이 늘어난다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=2), '더 편해진다',      FALSE, NOW(), NOW()),
-- [4월Q3] 돈을 쓰기 전에 해야 할 일은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '바로 사용한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '계획을 세운다',      TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '친구에게 맡긴다',    FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=3), '아무 생각 없이 쓴다', FALSE, NOW(), NOW()),
-- [4월Q4] 가계부를 쓰는 이유는?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '돈을 숨기기 위해',        FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '돈을 더 쓰기 위해',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '내가 쓴 돈을 확인하기 위해', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-4m-0w-quiz' AND qq.question_number=4), '친구에게 보여주기 위해',  FALSE, NOW(), NOW()),
-- [5월Q1] 절대 알려주면 안 되는 것은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '내 이름',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '내 취미',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '카드번호',      TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=1), '좋아하는 음식', FALSE, NOW(), NOW()),
-- [5월Q2] 모르는 사람이 메시지로 돈을 보내달라고 하면?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '친구에게 자랑한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '의심하고 보내지 않는다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=2), '아무 생각 없이 따른다',  FALSE, NOW(), NOW()),
-- [5월Q3] 전화로 "돈 보내세요"라고 하면?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '전화를 끊고 확인한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '화를 낸다',              FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=3), '그냥 무시하고 잔다',     FALSE, NOW(), NOW()),
-- [5월Q4] 이상한 상황이 생기면?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '혼자 결정한다',           FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '그냥 믿는다',             FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '가족이나 어른에게 물어본다', TRUE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-5m-0w-quiz' AND qq.question_number=4), '바로 돈을 보낸다',        FALSE, NOW(), NOW()),
-- [6월Q1] 카톡으로 "나야, 돈 보내줘"라고 하면?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '바로 돈을 보낸다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '친구에게 자랑한다',      FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '전화로 확인한다',         TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=1), '아무 생각 없이 따른다',  FALSE, NOW(), NOW()),
-- [6월Q2] 모르는 문자에 있는 링크는?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '바로 누른다',                  FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '친구에게 대신 눌러달라고 한다', FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '절대 누르지 않는다',           TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=2), '여러 번 눌러본다',             FALSE, NOW(), NOW()),
-- [6월Q3] "쉽게 돈 빌려드립니다"라는 말은?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '바로 돈을 빌린다',     FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '믿고 신청한다',       FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '의심하고 확인한다',   TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=3), '아무 생각 없이 따른다', FALSE, NOW(), NOW()),
-- [6월Q4] 이상한 상황이 생기면?
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '혼자 해결한다',              FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '그냥 믿는다',                FALSE, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '부모님이나 어른에게 말한다', TRUE,  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT qq.id FROM quiz_questions qq JOIN episodes e ON qq.episode_id=e.id WHERE e.episode_key='episode-6m-0w-quiz' AND qq.question_number=4), '바로 돈을 보낸다',           FALSE, NOW(), NOW());


-- ============================================================
-- 10. 프롤로그 에피소드 (month=1, week=0)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-0w-prologue', 1, 0, '프롤로그', 'PROLOGUE', NOW(), NOW());

INSERT INTO episode_assets (id, episode_id, scene_key, scene_order, background_key, bgm_key, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-0w-prologue'), 'scene-1', 1, 'bg-laptop-room',   'bgm-daily', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-0w-prologue'), 'scene-2', 2, 'bg-laptop-spill',  'bgm-tense', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-0w-prologue'), 'scene-3', 3, 'bg-laptop-broken', 'bgm-tense', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-0w-prologue'), 'scene-4', 4, 'bg-laptop-search', 'bgm-think', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-0w-prologue'), 'scene-5', 5, 'bg-laptop-search', 'bgm-think', NOW(), NOW());

INSERT INTO dialogues (id, episode_asset_id, order_index, speaker, talk, character_key, emotion, sfx_key, created_at, updated_at) VALUES
-- 씬1: 방 사진(사고 전)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 1, 'SYSTEM', '(출근 준비 전, 방에서 가방을 정리하고 있다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 2, 'ME', '내 이름은 {nickname}.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 3, 'ME', '지금 회사에서 일하고 있다.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 4, 'ME', '월급은 180만 원.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 5, 'ME', '고정 지출이 120만 원 정도 나가고…', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 6, 'ME', '남는 돈은 60만 원.', 'char-me', 'neutral', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-1'), 7, 'ME', '그래서 한 달에 60만 원씩 모을 수 있다.', 'char-me', 'determined', NULL, NOW(), NOW()),
-- 씬2: 방 사진(사고 직후)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 1, 'SYSTEM', '(집에서 노트북으로 작업 중이다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 2, 'ME', '오늘 할 일 많네...', 'char-me', 'tired', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 3, 'ME', '빨리 끝내야 하는데.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 4, 'SYSTEM', '(옆에 있던 커피를 실수로 건드린다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 5, 'ME', '어—?!', 'char-me', 'surprised', 'sfx-spill', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 6, 'SYSTEM', '(커피가 노트북 위로 쏟아진다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-2'), 7, 'ME', '아… 망했다.', 'char-me', 'sad', NULL, NOW(), NOW()),
-- 씬3: 방 사진(사고 직후)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-3'), 1, 'SYSTEM', '(노트북 키보드가 젖어 있고 화면이 꺼진다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-3'), 2, 'ME', '전원이 안 켜지는데…?', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-3'), 3, 'ME', '이거 완전히 고장 난 것 같은데…', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-3'), 4, 'ME', '수리도 힘들 것 같은데…', 'char-me', 'sad', NULL, NOW(), NOW()),
-- 씬4: 방 사진(사고 직후)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-4'), 1, 'SYSTEM', '(휴대폰으로 노트북 가격을 검색한다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-4'), 2, 'ME', '노트북 가격이… 300만 원?', 'char-me', 'surprised', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-4'), 3, 'ME', '생각보다 너무 비싼데…', 'char-me', 'worried', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-4'), 4, 'ME', '지금 당장 살 수 있는 돈은 없고…', 'char-me', 'sad', NULL, NOW(), NOW()),
-- 씬5: 방 사진(사고 직후)
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 1, 'SYSTEM', '(잠깐 생각한다.)', NULL, NULL, NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 2, 'ME', '한 달에 60만 원씩 모으면…', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 3, 'ME', '5개월이면 300만 원이다.', 'char-me', 'thinking', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 4, 'ME', '쉽지는 않겠지만…', 'char-me', 'determined', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 5, 'ME', '새 노트북을 사려면 어쩔 수 없지.', 'char-me', 'determined', NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT ea.id FROM episode_assets ea JOIN episodes e ON ea.episode_id=e.id WHERE e.episode_key='episode-1m-0w-prologue' AND ea.scene_key='scene-5'), 6, 'ME', '목표는 300만 원 모으기다!!', 'char-me', 'determined', NULL, NOW(), NOW());


-- ============================================================
-- 세미나 에피소드 데이터 (6개 — 월별 세미나, week=4)
-- ============================================================

-- ============================================================
-- S1. episodes — SEMINAR 타입 (6개월 × week 4)
-- ============================================================
INSERT INTO episodes (id, episode_key, episode_month, episode_week, title, episode_type, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-1m-4w-seminar', 1, 4, '1월 학습 — 돈이 무엇인지 알아보기',          'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-2m-4w-seminar', 2, 4, '2월 학습 — 돈을 어떻게 써야 할까?',           'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-3m-4w-seminar', 3, 4, '3월 학습 — 돈을 잘 쓰는 방법',               'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-4m-4w-seminar', 4, 4, '4월 학습 — 금융사기 예방',                   'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-5m-4w-seminar', 5, 4, '5월 학습 — 사기 상황에서 안전하게 행동하기',  'SEMINAR', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), 'episode-6m-4w-seminar', 6, 4, '6월 학습 — 내 정보와 돈 지키기',             'SEMINAR', NOW(), NOW());


-- ============================================================
-- S2. seminars (6개)
-- ============================================================
INSERT INTO seminars (episode_id, seminar_title, summary, created_at, updated_at) VALUES
((SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), '1월 학습 (돈이 무엇인지 알아보기)', '돈의 기본 개념과 필요성 알아보기',          NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), '2월 학습 (돈을 어떻게 써야 할까?)', '예산 내에서 현명하게 소비하는 방법',        NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), '3월 학습 (돈을 잘 쓰는 방법)',      '필요한 것과 사고 싶은 것 구분하기',         NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), '4월 학습 (금융사기 예방)',           '개인정보 보호와 금융 사기 예방법',          NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), '5월 학습 (사기 상황에서 안전하게 행동하기)', '사기 수법을 알고 안전하게 행동하기', NOW(), NOW()),
((SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), '6월 학습 (내 정보와 돈 지키기)',     '신분증, 통장 등 중요 정보 보호하기',        NOW(), NOW());


-- ============================================================
-- S3. seminar_sections (6개월 × 4섹션 = 24개)
-- ============================================================
INSERT INTO seminar_sections (id, episode_id, display_order, title, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 1, '돈은 무엇일까?',           NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 2, '왜 돈이 필요할까?',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 3, '돈이 없을 때는 어땠을까?', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar'), 4, '돈이 있으면 좋은 점',     NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 1, '돈은 정해서 써야 해요',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 2, '여러 가지 중에서 고르기',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 3, '돈이 부족하면 생기는 일',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar'), 4, '계획하고 쓰기',              NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 1, '사고 싶은 것 vs 필요한 것', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 2, '충동구매 하지 않기',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 3, '돈 쓰기 전에 계획하기',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar'), 4, '가계부로 확인하기',           NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 1, '개인정보는 절대 주면 안 돼요',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 2, '돈을 빌려달라는 메시지 조심',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 3, '전화로 돈 요구하면 의심하기',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar'), 4, '이상하면 바로 확인하기',         NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 1, '가족·지인 사칭 메시지 조심',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 2, '문자 링크 절대 누르지 않기',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 3, '돈 빌릴 때는 꼭 확인하기',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar'), 4, '이상하면 바로 도움 요청',        NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 1, '내 신분증은 절대 빌려주지 않기', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 2, '통장과 비밀번호는 비밀',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 3, '쉽게 돈 벌 수 있다는 말은 위험', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar'), 4, '의심되면 바로 행동하기',         NOW(), NOW());


-- ============================================================
-- S4. seminar_slide_points (섹션당 1개 = 24개)
-- ============================================================
INSERT INTO seminar_slide_points (id, section_id, display_order, header, description, created_at, updated_at) VALUES
-- 1월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=1), 1, '돈은 물건을 살 때 쓰는 것',        NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=2), 1, '필요한 물건을 사기 위해 필요해요',  NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=3), 1, '옛날에는 물건을 서로 바꿨어요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=4), 1, '물건을 쉽게 살 수 있어요',         NULL, NOW(), NOW()),
-- 2월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=1), 1, '돈은 마음대로 다 쓰면 안 돼요',      NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=2), 1, '돈이 부족하면 하나만 선택해요',      NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=3), 1, '돈이 없으면 원하는 것을 못 사요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=4), 1, '먼저 생각하고 돈을 써요',            NULL, NOW(), NOW()),
-- 3월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=1), 1, '꼭 필요한 것부터 사요',               NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=2), 1, '갑자기 사고 싶어도 참아요',           NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=3), 1, '먼저 계획을 세워요',                  NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=4), 1, '내가 쓴 돈을 기록해요',               NULL, NOW(), NOW()),
-- 4월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=1), 1, '내 정보는 나만 사용해요',              NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=2), 1, 'SNS 메시지는 믿으면 안 돼요',          NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=3), 1, '은행, 경찰은 돈을 요구하지 않아요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=4), 1, '혼자 결정하지 말아요',                NULL, NOW(), NOW()),
-- 5월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=1), 1, '카톡으로 돈 요구하면 의심해요',        NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=2), 1, '이상한 링크는 위험해요',               NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=3), 1, '쉽게 빌려주는 돈은 위험해요',          NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=4), 1, '혼자 해결하지 않아요',                NULL, NOW(), NOW()),
-- 6월
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=1), 1, '주민등록증은 매우 중요한 정보예요',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=2), 1, '통장은 나만 사용하는 것',              NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=3), 1, '"돈 쉽게 벌게 해줄게"는 의심하기',    NULL, NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=4), 1, '혼자 판단하지 않기',                  NULL, NOW(), NOW());


-- ============================================================
-- S5. seminar_slide_items (슬라이드 포인트당 3개 = 72개)
-- ============================================================

-- 1월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=1) AND display_order=1), 1, '돈으로 물건을 살 수 있어요',        NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=1) AND display_order=1), 2, '돈이 없으면 물건을 사기 어려워요',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=1) AND display_order=1), 3, '우리는 매일 돈을 사용해요',         NOW(), NOW());

-- 1월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=2) AND display_order=1), 1, '음식, 옷, 물건을 살 수 있어요',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=2) AND display_order=1), 2, '필요한 것을 쉽게 구할 수 있어요',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=2) AND display_order=1), 3, '돈이 있으면 생활이 편해져요',       NOW(), NOW());

-- 1월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=3) AND display_order=1), 1, '물건과 물건을 바꿨어요',                    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=3) AND display_order=1), 2, '내가 원하는 것을 못 구할 수도 있어요',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=3) AND display_order=1), 3, '그래서 불편했어요',                        NOW(), NOW());

-- 1월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=4) AND display_order=1), 1, '원하는 물건을 바로 살 수 있어요', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=4) AND display_order=1), 2, '물건을 찾기 쉬워요',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-1m-4w-seminar') AND display_order=4) AND display_order=1), 3, '생활이 더 편해져요',              NOW(), NOW());

-- 2월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=1) AND display_order=1), 1, '내가 가진 돈이 있어요',        NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=1) AND display_order=1), 2, '돈보다 많이 쓰면 안 돼요',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=1) AND display_order=1), 3, '돈 안에서 써야 해요',           NOW(), NOW());

-- 2월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=2) AND display_order=1), 1, '영화, 게임, 음식 중 고르기',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=2) AND display_order=1), 2, '다 하고 싶어도 하나만 선택',     NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=2) AND display_order=1), 3, '돈에 맞게 고르기',              NOW(), NOW());

-- 2월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=3) AND display_order=1), 1, '음식이나 물건을 못 살 수 있어요',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=3) AND display_order=1), 2, '친구와 놀기 어려울 수 있어요',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=3) AND display_order=1), 3, '불편해져요',                       NOW(), NOW());

-- 2월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=4) AND display_order=1), 1, '무엇을 살지 먼저 생각', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=4) AND display_order=1), 2, '필요한 것부터 사기',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-2m-4w-seminar') AND display_order=4) AND display_order=1), 3, '돈을 아껴 쓰기',        NOW(), NOW());

-- 3월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=1) AND display_order=1), 1, '먹을 것, 생활용품 → 필요',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=1) AND display_order=1), 2, '장난감, 취미 물건 → 나중에', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=1) AND display_order=1), 3, '필요한 것 먼저 사기',       NOW(), NOW());

-- 3월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=2) AND display_order=1), 1, '생각 없이 사면 후회해요',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=2) AND display_order=1), 2, '돈이 금방 없어져요',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=2) AND display_order=1), 3, '한 번 더 생각하고 사요',   NOW(), NOW());

-- 3월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=3) AND display_order=1), 1, '얼마 쓸지 정하기',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=3) AND display_order=1), 2, '음식, 교통, 물건 나누기',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=3) AND display_order=1), 3, '계획 안에서 쓰기',         NOW(), NOW());

-- 3월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=4) AND display_order=1), 1, '언제, 무엇을 샀는지 쓰기', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=4) AND display_order=1), 2, '남은 돈 확인하기',         NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-3m-4w-seminar') AND display_order=4) AND display_order=1), 3, '다음에 더 잘 쓰기',        NOW(), NOW());

-- 4월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=1) AND display_order=1), 1, '주민등록번호, 카드번호는 비밀',          NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=1) AND display_order=1), 2, '친구라도 알려주면 안 돼요',              NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=1) AND display_order=1), 3, '다른 사람이 쓰면 돈이 사라질 수 있어요', NOW(), NOW());

-- 4월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=2) AND display_order=1), 1, '모르는 사람이 돈을 요구함',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=2) AND display_order=1), 2, '급하게 돈 보내라고 함',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=2) AND display_order=1), 3, '대부분 사기일 수 있어요',     NOW(), NOW());

-- 4월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=3) AND display_order=1), 1, '"돈 보내세요" → 사기 가능성', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=3) AND display_order=1), 2, '"계좌 확인해요" → 의심하기',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=3) AND display_order=1), 3, '전화를 끊고 확인하기',        NOW(), NOW());

-- 4월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=4) AND display_order=1), 1, '가족, 선생님에게 물어보기',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=4) AND display_order=1), 2, '은행이나 경찰에 확인하기',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-4m-4w-seminar') AND display_order=4) AND display_order=1), 3, '바로 행동하지 않기',         NOW(), NOW());

-- 5월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=1) AND display_order=1), 1, '"나야, 돈 보내줘" → 바로 믿지 않기',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=1) AND display_order=1), 2, '진짜인지 전화로 확인하기',            NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=1) AND display_order=1), 3, '급하게 보내라고 하면 더 의심하기',    NOW(), NOW());

-- 5월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=2) AND display_order=1), 1, '택배, 이벤트 문자 조심',            NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=2) AND display_order=1), 2, '링크 누르면 돈이 빠질 수 있어요',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=2) AND display_order=1), 3, '모르면 절대 클릭하지 않기',         NOW(), NOW());

-- 5월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=3) AND display_order=1), 1, '"바로 돈 빌려줌" → 의심하기',   NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=3) AND display_order=1), 2, '이자가 매우 높을 수 있음',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=3) AND display_order=1), 3, '나중에 더 많은 돈을 갚아야 함', NOW(), NOW());

-- 5월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=4) AND display_order=1), 1, '부모님, 선생님에게 말하기',           NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=4) AND display_order=1), 2, '경찰(112), 금융기관에 문의',          NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-5m-4w-seminar') AND display_order=4) AND display_order=1), 3, '빠르게 행동하면 피해 줄일 수 있음',  NOW(), NOW());

-- 6월 섹션1
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=1) AND display_order=1), 1, '다른 사람이 카드 만들 수 있음', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=1) AND display_order=1), 2, '내 이름으로 돈을 쓸 수 있음',  NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=1) AND display_order=1), 3, '범죄에 사용될 수 있음',        NOW(), NOW());

-- 6월 섹션2
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=2) AND display_order=1), 1, '통장 빌려주면 범죄에 사용됨',           NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=2) AND display_order=1), 2, '비밀번호 알려주면 돈을 가져갈 수 있음', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=2) AND display_order=1), 3, '절대 다른 사람에게 주지 않기',          NOW(), NOW());

-- 6월 섹션3
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=3) AND display_order=1), 1, '통장 빌려주면 돈 준다고 함',      NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=3) AND display_order=1), 2, '대부분 사기일 가능성 높음',       NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=3) AND display_order=1), 3, '나도 피해자가 될 수 있음',        NOW(), NOW());

-- 6월 섹션4
INSERT INTO seminar_slide_items (id, slide_point_id, display_order, content, created_at, updated_at) VALUES
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=4) AND display_order=1), 1, '가족, 어른에게 말하기',    NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=4) AND display_order=1), 2, '경찰(112), 금융기관 연락', NOW(), NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), (SELECT id FROM seminar_slide_points WHERE section_id=(SELECT id FROM seminar_sections WHERE episode_id=(SELECT id FROM episodes WHERE episode_key='episode-6m-4w-seminar') AND display_order=4) AND display_order=1), 3, '전화를 끊고 확인하기',     NOW(), NOW());
