import { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate, Outlet, useNavigate } from 'react-router-dom';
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

/** Navbar + LoginModal을 포함하는 메인 레이아웃 (홈, 리포트 탭용) */
const MainLayout = () => {
  const [isLoginModalOpen, setLoginModalOpen] = useState(false);
  const openLogin = () => setLoginModalOpen(true);

  return (
    <div className="min-h-screen bg-white">
      <Navbar onOpenLogin={openLogin} />
      <Outlet context={{ openLogin }} />
      <LoginModal isOpen={isLoginModalOpen} onClose={() => setLoginModalOpen(false)} />
    </div>
  );
};

/** /intro 라우트: intro 단계 → game 이동 감지 */
const IntroRoute = () => {
  const phase = useGameStore((s) => s.phase);
  const navigate = useNavigate();

  useEffect(() => {
    if (phase === 'playing') {
      navigate('/game', { replace: true });
    }
  }, [phase, navigate]);

  if (phase !== 'intro') return <Navigate to="/" replace />;
  return <GameIntro />;
};

/** /game 라우트: playing/ended 상태 처리 */
const GameRoute = () => {
  const phase = useGameStore((s) => s.phase);
  const resetGame = useGameStore((s) => s.resetGame);
  const navigate = useNavigate();

  if (phase === 'ended') {
    return (
      <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-6 px-6">
        <div className="text-center space-y-4">
          <div className="text-6xl">🏆</div>
          <h2 className="text-white text-3xl font-black">6개월 완주!</h2>
          <p className="text-white/60 text-sm">모든 에피소드를 완료했어요. 보고서를 확인해 보세요.</p>
        </div>
        <button
          onClick={() => { resetGame(); navigate('/'); }}
          className="bg-seulgeum-blue text-white font-bold px-8 py-3 rounded-2xl hover:bg-blue-600 transition-all"
        >
          홈으로 돌아가기
        </button>
      </div>
    );
  }

  if (phase !== 'playing') return <Navigate to="/" replace />;
  return <GamePlay />;
};

/** 앱 전역 초기화 (세션 복원 등) */
function AppInitializer() {
  const { isLoggedIn, setHasActiveSession, logout } = useAuthStore();

  useEffect(() => {
    if (!isLoggedIn) return;
    getActiveSession()
      .then((resp) => setHasActiveSession(resp.hasActiveSession))
      .catch((err) => {
        if (err?.status === 401) logout();
      });
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isLoggedIn]);

  return null;
}

function App() {
  return (
    <BrowserRouter>
      <AppInitializer />
      <Routes>
        <Route path="/" element={<MainLayout />}>
          <Route index element={<Home />} />
          <Route path="report" element={<ReportList />} />
        </Route>
        <Route path="/intro" element={<IntroRoute />} />
        <Route path="/game" element={<GameRoute />} />
        <Route path="/auth/callback/google" element={<AuthCallback />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
