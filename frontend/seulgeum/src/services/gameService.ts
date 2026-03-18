/**
 * gameService.ts
 * 실제 백엔드 API 호출 구현체.
 * 개발/테스트 시에는 vite proxy 또는 VITE_API_BASE_URL 환경변수를 설정하세요.
 * Mock 데이터는 gameService.mock.ts 를 참고하세요.
 */

import { apiFetch } from './apiClient';
import type {
  ApiLoginResponse,
  ApiActiveSessionResponse,
  ApiCreateSessionResponse,
  ApiEpisodeResponse,
  ApiChoiceResult,
  ApiQuizAnswerItem,
  ApiQuizAnswerResponse,
  ApiSavePointResponse,
  Gender,
} from '@/types/game';

// ──────────────────────────────────────────────────────────
// 1. 인증
// ──────────────────────────────────────────────────────────

/**
 * 1-1. 소셜 로그인
 * POST /auth/social-login
 * Authorization 헤더 불필요 (토큰 없는 상태에서 호출)
 */
export async function socialLogin(
  provider: string,
  providerToken: string,
): Promise<ApiLoginResponse> {
  return apiFetch<ApiLoginResponse>('/auth/social-login', {
    method: 'POST',
    body: JSON.stringify({ provider: provider.toUpperCase(), providerToken }),
  });
}

// ──────────────────────────────────────────────────────────
// 2. 세션
// ──────────────────────────────────────────────────────────

/**
 * 2-1. 메인 페이지 세션 정보 조회
 * GET /sessions/active
 * 로그인 유지 중 새로고침 등으로 세션 상태를 재조회할 때 사용
 */
export async function getActiveSession(): Promise<ApiActiveSessionResponse> {
  return apiFetch<ApiActiveSessionResponse>('/sessions/active');
}

/**
 * 2-2. 게임 새로하기 — 새 게임 세션 생성
 * POST /sessions
 * 인트로 마지막 슬라이드에서 "게임 시작하기" 버튼 클릭 시점에 호출
 */
export async function createSession(
  nickname: string,
  gender: Gender,
): Promise<ApiCreateSessionResponse> {
  return apiFetch<ApiCreateSessionResponse>('/sessions', {
    method: 'POST',
    body: JSON.stringify({ nickname, gender }),
  });
}

// ──────────────────────────────────────────────────────────
// 3. 에피소드
// ──────────────────────────────────────────────────────────

/**
 * 3-1. 에피소드 조회
 * GET /sessions/{sessionId}/episodes?month={month}&week={week}
 * type 에 따라 STORY / QUIZ / SEMINAR 응답 구조가 달라짐
 */
export async function getEpisode(
  sessionId: string,
  month: number,
  week: number,
): Promise<ApiEpisodeResponse> {
  return apiFetch<ApiEpisodeResponse>(
    `/sessions/${sessionId}/episodes?month=${month}&week=${week}`,
  );
}

// ──────────────────────────────────────────────────────────
// 4. 선택지
// ──────────────────────────────────────────────────────────

/**
 * 4-1. 스토리 선택지 선택
 * POST /sessions/{sessionId}/episodes/{episodeId}/choices
 * 결과 대사를 모두 보여준 뒤에 balanceAfter 를 UI에 반영해야 함
 */
export async function submitChoice(
  sessionId: string,
  episodeId: string,
  choiceId: string,
): Promise<ApiChoiceResult> {
  return apiFetch<ApiChoiceResult>(
    `/sessions/${sessionId}/episodes/${episodeId}/choices`,
    {
      method: 'POST',
      body: JSON.stringify({ choiceId }),
    },
  );
}

// ──────────────────────────────────────────────────────────
// 5. 퀴즈
// ──────────────────────────────────────────────────────────

/**
 * 5-1. 퀴즈 전체 답안 저장 (배치 제출)
 * POST /sessions/{sessionId}/episodes/{episodeId}/quiz-answers
 * 5문제 모두 푼 뒤 한 번에 제출, correctCount / bonusAmount / balanceAfter 반환
 */
export async function submitQuizAnswers(
  sessionId: string,
  episodeId: string,
  answers: ApiQuizAnswerItem[],
): Promise<ApiQuizAnswerResponse> {
  return apiFetch<ApiQuizAnswerResponse>(
    `/sessions/${sessionId}/episodes/${episodeId}/quiz-answers`,
    {
      method: 'POST',
      body: JSON.stringify({ answers }),
    },
  );
}

// ──────────────────────────────────────────────────────────
// 6. 세이브 포인트
// ──────────────────────────────────────────────────────────

/**
 * 6-1. 세이브 포인트 (주차 전환)
 * POST /sessions/{sessionId}/save-point
 * 주차 완료 시마다 호출. Redis 데이터를 DB에 반영하고 세션 진행 위치를 갱신.
 * nextMonth / nextWeek 가 null 이면 게임 종료 → createReport 호출
 */
export async function savePoint(
  sessionId: string,
  month: number,
  week: number,
): Promise<ApiSavePointResponse> {
  return apiFetch<ApiSavePointResponse>(`/sessions/${sessionId}/save-point`, {
    method: 'POST',
    body: JSON.stringify({ month, week }),
  });
}

// ──────────────────────────────────────────────────────────
// 7. 보고서
// ──────────────────────────────────────────────────────────

/**
 * 7-1. 보고서 생성 (비동기 처리)
 * POST /sessions/{sessionId}/reports
 * 202 Accepted 반환. 생성 완료 여부는 보고서 조회 API로 확인.
 */
export async function createReport(sessionId: string): Promise<void> {
  await apiFetch<null>(`/sessions/${sessionId}/reports`, { method: 'POST' });
}
