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
  ApiQuizSingleAnswerResponse,
  ApiSavePointResponse,
  ApiAccountBookResponse,
  ApiReportListResponse,
  ApiReportDetail,
  ApiDashboardResponse,
  Gender,
} from '@/types/game';

// ──────────────────────────────────────────────────────────
// 1. 인증
// ──────────────────────────────────────────────────────────

/**
 * 1-1. OAuth2 콜백 인증 코드 교환
 * POST /auth/token
 * 백엔드가 리다이렉트로 전달한 1회용 UUID 코드를 실제 Access Token으로 교환
 * Authorization 헤더 불필요 (토큰 없는 상태에서 호출)
 */
export async function exchangeAuthCode(code: string): Promise<ApiLoginResponse> {
  return apiFetch<ApiLoginResponse>('/auth/token', {
    method: 'POST',
    body: JSON.stringify({ code }),
  });
}

/**
 * 1-2. 로그아웃
 * POST /auth/logout
 * 서버에서 Redis의 Refresh Token 삭제 및 HttpOnly Cookie 만료 처리
 */
export async function logoutUser(): Promise<void> {
  await apiFetch<Record<string, never>>('/auth/logout', { method: 'POST' });
}

// ──────────────────────────────────────────────────────────
// 2. 세션
// ──────────────────────────────────────────────────────────

/**
 * 2-1. 메인 페이지 세션 정보 조회
 * GET /sessions
 * 새로고침 또는 이어하기 버튼 클릭 시 최신 세션 상태를 조회할 때 사용
 */
export async function getActiveSession(): Promise<ApiActiveSessionResponse> {
  return apiFetch<ApiActiveSessionResponse>('/sessions');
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
 * 5-1. 퀴즈 문항 단건 답안 제출
 * POST /sessions/{sessionId}/episodes/{episodeId}/quiz-answers
 * 문항 하나 풀 때마다 호출 → isCorrect / description 반환
 */
export async function submitQuizAnswer(
  sessionId: string,
  episodeId: string,
  questionId: string,
  choiceId: string,
): Promise<ApiQuizSingleAnswerResponse> {
  return apiFetch<ApiQuizSingleAnswerResponse>(
    `/sessions/${sessionId}/episodes/${episodeId}/quiz-answers`,
    {
      method: 'POST',
      body: JSON.stringify({ questionId, choiceId }),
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
): Promise<ApiSavePointResponse> {
  return apiFetch<ApiSavePointResponse>(`/sessions/${sessionId}/save-point`, {
    method: 'POST',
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

/**
 * 7-2. 보고서 목록 조회
 * GET /reports
 * PENDING 상태는 목록에 포함되지 않음.
 */
export async function getReports(): Promise<ApiReportListResponse> {
  return apiFetch<ApiReportListResponse>('/reports');
}

/**
 * 7-3. 보고서 상세 조회
 * GET /reports/{reportId}
 * 200: 완료, 202: 아직 생성 중, 409: 생성 실패
 */
export async function getReport(reportId: string): Promise<ApiReportDetail> {
  return apiFetch<ApiReportDetail>(`/reports/${reportId}`);
}

/**
 * 7-4. 최근 7회 보고서 대시보드
 * GET /reports/dashboard
 * 생성일 오름차순으로 최대 7개 반환
 */
export async function getDashboard(): Promise<ApiDashboardResponse> {
  return apiFetch<ApiDashboardResponse>('/reports/dashboard');
}

// ──────────────────────────────────────────────────────────
// 8. 가계부
// ──────────────────────────────────────────────────────────

/**
 * 8-1. 월별 가계부 조회
 * GET /sessions/{sessionId}/account-book?month={month}
 * 에피소드 진행 중 언제든지 조회 가능.
 */
export async function getAccountBook(
  sessionId: string,
  month: number,
): Promise<ApiAccountBookResponse> {
  return apiFetch<ApiAccountBookResponse>(
    `/sessions/${sessionId}/account-book?month=${month}`,
  );
}
