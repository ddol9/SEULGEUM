import { useState } from 'react';
import { useAuthStore } from '@/stores/useAuthStore';
import type { SocialProvider } from '@/types/auth';
import { GoogleIcon } from '@/assets/icons/GoogleIcon';

interface Props {
  isOpen: boolean;
  onClose: () => void;
}

const OAUTH_BASE_URL = import.meta.env.VITE_BACKEND_URL ?? 'http://localhost:8080';

export const LoginModal = ({ isOpen, onClose }: Props) => {
  const { login } = useAuthStore();

  if (!isOpen) return null;

  const handleMockLogin = () => {
    login(
      { memberId: 'mock-001', name: '테스트 유저', email: 'mock@test.com', provider: 'GOOGLE' as SocialProvider },
      'mock-access-token',
      false,
    );
    onClose();
  };

  const handleGoogleLogin = () => {
    window.location.href = `${OAUTH_BASE_URL}/api/v1/oauth2/authorization/google`;
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-6 bg-black/50 backdrop-blur-sm">
      <div className="bg-white w-full max-w-sm rounded-4xl p-8 shadow-2xl relative animate-in fade-in zoom-in duration-300">
        <button onClick={onClose} className="absolute top-6 right-6 text-gray-400 hover:text-gray-700 text-xl font-bold">×</button>
        <h3 className="text-2xl font-black mb-2 text-center text-gray-900">1초만에 시작하기</h3>
        <p className="text-center text-gray-500 text-sm mb-8 font-medium">복잡한 비밀번호 없이 로그인하세요.</p>

        <div className="space-y-3">
          <button
            onClick={handleGoogleLogin}
            className="w-full bg-white border border-gray-300 text-gray-700 font-bold py-4 rounded-xl text-lg flex justify-center items-center gap-2 hover:bg-gray-50 transition-all"
          >
            <GoogleIcon />
            구글로 계속하기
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