import { useState } from 'react';
import { Navbar } from '@/components/common/Navbar.tsx';
import { Home } from '@/pages/Home.tsx';
import { ReportList } from '@/pages/ReportList.tsx';
import { LoginModal } from '@/components/modal/LoginModal.tsx';
import { GameIntro } from '@/pages/GameIntro.tsx';
import { GamePlay } from '@/pages/GamePlay.tsx';
import { useGameStore } from '@/stores/useGameStore';
import { useAuthStore } from '@/stores/useAuthStore';

function App() {
  const [currentTab, setCurrentTab] = useState<'home' | 'report'>('home');
  const [isLoginModalOpen, setLoginModalOpen] = useState(false);

  const gamePhase = useGameStore((s) => s.phase);
  const startIntro = useGameStore((s) => s.startIntro);
  const resumeGame = useGameStore((s) => s.resumeGame);
  const resetGame = useGameStore((s) => s.resetGame);
  const { isLoggedIn, savedProgress } = useAuthStore();

  // 게임 인트로 진행 중이면 Navbar 없이 전체화면 표시
  if (gamePhase === 'intro') {
    return <GameIntro />;
  }

  // 게임 플레이 중
  if (gamePhase === 'playing') {
    return <GamePlay />;
  }

  // 게임 완료
  if (gamePhase === 'ended') {
    return (
      <div className="min-h-screen bg-[#1B2847] flex flex-col items-center justify-center gap-6 px-6">
        <div className="text-center space-y-4">
          <div className="text-6xl">🏆</div>
          <h2 className="text-white text-3xl font-black">6개월 완주!</h2>
          <p className="text-white/60 text-sm">모든 에피소드를 완료했어요.</p>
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
          onStartGame={isLoggedIn && savedProgress ? resumeGame : startIntro}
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
