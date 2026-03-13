import { create } from 'zustand';
import { persist } from 'zustand/middleware'; // 상태를 localStorage에 저장하기 위한 미들웨어
import type { AuthState, User } from '@/types/auth';

interface AuthActions {
    login: (user: User) => void;
    logout: () => void;
    setSavedProgress: (hasProgress: boolean) => void;
    setMonth: (month: number | null) => void;
    setWeek: (week: number | null) => void;
}

export const useAuthStore = create<AuthState & AuthActions>()(
    persist(
        (set) => ({
            isLoggedIn: false,
            user: null,
            savedProgress: false,
            month: null,
            week: null,

            // 로그인 상태와 사용자 정보가 저장
            login: (user: User) => set({ isLoggedIn: true, user }),
            setSavedProgress: (hasProgress: boolean) => set({ savedProgress: hasProgress }),
            setMonth: (month: number | null) => set({ month }),
            setWeek: (week: number | null) => set({ week }),

            // 로그아웃 시 로그인 상태와 사용자 정보를 초기화
            logout: () => set({ 
                isLoggedIn: false, 
                user: null, 
                savedProgress: false, 
                month: null, 
                week: null 
            }),
        }),
        {
            name: 'seulgeum-auth-storage', // 저장될 때 쓰일 이름 (Key)
        }
    )
);
