import { create } from 'zustand';
import type {
  GamePhase,
  GameSubPhase,
  Gender,
  ApiScene,
  ApiStoryResult,
  ApiChoiceResult,
  ApiQuizResult,
  ApiQuizSingleAnswerResponse,
  ApiQuizAnswerResponse,
  ApiSeminarResult,
} from '@/types/game';
import * as gameService from '@/services/gameService';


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

interface GameState {
  // ?? Intro ?④퀎 ??
  phase: GamePhase;
  introStep: number;
  characterName: string;
  gender: Gender | null;

  // ?? Playing ?④퀎 ??
  sessionId: string | null;
  month: number;
  week: number;
  /** ?꾩옱 ?쒖젏???붿븸 */
  balance: number;

  // ?? ?꾨·濡쒓렇 (??寃뚯엫 ?쒖옉 ?쒕쭔) ??
  prologueScenes: ApiScene[];

  // ?? ?ㅽ넗由??먰뵾?뚮뱶 ??
  currentEpisode: ApiStoryResult | null;
  choiceResult: ApiChoiceResult | null;
  /**
   * submitChoice ???쒕쾭?먯꽌 諛쏆? balanceAfter.
   * 寃곌낵 ??щ? 紐⑤몢 蹂댁뿬以 ??completeChoiceResult() ?먯꽌 balance ??諛섏쁺.
   */
  pendingBalance: number | null;

  // ?? ?댁쫰 ??
  currentQuiz: ApiQuizResult | null;
  quizSummary: ApiQuizAnswerResponse | null;
  /** 퀴즈 진행 중 맞힌 문항 수 (로컬 집계) */
  quizCorrectCount: number;

  // ?? ?몃?????
  currentSeminar: ApiSeminarResult | null;

  // ?? ?ㅼ쓬 ?대룞 ?꾩튂 (savePoint ?묐떟?먯꽌 諛쏆븘 ??? ??
  nextMonth: number | null;
  nextWeek: number | null;

  subPhase: GameSubPhase;
  isLoading: boolean;
  /** 게임 종료 후 보고서 생성 API 호출 진행 중 여부 */
  isGeneratingReport: boolean;
  error: string | null;
}

interface GameActions {
  // ?? Intro ??
  startIntro: () => void;
  nextStep: () => void;
  setCharacterName: (name: string) => void;
  setGender: (gender: Gender) => void;
  resetGame: () => void;

  // ?? 寃뚯엫 ?쒖옉 / ?댁뼱?섍린 ??
  startNewGame: () => Promise<void>;
  resumeGame: () => Promise<void>;

  // ?? ?꾨·濡쒓렇 ??
  completePrologue: () => Promise<void>;

  // ?? ?먰뵾?뚮뱶 濡쒕뱶 ??
  loadEpisode: (month: number, week: number) => Promise<void>;

  // ?? ?ㅽ넗由???
  // 에피소드 타이틀 → 본편 진입
  startEpisode: () => void;

  advanceToChoice: () => void;
  submitChoice: (choiceId: string) => Promise<void>;
  completeChoiceResult: () => Promise<void>;

  // ?? ?댁쫰 ??
  submitQuizAnswer: (questionId: string, choiceId: string, isFirstAttempt?: boolean) => Promise<ApiQuizSingleAnswerResponse | null>;
  finalizeQuiz: () => void;
  advanceFromQuizResult: () => Promise<void>;

  // ?? ?몃?????
  completeLearning: () => Promise<void>;

  // ?? 二쇱감 ?꾨즺 ??
  goToNext: () => Promise<void>;
}

const initialState: GameState = {
  phase: 'idle',
  introStep: 0,
  characterName: '',
  gender: null,

  sessionId: null,
  month: 1,
  week: 1,
  balance: 0,

  prologueScenes: [],

  currentEpisode: null,
  choiceResult: null,
  pendingBalance: null,

  currentQuiz: null,
  quizSummary: null,
  quizCorrectCount: 0,

  currentSeminar: null,

  nextMonth: null,
  nextWeek: null,

  subPhase: 'episode',

  isLoading: false,
  isGeneratingReport: false,
  error: null,
};

// ==========================================
// Store
// ==========================================
export const useGameStore = create<GameState & GameActions>()((set, get) => ({
  ...initialState,

  startIntro: () => set({ phase: 'intro', introStep: 0 }),

  nextStep: () => {
    const { introStep } = get();
    if (introStep + 1 < TOTAL_STEPS) {
      set({ introStep: introStep + 1 });
    }
  },

  setCharacterName: (name) => set({ characterName: name }),
  setGender: (gender) => set({ gender }),

  resetGame: () => set({ ...initialState }),

  startNewGame: async () => {
    const { characterName, gender } = get();
    set({ isLoading: true, error: null });
    try {
      const session = await gameService.createSession(
        characterName,
        gender ?? 'WOMAN',
      );
      set({
        sessionId: session.sessionId,
        month: 1,
        week: 0,
        balance: 0,
        prologueScenes: session.prologue.scenes,
        phase: 'playing',
        subPhase: 'prologue',
        currentEpisode: null,
        choiceResult: null,
        pendingBalance: null,
        currentQuiz: null,
      
  quizCorrectCount: 0,
        currentSeminar: null,
        nextMonth: null,
        nextWeek: null,
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  resumeGame: async () => {
    set({ isLoading: true, error: null });
    try {
      const resp = await gameService.getActiveSession();
      if (!resp.session) {
        set({ isLoading: false });
        return;
      }
      const { sessionId, currentMonth, currentWeek, balance } = resp.session;
      set({
        sessionId,
        month: currentMonth,
        week: currentWeek,
        balance,
        phase: 'playing',
        prologueScenes: [],
        currentEpisode: null,
        choiceResult: null,
        pendingBalance: null,
        currentQuiz: null,
      
  quizCorrectCount: 0,
        currentSeminar: null,
        nextMonth: null,
        nextWeek: null,
        isLoading: false,
      });
      await get().loadEpisode(currentMonth, currentWeek);
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  completePrologue: async () => {
    const { sessionId } = get();
    if (!sessionId) return;
    set({ isLoading: true, error: null });
    try {
      // 프롤로그 완료 시 1월 0주차로 세이브포인트 저장
      // (재접속 시 프롤로그부터 다시 시작하지 않도록)
      const sp = await gameService.savePoint(sessionId);
      set({ balance: sp.balance, isLoading: false });
      await get().loadEpisode(sp.nextMonth ?? 1, sp.nextWeek ?? 1);
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  loadEpisode: async (month: number, week: number) => {
    const { sessionId } = get();
    if (!sessionId) return;
    set({
      isLoading: true,
      error: null,
      month,
      week,
      currentEpisode: null,
      choiceResult: null,
      pendingBalance: null,
      currentQuiz: null,
      quizCorrectCount: 0,
      currentSeminar: null,
    });
    try {
      const resp = await gameService.getEpisode(sessionId, month, week);
      if (resp.type === 'PROLOGUE') {
        set({ prologueScenes: resp.result.scenes, subPhase: 'prologue', isLoading: false });
      } else if (resp.type === 'STORY') {
        set({ currentEpisode: resp.result, subPhase: 'episode-title', isLoading: false });
      } else if (resp.type === 'QUIZ') {
        set({ currentQuiz: resp.result, subPhase: 'quiz', isLoading: false });
      } else {
        set({ currentSeminar: resp.result, subPhase: 'learning', isLoading: false });
      }
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  startEpisode: () => set({ subPhase: 'episode' }),
  advanceToChoice: () => set({ subPhase: 'choice' }),

  submitChoice: async (choiceId: string) => {
    const { sessionId, currentEpisode } = get();
    if (!sessionId || !currentEpisode) return;
    set({ isLoading: true, error: null });
    try {
      const result = await gameService.submitChoice(
        sessionId,
        currentEpisode.episodeId,
        choiceId,
      );
      set({
        choiceResult: result,
        pendingBalance: result.balanceAfter,
        subPhase: 'choice-result',
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  completeChoiceResult: async () => {
    const { sessionId, pendingBalance } = get();
    if (!sessionId) return;
    if (pendingBalance !== null) {
      set({ balance: pendingBalance, pendingBalance: null });
    }
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId);
      set({
        balance: sp.balance,
        nextMonth: sp.nextMonth,
        nextWeek: sp.nextWeek,
        subPhase: 'week-complete',
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  submitQuizAnswer: async (questionId: string, choiceId: string, isFirstAttempt = true) => {
    const { sessionId, currentQuiz } = get();
    if (!sessionId || !currentQuiz) return null;
    try {
      const result = await gameService.submitQuizAnswer(
        sessionId,
        currentQuiz.episodeId,
        questionId,
        choiceId,
      );
      // 첫 시도에 맞힌 경우에만 보너스 카운트
      if (result.isCorrect && isFirstAttempt) {
        set((state) => ({ quizCorrectCount: state.quizCorrectCount + 1 }));
      }
      return result;
    } catch (e) {
      set({ error: String(e) });
      return null;
    }
  },

  finalizeQuiz: () => {
    const { quizCorrectCount, balance } = get();
    const bonusAmount = quizCorrectCount * 10000;
    set({
      quizSummary: {
        correctCount: quizCorrectCount,
        bonusAmount,
        balanceAfter: balance + bonusAmount,
      },
      subPhase: 'quiz-result',
    });
  },

  advanceFromQuizResult: async () => {
    const { sessionId } = get();
    if (!sessionId) return;
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId);
      set({ balance: sp.balance, isLoading: false });
      if (sp.nextMonth === null || sp.nextWeek === null) {
        set({ phase: 'ended', isGeneratingReport: true });
        try { await gameService.createReport(sessionId); } catch { /* no-op */ }
        set({ isGeneratingReport: false });
      } else {
        await get().loadEpisode(sp.nextMonth, sp.nextWeek);
      }
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  completeLearning: async () => {
    const { sessionId } = get();
    if (!sessionId) return;
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId);
      set({
        balance: sp.balance,
        nextMonth: sp.nextMonth,
        nextWeek: sp.nextWeek,
        subPhase: 'week-complete',
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  goToNext: async () => {
    const { sessionId, nextMonth, nextWeek } = get();
    if (!sessionId) return;
    if (nextMonth === null || nextWeek === null) {
      set({ phase: 'ended', isGeneratingReport: true });
      try { await gameService.createReport(sessionId); } catch { /* no-op */ }
      set({ isGeneratingReport: false });
      return;
    }
    set({ nextMonth: null, nextWeek: null });
    await get().loadEpisode(nextMonth, nextWeek);
  },
}));

