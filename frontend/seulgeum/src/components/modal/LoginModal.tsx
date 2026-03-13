import { useAuthStore } from '@/stores/useAuthStore';

interface Props {
    isOpen: boolean;
    onClose: () => void;
}

export const LoginModal = ({ isOpen, onClose }: Props) => {
    const login = useAuthStore((state) => state.login);
    const setSavedProgress = useAuthStore((state) => state.setSavedProgress);
    const setMonth = useAuthStore((state) => state.setMonth);
    const setWeek = useAuthStore((state) => state.setWeek);

    if (!isOpen) return null;

    // TODO: 실제 소셜 로그인 로직 구현 (API 호출)
    const handleSocialLogin = (provider: string) => {
        // 소셜 로그인 로직 (예: API 호출)
        const mockUser = { name: 'mockUser', provider: 'platform'};
        login(mockUser);
        setSavedProgress(false);
        setMonth(null); // 예시 값
        setWeek(null); // 예시 값
        onClose();
    };

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-6 bg-black/50 backdrop-blur-sm">
            <div className="bg-white w-full max-w-sm rounded-4xl p-8 shadow-2xl relative animate-in fade-in zoom-in duration-300">
                <button onClick={onClose} className="absolute top-6 right-6 text-gray-400 hover:text-gray-700 text-xl font-bold">×</button>
                <h3 className="text-2xl font-black mb-2 text-center text-gray-900">1초만에 시작하기</h3>
                <p className="text-center text-gray-500 text-sm mb-8 font-medium">복잡한 비밀번호 없이 로그인하세요.</p>
                
                <div className="space-y-3">
                    <button onClick={() => handleSocialLogin('google')} className="w-full bg-white border border-gray-300 text-gray-700 font-bold py-4 rounded-xl text-lg flex justify-center items-center gap-2">
                        구글로 계속하기
                    </button>
                </div>
            </div>
        </div>
    )
}