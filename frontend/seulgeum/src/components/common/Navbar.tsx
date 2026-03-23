import { useNavigate, useLocation } from 'react-router-dom';
import { useAuthStore } from '@/stores/useAuthStore';
import { logoutUser } from '@/services/gameService';

interface NavbarProps {
  onOpenLogin: () => void;
}

export const Navbar = ({ onOpenLogin }: NavbarProps) => {
  const { isLoggedIn, user, logout } = useAuthStore();
  const navigate = useNavigate();
  const location = useLocation();
  const currentTab = location.pathname === '/report' ? 'report' : 'home';

  return (
    <nav className="bg-white/90 backdrop-blur-md sticky top-0 z-40">
      <div className="max-w-6xl mx-auto px-6 h-20 flex items-center justify-between">
        <h1
          onClick={() => navigate('/')}
          className="text-2xl font-extrabold text-seulgeum-blue tracking-tighter cursor-pointer flex items-center gap-2"
        >
          슬기로운 금융생활
        </h1>
        
        <div className="flex items-center gap-8 h-full">
          {!isLoggedIn ? (
            <button 
              onClick={onOpenLogin}
              className="bg-seulgeum-blue text-white font-bold px-6 py-2.5 rounded-xl hover:bg-blue-700 transition-all shadow-sm"
            >
              로그인 / 시작하기
            </button>
          ) : (
            <div className="flex gap-8 items-center h-full">
              <button
                onClick={() => navigate('/')}
                className={`px-2 h-full flex items-center font-semibold transition-all ${
                  currentTab === 'home' ? 'text-seulgeum-blue border-b-3 border-seulgeum-blue font-extrabold' : 'text-gray-500 hover:text-seulgeum-blue'
                }`}
              >
                홈
              </button>
              <button
                onClick={() => navigate('/report')}
                className={`px-2 h-full flex items-center font-semibold transition-all ${
                  currentTab === 'report' ? 'text-seulgeum-blue border-b-3 border-seulgeum-blue font-extrabold' : 'text-gray-500 hover:text-seulgeum-blue'
                }`}
              >
                나의 리포트
              </button>
              <div className="flex items-center gap-3 ml-4 border-l pl-8">
                <span className="font-bold text-gray-800">
                  <span className="text-seulgeum-blue">{user?.name || '사용자'}</span> 님
                </span>
                <button 
                  onClick={async () => {
                    if (confirm('로그아웃 하시겠어요?')) {
                      try { await logoutUser(); } catch { /* 서버 오류여도 로컬 상태는 초기화 */ }
                      logout();
                    }
                  }}
                  className="text-sm text-gray-400 hover:text-gray-600 underline"
                >
                  로그아웃
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
};