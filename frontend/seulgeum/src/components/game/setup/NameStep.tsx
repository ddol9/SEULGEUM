import { useState } from 'react';
import { ChevronRight, User } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { SetupStepIndicator } from './SetupStepIndicator';

interface NameStepProps {
  onNext: () => void;
}

export const NameStep = ({ onNext }: NameStepProps) => {
  const setCharacterName = useGameStore((s) => s.setCharacterName);
  const [inputValue, setInputValue] = useState('');

  const canProceed = inputValue.trim().length > 0;

  const handleNext = () => {
    if (!canProceed) return;
    setCharacterName(inputValue.trim());
    onNext();
  };

  return (
    <div className="min-h-screen bg-linear-to-b from-blue-500 to-blue-600 flex flex-col items-center justify-center px-6">
      <SetupStepIndicator currentStep={1} />

      <div className="w-full max-w-xs bg-white rounded-3xl shadow-2xl px-7 py-8 animate-in fade-in slide-in-from-bottom-3 duration-400">
        {/* 아이콘 – 텍스트와 함께 이중 부호화 지원 */}
        <div className="flex justify-center mb-5" aria-hidden="true">
          <div className="w-16 h-16 rounded-2xl bg-blue-500 flex items-center justify-center shadow-lg">
            <User className="w-8 h-8 text-white" />
          </div>
        </div>

        <h2 className="text-xl font-black text-gray-900 text-center mb-2">
          이름을 알려주세요
        </h2>
        <p className="text-sm text-gray-500 text-center mb-6">
          게임에서 사용할 이름입니다
        </p>

        {/* 입력 필드 – Visible Label을 위해 sr-only 대신 별도 p 태그 활용 */}
        <div className="mb-4">
          <label htmlFor="character-name" className="sr-only">
            게임 내 이름
          </label>
          <input
            id="character-name"
            type="text"
            value={inputValue}
            onChange={(e) => setInputValue(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleNext()}
            placeholder="이름을 입력하세요"
            maxLength={10}
            autoFocus
            className="w-full px-4 py-3.5 rounded-2xl border-2 border-gray-200 text-center
                       text-base font-semibold text-gray-800 placeholder-gray-400
                       focus:border-seulgeum-blue focus:outline-none transition-colors"
          />
        </div>

        <button
          onClick={handleNext}
          disabled={!canProceed}
          aria-disabled={!canProceed}
          className={`w-full py-3.5 rounded-2xl font-bold text-white text-base
                      flex items-center justify-center gap-2 transition-all ${
            canProceed
              ? 'bg-seulgeum-blue hover:bg-blue-700 active:scale-95 shadow-lg shadow-blue-200'
              : 'bg-blue-300 cursor-not-allowed'
          }`}
        >
          다음으로
          <ChevronRight className="w-5 h-5" aria-hidden="true" />
        </button>
      </div>
    </div>
  );
};
