import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthState, User, SessionInfo } from '@/types/auth';

interface AuthActions {
  login: (
    user: User,
    accessToken: string,
    hasActiveSession: boolean,
    sessionInfo: SessionInfo | null,
  ) => void;
  logout: () => void;
  /** 페이지 새로고침 등 세션 정보 재조회 후 갱신 */
  setSessionInfo: (hasActive: boolean, info: SessionInfo | null) => void;
}

export const useAuthStore = create<AuthState & AuthActions>()(
  persist(
    (set) => ({
      isLoggedIn: false,
      accessToken: null,
      user: null,
      hasActiveSession: false,
      sessionInfo: null,

      login: (user, accessToken, hasActiveSession, sessionInfo) =>
        set({ isLoggedIn: true, user, accessToken, hasActiveSession, sessionInfo }),

      logout: () =>
        set({
          isLoggedIn: false,
          accessToken: null,
          user: null,
          hasActiveSession: false,
          sessionInfo: null,
        }),

      setSessionInfo: (hasActive, info) =>
        set({ hasActiveSession: hasActive, sessionInfo: info }),
    }),
    { name: 'seulgeum-auth-storage' },
  ),
);
