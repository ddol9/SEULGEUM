import { create } from 'zustand';
import type {
  GamePhase,
  GameSubPhase,
  Gender,
  EpisodeContent,
  ChoiceResult,
  Quiz,
  QuizAnswerResult,
  LearningContent,
} from '@/types/game';
import * as gameService from '@/services/gameService.ts';

// ──────────────────────────────────────────────────────────
// Intro 헬퍼 (기존 유지)
// ──────────────────────────────────────────────────────────

// introStep 구조:
// 0 = 이름 설정
// 1 = 성별 설정
// 2~9 = 스토리 슬라이드 0~7 (총 8장)
const TOTAL_STEPS = 10;

export const INTRO_SLIDE_COUNT = 8;

export function getIntroKind(step: number): 'name' | 'gender' | 'slide' {
  if (step === 0) return 'name';
  if (step === 1) return 'gender';
  return 'slide';
}

export function getSlideIndex(introStep: number): number {
  return introStep - 2;
}

// ──────────────────────────────────────────────────────────
// State / Actions 인터페이스
// ──────────────────────────────────────────────────────────

interface GameState {
  // ── Intro 단계 ──
  phase: GamePhase;
  introStep: number;
  characterName: string;
  gender: Gender | null;

  // ── Playing 단계 ──
  sessionId: string | null;
  month: number;           // 1~6
  week: number;            // 0~4
  episodeIndex: number;    // 0~2 (한 주차 안에서 몇 번째 에피소드)
  subPhase: GameSubPhase;
  totalSavings: number;    // 누적 저축액

  // 에피소드
  currentEpisode: EpisodeContent | null;
  choiceResult: ChoiceResult | null;

  // 퀴즈
  quizList: Quiz[];
  currentQuizIndex: number;
  lastQuizResult: QuizAnswerResult | null;

  // 4주차 학습
  learningContent: LearningContent | null;

  // 로딩/에러
  isLoading: boolean;
  error: string | null;
}

interface GameActions {
  // ── Intro ──
  startIntro: () => void;
  nextStep: () => void;
  setCharacterName: (name: string) => void;
  setGender: (gender: Gender) => void;
  resetGame: () => void;

  // ── 게임 시작 ──
  startNewGame: () => Promise<void>;
  resumeGame: () => Promise<void>;

  // ── 에피소드 ──
  loadEpisode: () => Promise<void>;
  submitChoice: (choiceId: number) => Promise<void>;
  advanceAfterChoiceResult: () => void;

  // ── 퀴즈 ──
  loadQuiz: () => Promise<void>;
  submitQuizAnswer: (selectedIndex: number) => Promise<void>;
  nextQuiz: () => void;
  clearQuizResult: () => void;

  // ── 학습 ──
  loadLearning: () => Promise<void>;

  // ── 주차 완료 ──
  completeWeekAndAdvance: () => Promise<void>;
}

// ──────────────────────────────────────────────────────────
// 초기 상태
// ──────────────────────────────────────────────────────────

const initialState: GameState = {
  phase: 'idle',
  introStep: 0,
  characterName: '',
  gender: null,

  sessionId: null,
  month: 1,
  week: 0,  // 1월은 0주차 인트로부터 시작
  episodeIndex: 0,
  subPhase: 'episode',
  totalSavings: 0,

  currentEpisode: null,
  choiceResult: null,

  quizList: [],
  currentQuizIndex: 0,
  lastQuizResult: null,

  learningContent: null,

  isLoading: false,
  error: null,
};

// ──────────────────────────────────────────────────────────
// Store
// ──────────────────────────────────────────────────────────

export const useGameStore = create<GameState & GameActions>()((set, get) => ({
  ...initialState,

  // ── Intro 액션 ──────────────────────────────────────────

  startIntro: () => set({ phase: 'intro', introStep: 0 }),

  nextStep: () => {
    const { introStep } = get();
    if (introStep + 1 >= TOTAL_STEPS) {
      // 인트로 슬라이드 다 봤으면 새 게임 시작
    } else {
      set({ introStep: introStep + 1 });
    }
  },

  setCharacterName: (name) => set({ characterName: name }),
  setGender: (gender) => set({ gender }),

  resetGame: () => set({ ...initialState }),

  // ── 게임 시작 ────────────────────────────────────────────

  startNewGame: async () => {
    const { characterName, gender } = get();
    set({ isLoading: true, error: null });
    try {
      const session = await gameService.createSession({
        nickname: characterName,
        gender: gender ?? 'female',
      });
      set({
        sessionId: session.sessionId,
        month: session.month,
        week: session.week,
        episodeIndex: session.episodeIndex,
        totalSavings: session.totalSavings,
        phase: 'playing',
        subPhase: 'episode',
        isLoading: false,
      });
      // 첫 에피소드 바로 로드
      await get().loadEpisode();
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  resumeGame: async () => {
    set({ isLoading: true, error: null });
    try {
      const session = await gameService.resumeSession();
      const { month, week, isWeekCompleted, episodeIndex, totalSavings } = session;

      let subPhase: GameSubPhase = 'episode';

      if (isWeekCompleted && week === 3) {
        subPhase = 'learning'; // 3주차 완료 → 4주차 학습
      } else if (isWeekCompleted) {
        subPhase = 'week-complete';
      } else if (week === 0 && month > 1) {
        subPhase = 'quiz'; // 2~6월 0주차 → 퀴즈
      } else {
        subPhase = 'episode';
      }

      set({
        sessionId: session.sessionId,
        month,
        week,
        episodeIndex,
        totalSavings,
        phase: 'playing',
        subPhase,
        isLoading: false,
      });

      if (subPhase === 'quiz') await get().loadQuiz();
      else if (subPhase === 'learning') await get().loadLearning();
      else if (subPhase === 'episode') await get().loadEpisode();
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  // ── 에피소드 ─────────────────────────────────────────────

  loadEpisode: async () => {
    const { month, week, episodeIndex } = get();
    set({ isLoading: true, error: null, currentEpisode: null });
    try {
      const episode = await gameService.getEpisode({ month, week, episodeIndex });
      set({ currentEpisode: episode, subPhase: 'episode', isLoading: false });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  submitChoice: async (choiceId: number) => {
    const { currentEpisode } = get();
    if (!currentEpisode) return;
    set({ isLoading: true, error: null });
    try {
      const result = await gameService.postChoice({
        episodeId: currentEpisode.episodeId,
        choiceId,
      });
      set({
        choiceResult: result,
        totalSavings: get().totalSavings + result.cost,
        subPhase: 'choice-result',
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  advanceAfterChoiceResult: () => {
    const { episodeIndex } = get();
    // 현재 mock 데이터는 주차당 에피소드 1개 (index 0)
    const EPISODES_PER_WEEK = 1;
    const isLastEpisodeOfWeek = episodeIndex >= EPISODES_PER_WEEK - 1;

    if (isLastEpisodeOfWeek) {
      // 마지막 에피소드였으면 주차 완료 처리
      set({ subPhase: 'week-complete' });
    } else {
      // 다음 에피소드로 이동
      set((state) => ({
        episodeIndex: state.episodeIndex + 1,
        choiceResult: null,
        subPhase: 'episode',
      }));
      get().loadEpisode();
    }
  },

  // ── 퀴즈 ────────────────────────────────────────────────

  loadQuiz: async () => {
    const { month } = get();
    set({ isLoading: true, error: null, quizList: [], currentQuizIndex: 0, lastQuizResult: null });
    try {
      const quizList = await gameService.getQuizList(month);
      set({ quizList, subPhase: 'quiz', isLoading: false });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  submitQuizAnswer: async (selectedIndex: number) => {
    const { quizList, currentQuizIndex } = get();
    const quiz = quizList[currentQuizIndex];
    if (!quiz) return;
    set({ isLoading: true, error: null });
    try {
      const result = await gameService.postQuizAnswer({
        quizId: quiz.quizId,
        selectedIndex,
      });
      set({ lastQuizResult: result, isLoading: false });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  clearQuizResult: () => {
    set({ lastQuizResult: null });
  },

  nextQuiz: () => {
    const { currentQuizIndex, quizList } = get();
    if (currentQuizIndex + 1 >= quizList.length) {
      // 퀴즈 전부 완료 → 1주차 에피소드로
      set({ subPhase: 'episode', week: 1, episodeIndex: 0, lastQuizResult: null });
      get().loadEpisode();
    } else {
      set({ currentQuizIndex: currentQuizIndex + 1, lastQuizResult: null });
    }
  },

  // ── 4주차 학습 ───────────────────────────────────────────

  loadLearning: async () => {
    const { month } = get();
    set({ isLoading: true, error: null, learningContent: null });
    try {
      const content = await gameService.getLearningContent(month);
      set({ learningContent: content, subPhase: 'learning', isLoading: false });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  // ── 주차 완료 + 다음 흐름 결정 ──────────────────────────

  completeWeekAndAdvance: async () => {
    const { month, week } = get();
    set({ isLoading: true, error: null });
    try {
      await gameService.completeWeek({ month, week });

      if (week === 3) {
        // 3주차 완료 → 4주차 학습
        set({ week: 4, episodeIndex: 0, choiceResult: null, isLoading: false });
        await get().loadLearning();
      } else if (week === 4) {
        // 4주차 학습 완료 → 다음 달
        const nextMonth = month + 1;
        if (nextMonth > 6) {
          set({ phase: 'ended', isLoading: false });
        } else {
          set({ month: nextMonth, week: 0, episodeIndex: 0, choiceResult: null, isLoading: false });
          if (nextMonth > 1) {
            // 2~6월은 0주차 퀴즈
            await get().loadQuiz();
          } else {
            // 1월은 바로 1주차 에피소드
            set({ week: 1 });
            await get().loadEpisode();
          }
        }
      } else {
        // 0~2주차 완료 → 다음 주차 에피소드로 바로 이동
        set({ week: week + 1, episodeIndex: 0, choiceResult: null, isLoading: false });
        await get().loadEpisode();
      }
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },
}));
