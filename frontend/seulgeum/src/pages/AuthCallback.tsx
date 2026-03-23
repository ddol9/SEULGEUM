import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/useAuthStore';
import { exchangeAuthCode } from '@/services/gameService';
import type { SocialProvider } from '@/types/auth';

/**
 * OAuth2 콜백 페이지
 * 백엔드가 리다이렉트하는 URL: /auth/callback/google?code=UUID
 * - URL에서 code(1회용 UUID) 추출
 * - POST /api/v1/auth/token 으로 교환 → accessToken + 사용자 정보 수신
 * - zustand store에 저장 후 홈으로 이동
 */
export const AuthCallback = () => {
  const { login } = useAuthStore();
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const errorParam = params.get('error');
    if (errorParam) {
      setError(`로그인에 실패했습니다 (${errorParam}). 다시 시도해주세요.`);
      return;
    }

    const code = params.get('code');

    if (!code) {
      setError('인증 코드가 없습니다. 다시 로그인해주세요.');
      return;
    }

    exchangeAuthCode(code)
      .then((data) => {
        login(
          {
            memberId: data.memberId,
            name: data.name,
            email: data.email,
            provider: 'GOOGLE' as SocialProvider,
          },
          data.accessToken,
          data.hasActiveSession,
        );
        navigate('/', { replace: true });
      })
      .catch((e) => {
        setError(e instanceof Error ? e.message : '로그인에 실패했습니다. 다시 시도해주세요.');
      });
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (error) {
    return (
      <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-4 px-6">
        <div className="text-4xl">❌</div>
        <p className="text-white text-lg font-bold">로그인 오류</p>
        <p className="text-white/60 text-sm text-center">{error}</p>
        <button
          onClick={() => navigate('/', { replace: true })}
          className="mt-2 bg-seulgeum-blue text-white font-bold px-6 py-3 rounded-xl hover:bg-blue-600 transition-all"
        >
          홈으로 돌아가기
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#1B2847] flex items-center justify-center">
      <div className="text-center space-y-3">
        <div className="text-white text-xl font-bold">로그인 처리 중...</div>
        <div className="text-white/60 text-sm">잠시만 기다려주세요.</div>
      </div>
    </div>
  );
};
