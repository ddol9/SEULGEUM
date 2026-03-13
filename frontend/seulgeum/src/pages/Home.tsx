import { useAuthStore } from '@/stores/useAuthStore';

interface HomeProps {
  onLoginClick: () => void;
  onStartGame: () => void;
}

export const Home = ({ onLoginClick, onStartGame }: HomeProps) => {
  const { isLoggedIn, savedProgress } = useAuthStore();

  return (
    <main className="section-fade-in">
      {/* Hero Section */}
      <section className="bg-seulgeum-bg pt-24 pb-28 px-6">
        <div className="max-w-4xl mx-auto text-center">
          <div className="inline-block bg-blue-100 text-seulgeum-blue px-5 py-2 rounded-full text-sm font-bold mb-6">
            금융 사기 예방 시뮬레이션
          </div>
          <h2 className="text-5xl md:text-[64px] font-black text-gray-900 leading-tight mb-6 tracking-tight">
            6개월 만에 모으는<br />
            <span className="text-seulgeum-blue">나만의 갤럭시북</span>
          </h2>
          <p className="text-lg text-gray-600 font-medium mb-12 max-w-xl mx-auto leading-relaxed">
            어려운 금융 용어 대신 실생활 시뮬레이션으로 배워요.<br />
            안전하게 돈을 모으고, 보이스피싱으로부터 나를 지키는 연습!
          </p>
          
          <div className="flex flex-col sm:flex-row justify-center gap-4">
            {!isLoggedIn ? (
              <>
                <button
                  onClick={onLoginClick}
                  className="bg-seulgeum-blue text-white text-xl font-bold px-10 py-4 rounded-2xl shadow-lg shadow-blue-200 hover:bg-blue-700 hover:-translate-y-1 transition-all"
                >
                  지금 게임 시작하기
                </button>
                <button className="bg-white text-gray-800 border border-gray-200 text-xl font-bold px-10 py-4 rounded-2xl hover:bg-gray-50 transition-all shadow-sm">
                  튜토리얼 보기
                </button>
              </>
            ) : (
              <>
                {savedProgress && (
                  <button
                    onClick={onStartGame}
                    className="bg-seulgeum-blue text-white text-xl font-bold px-10 py-4 rounded-2xl shadow-lg shadow-blue-200 hover:bg-blue-700 hover:-translate-y-1 transition-all flex items-center justify-center gap-2"
                  >
                    <span>▶️</span> 이어서 하기
                  </button>
                )}
                <button
                  onClick={onStartGame}
                  className="bg-seulgeum-blue text-white text-xl font-bold px-10 py-4 rounded-2xl shadow-lg shadow-blue-200 hover:bg-blue-700 hover:-translate-y-1 transition-all"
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
          <FeatureCard emoji="🥸" title="진짜 같은 상황" desc="친구의 돈 빌려달라는 문자, 편의점 알바 월급 관리 등 실생활 문제를 해결해요." />
          <FeatureCard emoji="🚨" title="강력한 사기 방어" desc="보이스피싱, 스미싱 문자를 직접 구별해보며 금융 사기 대응 능력을 키웁니다." />
          <FeatureCard emoji="📈" title="AI 맞춤 리포트" desc="게임을 마치면 나의 소비 습관과 사기 방어 점수를 AI가 분석해 리포트를 줍니다." />
        </div>
      </section>
    </main>
  );
};

// 작은 컴포넌트는 같은 파일 아래에 두면 관리가 편합니다.
const FeatureCard = ({ emoji, title, desc }: { emoji: string; title: string; desc: string }) => (
  <div className="text-left">
    <div className="text-5xl mb-6">{emoji}</div>
    <h3 className="text-2xl font-bold text-gray-900 mb-4">{title}</h3>
    <p className="text-gray-500 font-medium leading-relaxed">{desc}</p>
  </div>
);