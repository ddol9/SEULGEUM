/**
 * apiClient.ts
 * 공통 HTTP 클라이언트.
 * useAuthStore에서 액세스 토큰을 읽어 Authorization 헤더에 자동 주입.
 */

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api/v1';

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

/**
 * 공통 인증 fetch.
 * - useAuthStore에서 토큰을 읽어 Bearer 헤더 자동 주입
 * - 서버 공통 응답 래퍼 ({ status, message, data }) 의 data 필드를 반환
 * - 비정상 응답 시 ApiException throw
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

  let json: unknown;
  try {
    json = await response.json();
  } catch {
    throw new ApiException('PARSE_ERROR', '응답을 파싱할 수 없습니다.', response.status);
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
