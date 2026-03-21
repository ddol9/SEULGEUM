import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthState, User } from '@/types/auth';

interface AuthActions {
  login: (
    user: User,
    accessToken: string,
    hasActiveSession: boolean,
  ) => void;
  logout: () => void;
  /** 페이지 새로고침 후 이어하기 여부 갱신 */
  setHasActiveSession: (hasActive: boolean) => void;
}

export const useAuthStore = create<AuthState & AuthActions>()(
  persist(
    (set) => ({
      isLoggedIn: false,
      accessToken: null,
      user: null,
      hasActiveSession: false,

      login: (user, accessToken, hasActiveSession) =>
        set({ isLoggedIn: true, user, accessToken, hasActiveSession }),

      logout: () =>
        set({
          isLoggedIn: false,
          accessToken: null,
          user: null,
          hasActiveSession: false,
        }),

      setHasActiveSession: (hasActive) =>
        set({ hasActiveSession: hasActive }),
    }),
    { name: 'seulgeum-auth-storage' },
  ),
);
