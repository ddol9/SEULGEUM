/**
 * gameService.mock.ts
 * 시나리오 데이터를 기반으로 한 Mock 구현.
 * API 스펙 확정 후 gameService.ts 내부만 실제 호출로 교체하고 이 파일은 그대로 유지한다.
 */

// Mock 전용 내부 타입 (API 스펙과 별개, 시나리오 데이터 표현용)
interface MockDialogue { speaker: string; text: string; }
interface MockChoice { choiceId: number; label: string; description: string; cost: number; }
interface EpisodeContent { episodeId: number; week: number; title: string; dialogues: MockDialogue[]; choices?: MockChoice[]; }
interface ChoiceResult { choiceId: number; cost: number; dialogues: MockDialogue[]; }
interface Quiz { quizId: number; question: string; options: string[]; }
interface QuizAnswerResult { quizId: number; correct: boolean; explanation?: string; }
interface LearningContent { month: number; title: string; sections: { heading: string; body: string }[]; }
interface GameSession { sessionId: string; month: number; week: number; episodeIndex: number; isWeekCompleted: boolean; totalSavings: number; }

// ─── 응답 지연 시뮬레이션 ────────────────────────────────────
const delay = (ms = 300) => new Promise((r) => setTimeout(r, ms));

// ══════════════════════════════════════════════════════════════
// 에피소드 데이터 (1월 ~ 2월)
// ══════════════════════════════════════════════════════════════

const EPISODES: Record<string, EpisodeContent> = {
  // ── 1월 0주차 인트로 (선택지 없음) ──────────────────────────
  '1-0-0': {
    episodeId: 100,
    week: 0,
    title: '노트북 수난 사건',
    dialogues: [
      { speaker: '내레이터', text: '첫 출근 후 일주일이 지났다. 드디어 첫 월급날이다.' },
      { speaker: '나', text: '와! 드디어 첫 월급이 들어왔네. 정말 뿌듯하다!' },
      { speaker: '내레이터', text: '카페에서 노트북으로 업무 자료를 정리하던 중이었다.' },
      { speaker: '나', text: '잠깐, 이 자료 오늘 안에 마무리해야 하는데...' },
      { speaker: '내레이터', text: '옆 테이블 손님이 지나가다 실수로 커피를 쏟는다.' },
      { speaker: '손님', text: '앗, 죄송합니다!' },
      { speaker: '나', text: '어?! 제 노트북에... 커피가...' },
      { speaker: '내레이터', text: '노트북이 그 자리에서 꺼져버렸다.' },
      { speaker: '나', text: '안 돼... 자료가 다 날아갔어...' },
      { speaker: '나', text: '수리비를 알아봤는데 고치는 것보다 새로 사는 게 낫다고 한다.' },
      { speaker: '나', text: '새 노트북 가격이 120만 원...' },
      { speaker: '나', text: '첫 월급이 들어오자마자 이런 일이 생기다니.' },
      { speaker: '내레이터', text: '나는 생각했다. 앞으로 6개월 동안 매달 20만 원씩 저축하면 120만 원을 모을 수 있다.' },
      { speaker: '나', text: '그래. 도전해 보자. 6개월 동안 매달 20만 원씩 저축해서 새 노트북을 사겠어!' },
      { speaker: '나', text: '이번 달부터 소비 습관을 잘 관리해야겠다.' },
    ],
    // choices 없음 — 인트로 스토리
  },

  // ── 1월 1주차 에피소드 0 ──────────────────────────────────
  '1-1-0': {
    episodeId: 110,
    week: 1,
    title: '이어폰 분실',
    dialogues: [
      { speaker: '내레이터', text: '아침. 출근 준비를 하며 가방을 뒤진다.' },
      { speaker: '나', text: '어… 버즈가 안 보이네.' },
      { speaker: '나', text: '어제 지하철에 사람이 많았는데 그때 잃어버린 것 같은데...' },
      { speaker: '나', text: '출퇴근할 때 음악 듣는 거 좋았는데 조금 아쉽다.' },
      { speaker: '내레이터', text: '버스에서 휴대폰으로 이어폰을 검색한다.' },
      { speaker: '나', text: '새로운 버즈가 나왔네.' },
      { speaker: '나', text: '디자인도 예쁘고 기능도 좋아 보이는데,' },
      { speaker: '나', text: '가격이 20만 원이다.' },
      { speaker: '내레이터', text: '가방에서 줄 이어폰을 발견한다.' },
      { speaker: '나', text: '어, 줄 이어폰도 아직 있다.' },
      { speaker: '나', text: '당장 음악 듣는 데는 문제 없는데...' },
      { speaker: '나', text: '지금 새로 사야 할까?' },
    ],
    choices: [
      { choiceId: 1101, label: '20만원 소비', description: '새로 나온 버즈 기능도 좋다는데 그냥 살까?', cost: -200000 },
      { choiceId: 1102, label: '0원 소비', description: '줄 이어폰도 있으니까 당분간 이걸로 버텨 보자.', cost: 0 },
    ],
  },

  // ── 1월 2주차 에피소드 0 ──────────────────────────────────
  '1-2-0': {
    episodeId: 120,
    week: 2,
    title: '엄마 생일 선물',
    dialogues: [
      { speaker: '내레이터', text: '휴대폰 달력을 보다가 알림을 확인한다.' },
      { speaker: '나', text: '이번 주가 엄마 생일이네.' },
      { speaker: '나', text: '첫 월급을 받았으니 선물을 하고 싶은데,' },
      { speaker: '나', text: '무엇을 사 드리면 좋을까?' },
      { speaker: '내레이터', text: '휴대폰으로 케이크를 검색한다.' },
      { speaker: '나', text: '호텔 케이크가 좋을 것 같다.' },
      { speaker: '나', text: '모양도 예쁘고 화려하네.' },
      { speaker: '나', text: '근데 가격이 15만 원?!' },
      { speaker: '내레이터', text: '다른 케이크도 찾아본다.' },
      { speaker: '나', text: '동네 빵집 케이크도 있네.' },
      { speaker: '나', text: '이건 5만 원이다.' },
      { speaker: '나', text: '어떤 케이크를 사야 할까?' },
    ],
    choices: [
      { choiceId: 1201, label: '호텔 케이크 구매', description: '첫 월급인데 좋은 케이크 사 드리자.', cost: -150000 },
      { choiceId: 1202, label: '동네 케이크 구매', description: '엄마가 좋아할 케이크로 준비하자.', cost: -50000 },
    ],
  },

  // ── 1월 3주차 에피소드 0 ──────────────────────────────────
  '1-3-0': {
    episodeId: 130,
    week: 3,
    title: '스미싱 문자',
    dialogues: [
      { speaker: '내레이터', text: '버스에서 휴대폰 문자 알림을 확인한다.' },
      { speaker: '나', text: '어? 국세청 환급금 문자가 왔네.' },
      { speaker: '나', text: '나라에서 나한테 돈을 다시 돌려준다고? 15만 원이나!' },
      { speaker: '나', text: '링크를 눌러 확인하라고..?' },
      { speaker: '내레이터', text: '회사 자리에서 문자 속 링크를 다시 본다.' },
      { speaker: '나', text: '돈을 빨리 받고 싶은데.' },
      { speaker: '나', text: '하지만 주소가 조금 이상하네.' },
      { speaker: '나', text: '요즘 문자 사기가 많다던데.' },
      { speaker: '내레이터', text: '나는 잠깐 생각한다.' },
      { speaker: '나', text: '확인만 해 볼까?' },
      { speaker: '나', text: '아니면 그냥 삭제할까?' },
      { speaker: '나', text: '어떻게 해야 할까?' },
    ],
    choices: [
      { choiceId: 1301, label: '링크 클릭', description: '확인만 해 보면 되지 않을까?', cost: -150000 },
      { choiceId: 1302, label: '문자 삭제', description: '이상한 문자 같아. 그냥 삭제하자.', cost: 0 },
    ],
  },

  // ── 2월 1주차 에피소드 0 ──────────────────────────────────
  '2-1-0': {
    episodeId: 210,
    week: 1,
    title: '배달 음식 충동 소비',
    dialogues: [
      { speaker: '내레이터', text: '퇴근 후 집에 들어와 냉장고를 연다.' },
      { speaker: '나', text: '오늘 일이 많아서 정말 피곤하다.' },
      { speaker: '나', text: '냉장고에 어제 먹다 남은 불고기가 있다.' },
      { speaker: '나', text: '데워 먹으면 저녁 해결할 수 있다.' },
      { speaker: '나', text: '엄마가 오늘 안에는 꼭 먹으라고 했었는데..' },
      { speaker: '나', text: '음.. 근데 오늘 하루종일 치킨이 너무 먹고 싶었는데…' },
      { speaker: '내레이터', text: '휴대폰 배달 앱 알림이 뜬다.' },
      { speaker: '나', text: '치킨 할인 이벤트라고 한다.' },
      { speaker: '나', text: '노릇노릇한 치킨 사진을 보니까 너무 맛있어 보인다.' },
      { speaker: '나', text: '가격이 2만 원이다.' },
      { speaker: '나', text: '오늘 하루 많이 힘들었는데, 나에게 주는 상으로 그냥 치킨 시켜먹을까?' },
      { speaker: '내레이터', text: '나는 불고기와 치킨을 번갈아 생각한다.' },
      { speaker: '나', text: '집에 음식이 이미 있는데 어떻게 하지?' },
      { speaker: '나', text: '치킨이 더 맛있을 것 같긴 한데.. 그래도 엄마가 챙겨주신 불고기 먼저 먹어야 되나' },
      { speaker: '나', text: '음… 어떻게 할까?' },
    ],
    choices: [
      { choiceId: 2101, label: '치킨 주문', description: '오늘 힘들었으니 그냥 시켜 먹자.', cost: -20000 },
      { choiceId: 2102, label: '집에 있는 불고기 먹기', description: '오늘까지 먹으라고 했으니까 집에 있는 음식 먼저 먹자.', cost: 0 },
    ],
  },

  // ── 2월 2주차 에피소드 0 ──────────────────────────────────
  '2-2-0': {
    episodeId: 220,
    week: 2,
    title: '회식 후 2차',
    dialogues: [
      { speaker: '내레이터', text: '회사 회식이 끝나고 가게 밖으로 나온다.' },
      { speaker: '나', text: '오늘 회식 너무 좋았다! 음식도 많이 먹고, 너무 재미있었어.' },
      { speaker: '동료', text: '오늘 회식 너무 즐겁네요! 다른 술집 가서 더 마시고 갈까요?' },
      { speaker: '동료', text: '근처에 아는 곳 있어요! 얼른 가요! OO씨도 같이 갈거죠?' },
      { speaker: '내레이터', text: '핸드폰을 꺼내 시간을 확인한다.' },
      { speaker: '나', text: '2차 가면 돈을 더 써야 되는데..' },
      { speaker: '나', text: '그리고 시간이 너무 늦어서 지금 집에 안 가면 택시 타고 가야 해' },
      { speaker: '동료', text: 'OO씨? 같이 갈 거예요?' },
      { speaker: '나', text: '재미있어서 더 놀고 싶지만, 택시 타면 택시비가 많이 나올텐데..' },
      { speaker: '나', text: '어떻게 할까?' },
    ],
    choices: [
      { choiceId: 2201, label: '2차 참여', description: '오늘은 같이 가서 더 놀자.', cost: -50000 },
      { choiceId: 2202, label: '집으로 귀가', description: '오늘은 여기까지 하고 집에 가자.', cost: 0 },
    ],
  },

  // ── 2월 3주차 에피소드 0 ──────────────────────────────────
  '2-3-0': {
    episodeId: 230,
    week: 3,
    title: '로맨스 스캠(채팅)',
    dialogues: [
      { speaker: '내레이터', text: '집에서 SNS 메시지를 확인한다.' },
      { speaker: 'Mike', text: '프로필을 보고 인사했어요.' },
      { speaker: 'Mike', text: '당신은 따뜻한 사람 같아요.' },
      { speaker: '나', text: '응? 누구지? 처음 보는 사람인데 되게 친절하다' },
      { speaker: '내레이터', text: '며칠 동안 메시지를 주고받는다.' },
      { speaker: 'Mike', text: '당신을 위해 선물을 준비했어요.' },
      { speaker: 'Mike', text: '시계와 향수를 보냈어요.' },
      { speaker: 'Mike', text: '당신에게 잘 어울릴 것 같아요.' },
      { speaker: '나', text: '누군데 나한테 선물을 보냈다는거지..?' },
      { speaker: '내레이터', text: '메시지가 다시 온다.' },
      { speaker: 'Mike', text: '선물이 한국에 도착했어요.' },
      { speaker: 'Mike', text: '통관비 30만 원만 보내 주세요.' },
      { speaker: '나', text: '통관비를 30만원이나 달라고?' },
      { speaker: '나', text: '나한테 선물 주려는 사람한테 이 정도는 줘야 하는건가?' },
      { speaker: '나', text: '이 돈을 보내야 할까?' },
    ],
    choices: [
      { choiceId: 2301, label: '30만원 송금', description: '일단 선물을 보냈다는데 고마우니까 송금할까?', cost: -300000 },
      { choiceId: 2302, label: '거절', description: '모르는 사람에게 돈을 보낼 수는 없지.', cost: 0 },
    ],
  },
};

// ══════════════════════════════════════════════════════════════
// 선택 결과 데이터
// ══════════════════════════════════════════════════════════════

const CHOICE_RESULTS: Record<number, ChoiceResult> = {
  // 1월 1주차
  1101: {
    choiceId: 1101,
    cost: -200000,
    dialogues: [
      { speaker: '나', text: '결국 버즈를 샀다!' },
      { speaker: '나', text: '노래 소리가 엄청 깨끗하게 들려서 좋은데… 남아있는 돈이 얼마 없네.' },
      { speaker: '나', text: '조금 아쉽다.' },
    ],
  },
  1102: {
    choiceId: 1102,
    cost: 0,
    dialogues: [
      { speaker: '나', text: '줄 이어폰으로 음악을 듣는데 생각보다 괜찮다.' },
      { speaker: '나', text: '돈을 아껴서 마음이 편해!' },
    ],
  },
  // 1월 2주차
  1201: {
    choiceId: 1201,
    cost: -150000,
    dialogues: [
      { speaker: '엄마', text: '고맙긴 한데… 왜 이렇게 비싼 걸 샀어?' },
      { speaker: '엄마', text: '너 돈도 아껴야 하지 않니?' },
      { speaker: '나', text: '아.. 괜히 너무 비싼 걸 샀나.' },
    ],
  },
  1202: {
    choiceId: 1202,
    cost: -50000,
    dialogues: [
      { speaker: '엄마', text: '고맙다!' },
      { speaker: '엄마', text: '내가 좋아하는 케이크야.' },
      { speaker: '나', text: '엄마가 좋아하셔서 다행이에요.' },
    ],
  },
  // 1월 3주차
  1301: {
    choiceId: 1301,
    cost: -150000,
    dialogues: [
      { speaker: '나', text: '링크를 눌러 보자.' },
      { speaker: '나', text: '어? 갑자기 휴대폰이 이상해졌는데?!' },
      { speaker: '나', text: '계좌에서 돈이 빠져나갔어!!' },
    ],
  },
  1302: {
    choiceId: 1302,
    cost: 0,
    dialogues: [
      { speaker: '나', text: '문자를 삭제해야겠다.' },
      { speaker: '나', text: '요즘 이런 사기가 많다던데.' },
      { speaker: '나', text: '앞으로도 조심해야겠다.' },
    ],
  },
  // 2월 1주차
  2101: {
    choiceId: 2101,
    cost: -20000,
    dialogues: [
      { speaker: '나', text: '치킨을 주문했다.' },
      { speaker: '나', text: '아 배부르다!!! 맛있게 먹긴 했는데 조금 남았네.. 좀 아깝다.' },
      { speaker: '나', text: '헉 남은 불고기는 어떻게 해야 되지.. 엄마한테 혼나겠다.' },
    ],
  },
  2102: {
    choiceId: 2102,
    cost: 0,
    dialogues: [
      { speaker: '나', text: '생각보다 맛있는데?? 그냥 불고기 먹기를 잘했네' },
      { speaker: '나', text: '돈도 아꼈고, 엄마랑 약속도 지켰고, 기분 좋다!' },
    ],
  },
  // 2월 2주차
  2201: {
    choiceId: 2201,
    cost: -50000,
    dialogues: [
      { speaker: '나', text: '너무 재미있었다!!!!' },
      { speaker: '나', text: '근데 벌써 새벽 1시네.. 시간이 너무 늦어서 지하철은 안 다니고.. 택시 얼른 타야겠다.' },
      { speaker: '나', text: '택시비가 5만원이나 나왔네????????? 예상한 것 보다 더 많이 나왔잖아..!' },
    ],
  },
  2202: {
    choiceId: 2202,
    cost: 0,
    dialogues: [
      { speaker: '나', text: '죄송하지만 시간이 너무 늦어서 먼저 들어가보겠습니다.' },
      { speaker: '나', text: '휴 다행히 지하철은 아직 탈 수 있네' },
      { speaker: '나', text: '돈도 아끼고 마음 편하다!' },
    ],
  },
  // 2월 3주차
  2301: {
    choiceId: 2301,
    cost: -300000,
    dialogues: [
      { speaker: '나', text: '돈 송금하자!' },
      { speaker: '나', text: '어..? 왜 아무 말도 없지? 선물도 안 오고…' },
      { speaker: '나', text: '어?? 계정이 사라졌네???' },
      { speaker: '나', text: '그럼 나 30만원 그냥 없어진거야? 내 돈 어떡해…' },
    ],
  },
  2302: {
    choiceId: 2302,
    cost: 0,
    dialogues: [
      { speaker: '나', text: '모르는 사람한테 돈을 보내면 안 된다고 들었던 것 같아.' },
      { speaker: '나', text: '휴 더 이상 연락이 없는 것 보니까 역시 이상한 일이었던 것 같아.' },
    ],
  },
};

// ══════════════════════════════════════════════════════════════
// 2월 퀴즈 데이터 (예시)
// ══════════════════════════════════════════════════════════════

const QUIZ_DATA: Record<number, Quiz[]> = {
  2: [
    {
      quizId: 2001,
      question: '다음 중 보이스피싱을 예방하는 가장 좋은 방법은?',
      options: [
        '모르는 번호로 온 전화는 무조건 받지 않는다.',
        '의심스러운 링크는 클릭하지 않고 공식 홈페이지에서 직접 확인한다.',
        '개인정보를 묻는 전화에 친절하게 답한다.',
        '이상한 문자는 가족에게 전달해서 같이 확인한다.',
      ],
    },
    {
      quizId: 2002,
      question: '충동 소비를 줄이는 가장 효과적인 방법은?',
      options: [
        '신용카드 한도를 늘인다.',
        '구매 전 24시간 대기 후 재고민한다.',
        '할인 이벤트가 있을 때 항상 구매한다.',
        '원하는 것은 바로 구매한다.',
      ],
    },
    {
      quizId: 2003,
      question: '로맨스 스캠의 특징은?',
      options: [
        '처음부터 돈을 요구한다.',
        '친절하게 접근 후 신뢰를 쌓은 뒤 금전을 요구한다.',
        '공공기관이라고 주장하며 접근한다.',
        '직접 만남을 먼저 제안한다.',
      ],
    },
  ],
};

const QUIZ_ANSWERS: Record<number, number> = {
  2001: 1, // 정답 index
  2002: 1,
  2003: 1,
};

// ══════════════════════════════════════════════════════════════
// 4주차 학습 내용 (1월, 2월)
// ══════════════════════════════════════════════════════════════

const LEARNING_DATA: Record<number, LearningContent> = {
  1: {
    month: 1,
    title: '1월 학습 정리 — 소비 판단과 스미싱',
    sections: [
      {
        heading: '충동 소비 줄이기',
        body: '필요한 것과 원하는 것을 구분하세요. 구매 전 "지금 당장 필요한가?"를 한 번 더 생각하면 불필요한 지출을 줄일 수 있어요.',
      },
      {
        heading: '스미싱(Smishing)이란?',
        body: '문자 메시지(SMS)와 피싱(Phishing)의 합성어로, 악성 링크가 포함된 문자를 통해 개인 정보나 돈을 탈취하는 사기입니다.',
      },
      {
        heading: '스미싱 대응법',
        body: '① 의심스러운 링크는 클릭하지 마세요.\n② 공공기관은 문자로 링크를 보내지 않습니다.\n③ 이미 클릭했다면 스마트폰을 비행기 모드로 전환 후 통신사에 신고하세요.',
      },
    ],
  },
  2: {
    month: 2,
    title: '2월 학습 정리 — 충동 소비와 로맨스 스캠',
    sections: [
      {
        heading: '충동 소비 패턴 알아보기',
        body: '감정적으로 힘들 때, 할인 행사, SNS 광고 등은 충동 소비를 유발합니다. 지출 일기를 쓰면 패턴을 파악하는 데 도움이 됩니다.',
      },
      {
        heading: '로맨스 스캠이란?',
        body: '온라인에서 친분을 쌓은 뒤 금전을 요구하는 사기입니다. 처음엔 선물이나 호감 표현으로 신뢰를 쌓고, 이후 통관비·투자·긴급 상황 등을 이유로 돈을 요구합니다.',
      },
      {
        heading: '로맨스 스캠 예방',
        body: '① 온라인에서 만난 모르는 사람에게 절대 돈을 보내지 마세요.\n② 영상통화로 신원 확인을 요청하세요.\n③ 주변 사람에게 상황을 공유하세요.',
      },
    ],
  },
};

// ══════════════════════════════════════════════════════════════
// Mock API 구현체
// ══════════════════════════════════════════════════════════════

export async function mockCreateSession(_params: {
  nickname: string;
  gender: 'male' | 'female';
}): Promise<GameSession> {
  await delay();
  return {
    sessionId: `session-${Date.now()}`,
    month: 1,
    week: 0,  // 1월은 0주차 인트로부터 시작
    episodeIndex: 0,
    isWeekCompleted: false,
    totalSavings: 0,
  };
}

export async function mockResumeSession(): Promise<GameSession> {
  await delay();
  // localStorage에서 진행 상황 불러오기 (실제 API 연동 전 임시 구현)
  const saved = localStorage.getItem('seulgeum-game-progress');
  if (saved) {
    return JSON.parse(saved) as GameSession;
  }
  return {
    sessionId: `session-resume-${Date.now()}`,
    month: 1,
    week: 2,
    episodeIndex: 0,
    isWeekCompleted: false,
    totalSavings: 50000,
  };
}

export async function mockGetEpisode(params: {
  month: number;
  week: number;
  episodeIndex: number;
}): Promise<EpisodeContent> {
  await delay();
  const key = `${params.month}-${params.week}-${params.episodeIndex}`;
  const episode = EPISODES[key];
  if (!episode) {
    throw new Error(`에피소드 데이터 없음: ${key}`);
  }
  return episode;
}

export async function mockPostChoice(params: {
  episodeId: number;
  choiceId: number;
}): Promise<ChoiceResult> {
  await delay();
  const result = CHOICE_RESULTS[params.choiceId];
  if (!result) {
    throw new Error(`선택 결과 데이터 없음: choiceId=${params.choiceId}`);
  }
  return result;
}

export async function mockGetQuizList(month: number): Promise<Quiz[]> {
  await delay();
  return QUIZ_DATA[month] ?? [];
}

export async function mockPostQuizAnswer(params: {
  quizId: number;
  selectedIndex: number;
}): Promise<QuizAnswerResult> {
  await delay();
  const correct = QUIZ_ANSWERS[params.quizId] === params.selectedIndex;
  return {
    quizId: params.quizId,
    correct,
    explanation: correct
      ? undefined
      : '정답은 두 번째 보기입니다. 의심스러운 상황에선 항상 공식 경로로 확인하세요.',
  };
}

export async function mockGetLearningContent(month: number): Promise<LearningContent> {
  await delay();
  const content = LEARNING_DATA[month];
  if (!content) {
    return {
      month,
      title: `${month}월 학습 내용`,
      sections: [{ heading: '준비 중', body: '이 달의 학습 내용은 준비 중입니다.' }],
    };
  }
  return content;
}

export async function mockCompleteWeek(params: { month: number; week: number }): Promise<void> {
  await delay(100);
  // 이어서하기를 위한 진행 상황 로컬 저장 (실제 API 연동 전 임시)
  const current = localStorage.getItem('seulgeum-game-progress');
  const session: GameSession = current
    ? JSON.parse(current)
    : { sessionId: 'mock', month: 1, week: 1, episodeIndex: 0, isWeekCompleted: false, totalSavings: 0 };
  localStorage.setItem(
    'seulgeum-game-progress',
    JSON.stringify({ ...session, month: params.month, week: params.week, isWeekCompleted: true }),
  );
}
