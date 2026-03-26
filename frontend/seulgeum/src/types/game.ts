// ──────────────────────────────────────────────────────────
// UI / Store 레벨 타입
// ──────────────────────────────────────────────────────────
export type GamePhase = 'idle' | 'intro' | 'playing' | 'ended';
/** 백엔드 Gender enum (MAN / WOMAN) */
export type Gender = 'MAN' | 'WOMAN';

export type GameSubPhase =
  | 'prologue'        // 새 게임: 프롤로그 재생
  | 'quiz'            // 0주차 퀴즈 문항 진행
  | 'quiz-result'     // 퀴즈 결과 요약 화면
  | 'episode-title'   // STORY 에피소드 타이틀 화면
  | 'episode'         // 1~3주차 씬/대사 재생
  | 'choice'          // 선택지 표시
  | 'choice-result'   // 선택 결과 대사
  | 'learning'        // 4주차 세미나 내용
  | 'week-complete';  // 주차 완료 인터스티셜

// ──────────────────────────────────────────────────────────
// API 응답 타입 — 서버에서 받는 그대로의 구조
// ──────────────────────────────────────────────────────────

/** 소셜 로그인 응답 */
export interface ApiLoginResponse {
  accessToken: string;
  memberId: string;
  name: string;
  email: string;
  hasActiveSession: boolean;
}

/** 메인 페이지 세션 정보 조회 응답 */
export interface ApiActiveSessionResponse {
  hasActiveSession: boolean;
  session: ApiSessionInfo | null;
}

export interface ApiSessionInfo {
  sessionId: string;
  status: string;
  currentMonth: number;
  currentWeek: number;
  nextMonth: number;
  nextWeek: number;
  balance: number;
}

/**
 * 대화 한 줄 — 에피소드/프롤로그/선택 결과 공통
 * speaker: ME | MOM | FRIEND | PARTNER | NPC | SYSTEM
 */
export interface ApiDialogue {
  dialogueOrder: number;
  speaker: string;
  talk: string;
  characterKey: string | null;
  emotion: string | null;
  sfxKey: string | null;
  backgroundKey: string | null;
  backgroundSubKey: string | null;
}

/** 씬 (배경 + BGM + 대사 목록) */
export interface ApiScene {
  sceneOrder: number;
  backgroundKey: string;
  backgroundSubKey?: string | null;
  bgmKey?: string | null;
  dialogues: ApiDialogue[];
}

/** STORY 에피소드 선택지 */
export interface ApiChoice {
  choiceId: string;
  displayCost: string;
  description: string;
}

/** ChoiceList 컴포넌트용 타입 alias */
export type Choice = ApiChoice;

/** STORY 에피소드 응답 */
export interface ApiStoryResult {
  episodeId: string;
  title: string;
  scenes: ApiScene[];
  choices: ApiChoice[];
}

/** QUIZ 보기 */
export interface ApiQuizChoice {
  choiceId: string;
  choiceText: string;
}

/** QUIZ 문항 */
export interface ApiQuizQuestion {
  questionId: string;
  questionOrder: number;
  questionText: string;
  choices: ApiQuizChoice[];
}

/** QUIZ 에피소드 응답 */
export interface ApiQuizResult {
  episodeId: string;
  title: string;
  questions: ApiQuizQuestion[];
}

/** SEMINAR 슬라이드 아이템 */
export interface ApiSeminarSlideItem {
  id: string;
  displayOrder: number;
  content: string;
}

/** SEMINAR 슬라이드 포인트 */
export interface ApiSeminarSlidePoint {
  id: string;
  displayOrder: number;
  header: string;
  description: string | null;
  slideItems: ApiSeminarSlideItem[];
}

/** SEMINAR 섹션 */
export interface ApiSeminarSection {
  id: string;
  displayOrder: number;
  title: string;
  summary: string | null;
  slidePoints: ApiSeminarSlidePoint[];
}

/** SEMINAR 에피소드 응답 */
export interface ApiSeminarResult {
  episodeId: string;
  seminarTitle: string;
  summary: string | null;
  sections: ApiSeminarSection[];
}

/** 에피소드 조회 통합 응답 (`data` 필드) */
export type ApiEpisodeResponse =
  | { type: 'PROLOGUE'; result: ApiPrologueResponse }
  | { type: 'STORY'; result: ApiStoryResult }
  | { type: 'QUIZ'; result: ApiQuizResult }
  | { type: 'SEMINAR'; result: ApiSeminarResult };

/** 새 게임 세션 생성 응답 - prologue */
export interface ApiPrologueResponse {
  episodeId: string;
  title: string;
  scenes: ApiScene[];
}

/** 새 게임 세션 생성 응답 */
export interface ApiCreateSessionResponse {
  sessionId: string;
  nickname: string;
  gender: Gender;
  prologue: ApiPrologueResponse;
}

/** 선택지 선택 결과 */
export interface ApiChoiceResult {
  balanceDelta: number;
  /** 결과 대사를 모두 표시한 후 UI에 반영해야 하는 잔액 */
  balanceAfter: number;
  resultDialogues: ApiDialogue[];
}

/** 퀴즈 단건 답안 요청 항목 */
export interface ApiQuizAnswerItem {
  questionId: string;
  choiceId: string;
}

/** 퀴즈 단건 답안 제출 응답 */
export interface ApiQuizSingleAnswerResponse {
  isCorrect: boolean;
  description: string;
}

/** 퀴즈 완료 후 로컬에서 집계한 결과 요약 */
export interface ApiQuizAnswerResponse {
  correctCount: number;
  bonusAmount: number;
  balanceAfter: number;
}

/** 세이브 포인트 응답 */
export interface ApiSavePointResponse {
  savedMonth: number;
  savedWeek: number;
  /** null 이면 게임 종료 → 보고서 생성 API 호출 필요 */
  nextMonth: number | null;
  nextWeek: number | null;
  balance: number;
}

// ──────────────────────────────────────────────────────────
// 가계부
// ──────────────────────────────────────────────────────────

/** 가계부 항목 유형 */
export type AccountEntryType = 'INCOME' | 'FIXED_EXPENSE' | 'CHOICE' | 'ADJUSTMENT';

/** 가계부 항목 */
export interface ApiAccountEntry {
  entryId: string;
  entryType: AccountEntryType;
  title: string;
  description: string | null;
  amount: number;
  occurredAt: string;
}

/** 월별 가계부 조회 응답 */
export interface ApiAccountBookResponse {
  month: number;
  currentBalance: number;
  totalIncome: number;
  totalExpense: number;
  entries: ApiAccountEntry[];
}

// ──────────────────────────────────────────────────────────
// 보고서
// ──────────────────────────────────────────────────────────

export type ReportStatus = 'COMPLETED' | 'FAILED_AI_ERROR' | 'FAILED_DATA_ERROR' | 'FAILED';

export interface ApiReportListItem {
  reportId: string;
  sessionId: string;
  endingGrade: string;
  finalBalance: number;
  impulseCount: number;
  fraudCount: number;
  financialBehaviorCount: number;
  reportStatus: ReportStatus;
  createdAt: string;
}

export interface ApiReportListResponse {
  reports: ApiReportListItem[];
}

export interface ApiReportFeedback {
  finKnow: string;
  finAct: string;
  finImpulse: string;
  finCheat: string;
  finAll: string;
}

export interface ApiReportDetail extends ApiReportListItem {
  feedback: ApiReportFeedback;
}

/** 대시보드용 보고서 항목 (최근 7회, 생성일 오름차순) */
export interface ApiDashboardReport {
  reportId: string;
  sessionId: string;
  endingGrade: string;
  finalBalance: number;
  impulseCount: number;
  fraudCount: number;
  financialBehaviorCount: number;
  feedback: { finAll: string };
  createdAt: string;
}

export interface ApiDashboardResponse {
  reports: ApiDashboardReport[];
}
