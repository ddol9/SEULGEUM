import { create } from 'zustand';
import type {
  GamePhase,
  GameSubPhase,
  Gender,
  ApiDialogue,
  ApiStoryResult,
  ApiChoiceResult,
  ApiQuizResult,
  ApiQuizAnswerItem,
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
  prologueDialogues: ApiDialogue[];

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

  // ?? ?몃?????
  currentSeminar: ApiSeminarResult | null;

  // ?? ?ㅼ쓬 ?대룞 ?꾩튂 (savePoint ?묐떟?먯꽌 諛쏆븘 ??? ??
  nextMonth: number | null;
  nextWeek: number | null;

  subPhase: GameSubPhase;
  isLoading: boolean;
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
  advanceToChoice: () => void;
  submitChoice: (choiceId: string) => Promise<void>;
  completeChoiceResult: () => Promise<void>;

  // ?? ?댁쫰 ??
  submitAllQuizAnswers: (answers: ApiQuizAnswerItem[]) => Promise<void>;
  advanceFromQuizResult: () => Promise<void>;

  // ?? ?몃?????
  completeLearning: () => Promise<void>;

  // ?? 二쇱감 ?꾨즺 ??
  goToNext: () => Promise<void>;
}

// ??????????????????????????????????????????????????????????
// 珥덇린 ?곹깭
// ??????????????????????????????????????????????????????????

const initialState: GameState = {
  phase: 'idle',
  introStep: 0,
  characterName: '',
  gender: null,

  sessionId: null,
  month: 1,
  week: 1,
  balance: 0,

  prologueDialogues: [],

  currentEpisode: null,
  choiceResult: null,
  pendingBalance: null,

  currentQuiz: null,
  quizSummary: null,

  currentSeminar: null,

  nextMonth: null,
  nextWeek: null,

  subPhase: 'episode',

  isLoading: false,
  error: null,
};

// ??????????????????????????????????????????????????????????
// Store
// ??????????????????????????????????????????????????????????

export const useGameStore = create<GameState & GameActions>()((set, get) => ({
  ...initialState,

  // ?? Intro ?≪뀡 ??????????????????????????????????????????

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

  // ?? 寃뚯엫 ?쒖옉 ????????????????????????????????????????????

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
        week: 1,
        balance: 0,
        prologueDialogues: session.prologue,
        phase: 'playing',
        subPhase: 'prologue',
        currentEpisode: null,
        choiceResult: null,
        pendingBalance: null,
        currentQuiz: null,
        quizSummary: null,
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
    const { useAuthStore } = await import('@/stores/useAuthStore');
    const { sessionInfo } = useAuthStore.getState();
    if (!sessionInfo) return;
    const { sessionId, nextMonth, nextWeek } = sessionInfo;
    set({
      sessionId,
      month: nextMonth,
      week: nextWeek,
      phase: 'playing',
      prologueDialogues: [],
      currentEpisode: null,
      choiceResult: null,
      pendingBalance: null,
      currentQuiz: null,
      quizSummary: null,
      currentSeminar: null,
      nextMonth: null,
      nextWeek: null,
    });
    await get().loadEpisode(nextMonth, nextWeek);
  },

  // ?? ?꾨·濡쒓렇 ?????????????????????????????????????????????

  completePrologue: async () => {
    await get().loadEpisode(1, 1);
  },

  // ?? ?먰뵾?뚮뱶 濡쒕뱶 ????????????????????????????????????????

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
      quizSummary: null,
      currentSeminar: null,
    });
    try {
      const resp = await gameService.getActiveSession();
      if (!resp.session) {
        set({ isLoading: false });
        return;
      }
      const { sessionId, nextMonth, nextWeek } = resp.session;
      set({
        sessionId,
        month: nextMonth,
        week: nextWeek,
        phase: 'playing',
        prologueDialogues: [],
        currentEpisode: null,
        choiceResult: null,
        pendingBalance: null,
        currentQuiz: null,
        quizSummary: null,
        currentSeminar: null,
        nextMonth: null,
        nextWeek: null,
      });
      await get().loadEpisode(nextMonth, nextWeek);
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  // ?? ?꾨·濡쒓렇 ?????????????????????????????????????????????

  completePrologue: async () => {
    await get().loadEpisode(1, 1);
  },

  // ?? ?먰뵾?뚮뱶 濡쒕뱶 ????????????????????????????????????????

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
      quizSummary: null,
      currentSeminar: null,
    });
    try {
      const resp = await gameService.getEpisode(sessionId, month, week);
      if (resp.type === 'STORY') {
        set({ currentEpisode: resp.result, subPhase: 'episode', isLoading: false });
      } else if (resp.type === 'QUIZ') {
        set({ currentQuiz: resp.result, subPhase: 'quiz', isLoading: false });
      } else {
        set({ currentSeminar: resp.result, subPhase: 'learning', isLoading: false });
      }
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  // ?? ?ㅽ넗由????????????????????????????????????????????????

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
    const { sessionId, month, week, pendingBalance } = get();
    if (!sessionId) return;
    // 寃곌낵 ????꾨즺 ???붿븸 諛섏쁺
    if (pendingBalance !== null) {
      set({ balance: pendingBalance, pendingBalance: null });
    }
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId, month, week);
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

  // ?? ?댁쫰 ????????????????????????????????????????????????

  submitAllQuizAnswers: async (answers: ApiQuizAnswerItem[]) => {
    const { sessionId, currentQuiz } = get();
    if (!sessionId || !currentQuiz) return;
    set({ isLoading: true, error: null });
    try {
      const summary = await gameService.submitQuizAnswers(
        sessionId,
        currentQuiz.episodeId,
        answers,
      );
      set({
        quizSummary: summary,
        balance: summary.balanceAfter,
        subPhase: 'quiz-result',
        isLoading: false,
      });
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  advanceFromQuizResult: async () => {
    const { sessionId, month } = get();
    if (!sessionId) return;
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId, month, 0);
      set({ balance: sp.balance, isLoading: false });
      if (sp.nextMonth === null || sp.nextWeek === null) {
        try { await gameService.createReport(sessionId); } catch { /* no-op */ }
        set({ phase: 'ended' });
      } else {
        await get().loadEpisode(sp.nextMonth, sp.nextWeek);
      }
    } catch (e) {
      set({ isLoading: false, error: String(e) });
    }
  },

  // ?? ?몃??????????????????????????????????????????????????

  completeLearning: async () => {
    const { sessionId, month } = get();
    if (!sessionId) return;
    set({ isLoading: true, error: null });
    try {
      const sp = await gameService.savePoint(sessionId, month, 4);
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

  // ?? 二쇱감 ?꾨즺 ????????????????????????????????????????????

  goToNext: async () => {
    const { sessionId, nextMonth, nextWeek } = get();
    if (!sessionId) return;
    if (nextMonth === null || nextWeek === null) {
      try { await gameService.createReport(sessionId); } catch { /* no-op */ }
      set({ phase: 'ended' });
      return;
    }
    set({ nextMonth: null, nextWeek: null });
    await get().loadEpisode(nextMonth, nextWeek);
  },
}));
