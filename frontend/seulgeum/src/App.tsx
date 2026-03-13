import { useState } from 'react';
import { Navbar } from '@/components/common/Navbar.tsx';
import { Home } from '@/pages/Home.tsx';
import { ReportList } from '@/pages/ReportList.tsx';
import { LoginModal } from '@/components/modal/LoginModal.tsx';
import { GameIntro } from '@/pages/GameIntro.tsx';
import { useGameStore } from '@/stores/useGameStore';

function App() {
  const [currentTab, setCurrentTab] = useState<'home' | 'report'>('home');
  const [isLoginModalOpen, setLoginModalOpen] = useState(false);

  const gamePhase = useGameStore((s) => s.phase);
  const startIntro = useGameStore((s) => s.startIntro);
  const resetGame = useGameStore((s) => s.resetGame);

  // 게임 인트로 진행 중이면 Navbar 없이 전체화면 표시
  if (gamePhase === 'intro') {
    return <GameIntro />;
  }

  // 게임 플레이 중 (추후 GamePlay 페이지로 교체)
  if (gamePhase === 'playing') {
    return (
      <div className="min-h-screen bg-seulgeum-bg flex flex-col items-center justify-center gap-6">
        <p className="text-2xl font-black text-gray-900">🎮 게임이 곧 시작됩니다!</p>
        <p className="text-gray-500">게임 플레이 화면은 추후 구현 예정입니다.</p>
        <button
          onClick={resetGame}
          className="bg-seulgeum-blue text-white font-bold px-8 py-3 rounded-2xl hover:bg-blue-700 transition-all"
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
          onStartGame={startIntro}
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
