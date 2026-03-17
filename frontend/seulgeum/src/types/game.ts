export type GamePhase = 'idle' | 'intro' | 'playing' | 'ended';
export type Gender = 'male' | 'female';

// ──────────────────────────────────────────────────────────
// 게임 진행 서브 페이즈
// ──────────────────────────────────────────────────────────
export type GameSubPhase =
  | 'quiz'           // 2~6월 0주차 퀴즈
  | 'episode'        // 1~3주차 에피소드 대화/지문
  | 'choice'         // 선택지 표시
  | 'choice-result'  // 선택 결과 대화
  | 'learning'       // 4주차 학습 내용
  | 'week-complete'  // 주차 완료 화면
  | 'month-complete';// 월 완료 화면 (다음 달로 넘어가기 전)

// ──────────────────────────────────────────────────────────
// 공통 - 대화 한 줄
// ──────────────────────────────────────────────────────────
export type DialogueLine = {
  speaker: string;   // '나' | '엄마' | 'Mike' | '내레이터' 등
  text: string;
  avatarUrl?: string;
};

// ──────────────────────────────────────────────────────────
// 에피소드 (2-1 응답)
// ──────────────────────────────────────────────────────────
export type Choice = {
  choiceId: number;
  label: string;   // 버튼에 표시되는 짧은 텍스트 (예: "20만원 소비")
  description: string; // 선택지 설명 (예: "새로 나온 버즈 기능도...")
  cost: number;        // 0 이면 지출 없음, 음수면 지출
};

export type EpisodeContent = {
  episodeId: number;
  week: number;       // 0 (인트로, 선택지 없음) | 1 | 2 | 3
  title: string;      // 에피소드 제목 (예: "이어폰 분실")
  dialogues: DialogueLine[];
  choices?: Choice[]; // undefined 또는 빈 배열이면 인트로 에피소드 (선택지 없음)
};

// ──────────────────────────────────────────────────────────
// 선택 결과 (2-2 응답)
// ──────────────────────────────────────────────────────────
export type ChoiceResult = {
  choiceId: number;
  dialogues: DialogueLine[];
  cost: number;
};

// ──────────────────────────────────────────────────────────
// 퀴즈 (2~6월 0주차)
// ──────────────────────────────────────────────────────────
export type Quiz = {
  quizId: number;
  question: string;
  options: string[];   // 보기 배열
};

export type QuizAnswerResult = {
  quizId: number;
  correct: boolean;
  explanation?: string; // 오답 시만 반환
};

// ──────────────────────────────────────────────────────────
// 4주차 학습 내용 (2-3 응답)
// ──────────────────────────────────────────────────────────
export type LearningSection = {
  heading: string;
  body: string;
};

export type LearningContent = {
  month: number;
  title: string;
  sections: LearningSection[];
};

// ──────────────────────────────────────────────────────────
// 게임 세션 (이어서하기 응답)
// ──────────────────────────────────────────────────────────
export type GameSession = {
  sessionId: string;
  month: number;          // 1~6
  week: number;           // 0~4
  episodeIndex: number;   // 0~2 (현재 진행 중인 에피소드)
  isWeekCompleted: boolean;
  totalSavings: number;   // 현재까지 누적 저축액
};
