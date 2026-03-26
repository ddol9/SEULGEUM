import { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate, Outlet, useNavigate } from 'react-router-dom';
import { Navbar } from '@/components/common/Navbar.tsx';
import { Home } from '@/pages/Home.tsx';
import { ReportList } from '@/pages/ReportList.tsx';
import { ReportDetail } from '@/pages/ReportDetail';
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
  const resetGame = useGameStore((s) => s.resetGame);
  const isLoggedIn = useAuthStore((s) => s.isLoggedIn);
  const navigate = useNavigate();

  // 인트로/셋업 중 세션 만료(자동 로그아웃) 감지 → 홈으로 이동
  useEffect(() => {
    if (!isLoggedIn && phase === 'intro') {
      resetGame();
      navigate('/', { replace: true, state: { sessionExpired: true } });
    }
  }, [isLoggedIn, phase, navigate, resetGame]);

  if (phase === 'playing') return <Navigate to="/game" replace />;
  if (phase !== 'intro') return <Navigate to="/" replace />;
  return <GameIntro />;
};

/** /game 라우트: playing/ended 상태 처리 */
const GameRoute = () => {
  const phase = useGameStore((s) => s.phase);
  const isGeneratingReport = useGameStore((s) => s.isGeneratingReport);
  const resetGame = useGameStore((s) => s.resetGame);
  const isLoggedIn = useAuthStore((s) => s.isLoggedIn);
  const navigate = useNavigate();

  // 게임 도중 세션 만료(자동 로그아웃) 감지 → 홈으로 이동
  useEffect(() => {
    if (!isLoggedIn && phase === 'playing') {
      resetGame();
      navigate('/', { replace: true, state: { sessionExpired: true } });
    }
  }, [isLoggedIn, phase, navigate, resetGame]);

  // API 완료 여부 + 최소 5초 딜레이 모두 충족해야 로딩 종료
  const [minDelayDone, setMinDelayDone] = useState(false);
  const [showResult, setShowResult] = useState(false);

  useEffect(() => {
    if (phase !== 'ended') return;
    setMinDelayDone(false);
    setShowResult(false);
    const timer = setTimeout(() => setMinDelayDone(true), 5000);
    return () => clearTimeout(timer);
  }, [phase]);

  useEffect(() => {
    if (phase === 'ended' && minDelayDone && !isGeneratingReport) {
      setShowResult(true);
    }
  }, [phase, minDelayDone, isGeneratingReport]);

  if (phase === 'ended') {
    // 로딩 완료 → 안내 화면
    if (showResult) {
      return (
        <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-8 px-6">
          <div className="text-center space-y-3">
            <div className="text-7xl">🏆</div>
            <h2 className="text-white text-3xl font-black">6개월 완주!</h2>
            <p className="text-white/70 text-base">모든 에피소드를 클리어했어요.</p>
          </div>
          <div className="bg-white/10 backdrop-blur-sm rounded-3xl p-6 max-w-sm w-full text-center space-y-3">
            <div className="text-3xl">📊</div>
            <p className="text-white font-bold text-base">AI 보고서가 생성됐어요</p>
            <p className="text-white/60 text-sm leading-relaxed">
              6개월간의 금융 습관을 AI가 분석했어요.
              <br />
              최근 7회 플레이 기록과 함께 비교해 보세요.
            </p>
            <button
              onClick={() => { navigate('/report'); resetGame(); }}
              className="w-full mt-2 bg-seulgeum-blue text-white font-bold py-3 rounded-2xl hover:bg-blue-500 transition-all"
            >
              내 리포트 보러가기 →
            </button>
          </div>
          <button
            onClick={() => { navigate('/'); resetGame(); }}
            className="text-white/40 text-sm hover:text-white/70 transition-colors"
          >
            홈으로 돌아가기
          </button>
        </div>
      );
    }

    // 로딩 중 화면 (최소 5초 + API 완료 대기)
    return (
      <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-6 px-6">
        <div className="text-center space-y-4">
          <div className="text-6xl animate-bounce">🏆</div>
          <h2 className="text-white text-3xl font-black">6개월 완주!</h2>
          <p className="text-white/60 text-sm">AI가 보고서를 만들고 있어요...</p>
          <p className="text-white/40 text-xs">잠시만 기다려 주세요</p>
          <div className="flex items-center justify-center gap-2 mt-4">
            <div className="w-2 h-2 rounded-full bg-seulgeum-blue animate-ping" />
            <div className="w-2 h-2 rounded-full bg-seulgeum-blue animate-ping [animation-delay:0.2s]" />
            <div className="w-2 h-2 rounded-full bg-seulgeum-blue animate-ping [animation-delay:0.4s]" />
          </div>
        </div>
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
          <Route path="report/:reportId" element={<ReportDetail />} />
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
