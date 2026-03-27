import { useEffect, useState } from 'react';
import { useNavigate, useOutletContext, useLocation } from 'react-router-dom';
import { useAuthStore } from '@/stores/useAuthStore';
import { useGameStore } from '@/stores/useGameStore';
import { getActiveSession } from '@/services/gameService';
import { clearAllChatHistory } from '@/components/game/modal/CounselingModal';

type OutletCtx = { openLogin: () => void };

export const Home = () => {
  const { isLoggedIn, hasActiveSession, setHasActiveSession } = useAuthStore();
  const startIntro = useGameStore((s) => s.startIntro);
  const resumeGame = useGameStore((s) => s.resumeGame);
  const resetGame = useGameStore((s) => s.resetGame);
  const navigate = useNavigate();
  const location = useLocation();
  const { openLogin } = useOutletContext<OutletCtx>();

  // 게임 중 세션 만료로 강제 귀환한 경우
  const [showExpiredBanner, setShowExpiredBanner] = useState(
    (location.state as { sessionExpired?: boolean } | null)?.sessionExpired === true,
  );

  // 배너 표시 후 history state 클리어
  useEffect(() => {
    if (showExpiredBanner) {
      navigate(location.pathname, { replace: true, state: {} });
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // 홈 진입 시마다 세션 상태 재조회 (게임 중 나올 때 이어하기 버튼 갱신)
  useEffect(() => {
    if (!isLoggedIn) return;
    getActiveSession()
      .then((resp) => setHasActiveSession(resp.hasActiveSession))
      .catch(() => {/* 실패 시 기존 상태 유지 */});
  }, [isLoggedIn, setHasActiveSession]);

  const handleNewGame = () => { clearAllChatHistory(); resetGame(); startIntro(); navigate('/intro'); };
  const handleResumeGame = async () => { await resumeGame(); navigate('/game'); };

  return (
    <main className="section-fade-in">
      {/* 세션 만료 안내 배너 */}
      {showExpiredBanner && (
        <div className="fixed top-16 left-0 right-0 z-50 flex justify-center px-4 pointer-events-none">
          <div className="flex items-center gap-3 bg-amber-50 border border-amber-300 text-amber-800 text-sm font-medium px-5 py-3 rounded-2xl shadow-lg pointer-events-auto max-w-lg w-full">
            <span className="text-base">⚠️</span>
            <span className="flex-1">로그인 세션이 만료되었어요. 다시 로그인해 주세요.</span>
            <button
              onClick={() => { setShowExpiredBanner(false); openLogin(); }}
              className="text-amber-700 font-bold underline underline-offset-2 whitespace-nowrap hover:text-amber-900"
            >
              로그인
            </button>
            <button
              onClick={() => setShowExpiredBanner(false)}
              className="text-amber-400 hover:text-amber-600 ml-1"
            >
              ✕
            </button>
          </div>
        </div>
      )}
      {/* Hero Section */}
      <section className="bg-seulgeum-bg pt-24 pb-28 px-6">
        <div className="max-w-4xl mx-auto text-center">
          <div className="inline-block bg-blue-100 text-seulgeum-blue px-5 py-2 rounded-full text-sm font-bold mb-6">
            금융 사기 예방 시뮬레이션 게임
          </div>
          <h2 className="text-5xl md:text-[64px] font-black text-gray-900 leading-tight mb-6 tracking-tight">
            6개월 동안 금융을
            <br />
            <span className="text-seulgeum-blue">슬기롭게 살아남아라</span>
          </h2>
          <p className="text-lg text-gray-600 font-medium mb-12 max-w-xl mx-auto leading-relaxed">
            실제 같은 금융 사기 시나리오를 경험하는 시뮬레이션 게임으로 연습해요.
            <br />
            올바른 선택을 배우고, 사이버범죄로부터 스스로를 지키는 능력!
          </p>

          <div className="flex flex-col sm:flex-row justify-center gap-4">
            {!isLoggedIn ? (
              <>
                <button
                  onClick={openLogin}
                  className="bg-seulgeum-blue text-white text-xl font-bold px-10 py-4 rounded-2xl shadow-lg shadow-blue-200 hover:bg-blue-700 hover:-translate-y-1 transition-all"
                >
                  지금 시작하기
                </button>
              </>
            ) : (
              <>
                {hasActiveSession && (
                  <button
                    onClick={handleResumeGame}
                    className="bg-seulgeum-blue text-white text-xl font-bold px-10 py-4 rounded-2xl shadow-lg shadow-blue-200 hover:bg-blue-700 hover:-translate-y-1 transition-all flex items-center justify-center gap-2"
                  >
                    <span>▶</span> 이어하기
                  </button>
                )}
                <button
                  onClick={handleNewGame}
                  className="bg-white text-seulgeum-blue border-2 border-seulgeum-blue text-xl font-bold px-10 py-4 rounded-2xl hover:bg-blue-50 transition-all shadow-sm"
                >
                  새로 시작하기
                </button>
              </>
            )}
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="max-w-5xl mx-auto px-6 py-24">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-12">
          <FeatureCard emoji="🎭" title="실전 금융 시나리오" desc="현실적인 보이스피싱, 불법 대출, 투자 사기 상황을 직접 경험하며 대처 방법을 익혀요." />
          <FeatureCard emoji="🧠" title="캐릭터 성장 스토리" desc="사이버범죄 시나리오를 직접 해결하면서 금융 사기 유형을 자연스럽게 배웁니다." />
          <FeatureCard emoji="📈" title="AI 맞춤 리포트" desc="게임을 마치면 나의 소비 습관과 사기 방어 점수를 AI가 분석해 리포트를 줍니다." />
        </div>
      </section>
    </main>
  );
};

const FeatureCard = ({ emoji, title, desc }: { emoji: string; title: string; desc: string }) => (
  <div className="text-left">
    <div className="text-5xl mb-6">{emoji}</div>
    <h3 className="text-2xl font-bold text-gray-900 mb-4">{title}</h3>
    <p className="text-gray-500 font-medium leading-relaxed">{desc}</p>
  </div>
);
