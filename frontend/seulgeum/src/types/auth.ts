export type SocialProvider = 'GOOGLE' | 'KAKAO' | 'NAVER';

/** 로그인 후 저장되는 사용자 정보 */
export interface User {
  memberId: string;
  name: string;
  email: string;
  provider: SocialProvider;
}

/** 진행 중인 게임 세션 요약 (로그인 응답 / 세션 조회 응답 공통) */
export interface SessionInfo {
  sessionId: string;
  status: string;
  currentMonth: number;
  currentWeek: number;
  nextMonth: number;
  nextWeek: number;
}

export interface AuthState {
  isLoggedIn: boolean;
  accessToken: string | null;
  user: User | null;
  /** 로그인한 사용자에게 이어서 할 게임이 있는지 여부 */
  hasActiveSession: boolean;
  /** 이어서 할 게임의 세션 정보 */
  sessionInfo: SessionInfo | null;
}