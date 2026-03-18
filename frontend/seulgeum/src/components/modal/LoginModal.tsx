import { useState } from 'react';
import { useAuthStore } from '@/stores/useAuthStore';
import { socialLogin, getActiveSession } from '@/services/gameService';
import type { SocialProvider } from '@/types/auth';

interface Props {
  isOpen: boolean;
  onClose: () => void;
}

// Google Identity Services (GIS) 타입 선언
declare global {
  interface Window {
    google?: {
      accounts: {
        oauth2: {
          initTokenClient: (config: {
            client_id: string;
            scope: string;
            callback: (response: { access_token?: string; error?: string }) => void;
          }) => { requestAccessToken: () => void };
        };
      };
    };
  }
}

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID ?? '';

export const LoginModal = ({ isOpen, onClose }: Props) => {
  const { login } = useAuthStore();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleMockLogin = () => {
    login(
      { memberId: 'mock-001', name: '테스트 유저', email: 'mock@test.com', provider: 'GOOGLE' as SocialProvider },
      'mock-access-token',
      false,
      null,
    );
    onClose();
  };

  const handleGoogleLogin = () => {
    if (!GOOGLE_CLIENT_ID) {
      setError('Google Client ID가 설정되지 않았습니다. (VITE_GOOGLE_CLIENT_ID)');
      return;
    }
    if (!window.google?.accounts?.oauth2) {
      setError('Google 로그인 스크립트가 로드되지 않았습니다. 페이지를 새로고침 해주세요.');
      return;
    }

    const client = window.google.accounts.oauth2.initTokenClient({
      client_id: GOOGLE_CLIENT_ID,
      scope: 'openid email profile',
      callback: async (response) => {
        if (response.error || !response.access_token) {
          setError('Google 로그인에 실패했습니다.');
          setIsLoading(false);
          return;
        }
        setIsLoading(true);
        setError(null);
        try {
          const data = await socialLogin('GOOGLE', response.access_token);
          // 세션 정보 조회 (이어하기 여부 확인)
          let hasActiveSession = data.hasActiveSession ?? false;
          let sessionInfo = data.session ?? null;
          if (!('hasActiveSession' in data)) {
            // 백엔드가 로그인 응답에 세션 정보를 포함하지 않는 경우 별도 조회
            try {
              const sessionResp = await getActiveSession();
              hasActiveSession = sessionResp.hasActiveSession;
              sessionInfo = sessionResp.session;
            } catch {
              // 세션 조회 실패는 무시
            }
          }
          login(
            { memberId: data.memberId, name: data.name, email: data.email, provider: 'GOOGLE' as SocialProvider },
            data.accessToken,
            hasActiveSession,
            sessionInfo,
          );
          onClose();
        } catch (e) {
          setError(e instanceof Error ? e.message : '로그인 중 오류가 발생했습니다.');
        } finally {
          setIsLoading(false);
        }
      },
    });

    client.requestAccessToken();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-6 bg-black/50 backdrop-blur-sm">
      <div className="bg-white w-full max-w-sm rounded-4xl p-8 shadow-2xl relative animate-in fade-in zoom-in duration-300">
        <button onClick={onClose} className="absolute top-6 right-6 text-gray-400 hover:text-gray-700 text-xl font-bold">×</button>
        <h3 className="text-2xl font-black mb-2 text-center text-gray-900">1초만에 시작하기</h3>
        <p className="text-center text-gray-500 text-sm mb-8 font-medium">복잡한 비밀번호 없이 로그인하세요.</p>

        {error && (
          <p className="text-red-500 text-xs text-center mb-4 bg-red-50 rounded-lg px-3 py-2">{error}</p>
        )}

        <div className="space-y-3">
          <button
            onClick={handleGoogleLogin}
            disabled={isLoading}
            className="w-full bg-white border border-gray-300 text-gray-700 font-bold py-4 rounded-xl text-lg flex justify-center items-center gap-2 hover:bg-gray-50 transition-all disabled:opacity-50"
          >
            {isLoading ? '로그인 중...' : '구글로 계속하기'}
          </button>
          {import.meta.env.DEV && (
            <button
              onClick={handleMockLogin}
              className="w-full bg-yellow-400 text-yellow-900 font-bold py-3 rounded-xl text-sm hover:bg-yellow-300 transition-all"
            >
              [개발전용] Mock 로그인
            </button>
          )}
        </div>
      </div>
    </div>
  );
};