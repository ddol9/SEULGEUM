import { create } from 'zustand';
import type { GamePhase, Gender } from '@/types/game';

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

interface GameState {
  phase: GamePhase;
  introStep: number;
  characterName: string;
  gender: Gender | null;
}

interface GameActions {
  startIntro: () => void;
  nextStep: () => void;
  setCharacterName: (name: string) => void;
  setGender: (gender: Gender) => void;
  resetGame: () => void;
}

export const useGameStore = create<GameState & GameActions>()((set, get) => ({
  phase: 'idle',
  introStep: 0,
  characterName: '',
  gender: null,

  startIntro: () => set({ phase: 'intro', introStep: 0 }),

  nextStep: () => {
    const { introStep } = get();
    if (introStep + 1 >= TOTAL_STEPS) {
      set({ phase: 'playing' });
    } else {
      set({ introStep: introStep + 1 });
    }
  },

  setCharacterName: (name) => set({ characterName: name }),
  setGender: (gender) => set({ gender }),

  resetGame: () =>
    set({ phase: 'idle', introStep: 0, characterName: '', gender: null }),
}));
