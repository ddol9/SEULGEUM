export type SocialProvider = 'kakao' | 'google' | 'naver' | 'apple' | (string & {});

export interface User {
    name: string;
    provider: SocialProvider;
}

export interface AuthState {
    isLoggedIn: boolean;
    user: User | null;
    
    savedProgress: boolean; // 이어서 하기 데이터 존재 여부 
    month: number | null; // 이어서 하기 데이터의 월 정보
    week: number | null; // 이어서 하기 데이터의 주 정보
}