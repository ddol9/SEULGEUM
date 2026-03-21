import { useState, useEffect } from 'react';
import { Navbar } from '@/components/common/Navbar.tsx';
import { Home } from '@/pages/Home.tsx';
import { ReportList } from '@/pages/ReportList.tsx';
import { LoginModal } from '@/components/modal/LoginModal.tsx';
import { GameIntro } from '@/pages/GameIntro.tsx';
import { GamePlay } from '@/pages/GamePlay.tsx';
import { AuthCallback } from '@/pages/AuthCallback.tsx';
import { useGameStore } from '@/stores/useGameStore';
import { useAuthStore } from '@/stores/useAuthStore';
import { getActiveSession } from '@/services/gameService';

function App() {
  const [currentTab, setCurrentTab] = useState<'home' | 'report'>('home');
  const [isLoginModalOpen, setLoginModalOpen] = useState(false);

  const gamePhase = useGameStore((s) => s.phase);
  const startIntro = useGameStore((s) => s.startIntro);
  const resumeGame = useGameStore((s) => s.resumeGame);
  const resetGame = useGameStore((s) => s.resetGame);
  const { isLoggedIn, setHasActiveSession, logout } = useAuthStore();

  // 페이지 새로고침 후 로그인 상태 복원 시 이어하기 여부만 재조회
  useEffect(() => {
    if (!isLoggedIn) return;
    getActiveSession()
      .then((resp) => setHasActiveSession(resp.hasActiveSession))
      .catch((err) => {
        // 401/만료된 토큰 → 로그아웃 처리
        if (err?.status === 401) logout();
      });
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isLoggedIn]);

  // OAuth2 콜백 라우트: /auth/callback/google?code=UUID
  if (window.location.pathname === '/auth/callback/google') {
    return <AuthCallback />;
  }

  if (gamePhase === 'intro') {
    return <GameIntro />;
  }

  if (gamePhase === 'playing') {
    return <GamePlay />;
  }

  if (gamePhase === 'ended') {
    return (
      <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-6 px-6">
        <div className="text-center space-y-4">
          <div className="text-6xl">🏆</div>
          <h2 className="text-white text-3xl font-black">6개월 완주!</h2>
          <p className="text-white/60 text-sm">모든 에피소드를 완료했어요. 보고서를 확인해 보세요.</p>
        </div>
        <button
          onClick={resetGame}
          className="bg-seulgeum-blue text-white font-bold px-8 py-3 rounded-2xl hover:bg-blue-600 transition-all"
        >
          홈으로 돌아가기
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-white">
      <Navbar
        currentTab={currentTab}
        onTabChange={setCurrentTab}
        onOpenLogin={() => setLoginModalOpen(true)}
      />

      {currentTab === 'home' ? (
        <Home
          onLoginClick={() => setLoginModalOpen(true)}
          onNewGame={startIntro}
          onResumeGame={resumeGame}
        />
      ) : (
        <ReportList />
      )}

      <LoginModal
        isOpen={isLoginModalOpen}
        onClose={() => setLoginModalOpen(false)}
      />
    </div>
  );
}

export default App;
