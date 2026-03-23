/**
 * apiClient.ts
 * 공통 HTTP 클라이언트.
 * useAuthStore에서 액세스 토큰을 읽어 Authorization 헤더에 자동 주입.
 * 401 응답 시 /auth/reissue 로 자동 재발급 후 원래 요청 재시도.
 */

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://j14a204.p.ssafy.io:8080/api/v1';

export class ApiException extends Error {
  readonly code: string;
  readonly status: number;
  constructor(code: string, message: string, status: number) {
    super(message);
    this.name = 'ApiException';
    this.code = code;
    this.status = status;
  }
}

// 재발급 중복 호출 방지 플래그
let isReissuing = false;

// 재발급을 시도하지 않을 경로
const SKIP_REISSUE_PATHS = ['/auth/reissue', '/auth/token', '/auth/logout'];

/**
 * 공통 인증 fetch.
 * - useAuthStore에서 토큰을 읽어 Bearer 헤더 자동 주입
 * - 서버 공통 응답 래퍼 ({ status, message, data }) 의 data 필드를 반환
 * - 비정상 응답 시 ApiException throw
 * - 401 응답 시 /auth/reissue 로 자동 재발급 후 재시도, 재발급 실패 시 자동 로그아웃
 */
export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  // 동적 import로 circular dependency 없이 auth store 읽기
  const { useAuthStore } = await import('@/stores/useAuthStore');
  const token = useAuthStore.getState().accessToken;

  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }


  const response = await fetch(`${BASE_URL}${path}`, { ...options, headers });

  // --- DEBUG: 응답 전체 출력 (404 등 원인 파악용) ---
  let debugText = '';
  try {
    debugText = await response.clone().text();
  } catch (e) {
    debugText = '[body 파싱 실패]';
  }
  // eslint-disable-next-line no-console
  console.log('[apiFetch]', `${BASE_URL}${path}`, response.status, debugText);

  let json: unknown;
  try {
    json = await response.json();
  } catch {
    throw new ApiException('PARSE_ERROR', '응답을 파싱할 수 없습니다.', response.status);
  }

  // 401 → Access Token 재발급 후 원래 요청 재시도
  if (response.status === 401 && !isReissuing && !SKIP_REISSUE_PATHS.includes(path)) {
    isReissuing = true;
    try {
      const reissueResp = await fetch(`${BASE_URL}/auth/reissue`, {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
      });
      if (reissueResp.ok) {
        const reissueJson = (await reissueResp.json()) as { data?: { accessToken: string } };
        const newToken = reissueJson.data?.accessToken;
        if (newToken) {
          useAuthStore.getState().setAccessToken(newToken);
          // 원래 요청 재시도 (갱신된 토큰으로)
          const retryHeaders = { ...headers, Authorization: `Bearer ${newToken}` };
          const retryResp = await fetch(`${BASE_URL}${path}`, { ...options, headers: retryHeaders });
          const retryJson = await retryResp.json();
          if (!retryResp.ok) {
            const retryErr = retryJson as { code?: string; message?: string };
            throw new ApiException(
              retryErr.code ?? 'UNKNOWN',
              retryErr.message ?? '오류가 발생했습니다.',
              retryResp.status,
            );
          }
          return ((retryJson as { data?: T }).data ?? null) as T;
        }
      }
    } catch (e) {
      if (e instanceof ApiException) throw e;
    } finally {
      isReissuing = false;
    }
    // 재발급 실패 → 자동 로그아웃
    useAuthStore.getState().logout();
    throw new ApiException('SESSION_EXPIRED', '세션이 만료되었습니다. 다시 로그인해주세요.', 401);
  }

  if (!response.ok) {
    const err = json as { code?: string; message?: string };
    throw new ApiException(
      err.code ?? 'UNKNOWN',
      err.message ?? '오류가 발생했습니다.',
      response.status,
    );
  }

  // 202 Accepted 등 data 가 null 인 경우 처리
  return ((json as { data?: T }).data ?? null) as T;
}
