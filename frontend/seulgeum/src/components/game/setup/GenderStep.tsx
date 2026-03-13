import { useState } from 'react';
import { Check, ChevronRight, User } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import type { Gender } from '@/types/game';
import { SetupStepIndicator } from './SetupStepIndicator';

interface GenderStepProps {
  characterName: string;
  onComplete: () => void;
}

const GENDER_OPTIONS: {
  value: Gender;
  label: string;
  emoji: string;
  selectedBorder: string;
  selectedBg: string;
  checkBg: string;
}[] = [
  {
    value: 'male',
    label: '남자',
    emoji: '🧔',
    selectedBorder: 'border-seulgeum-blue',
    selectedBg: 'bg-blue-50',
    checkBg: 'bg-seulgeum-blue',
  },
  {
    value: 'female',
    label: '여자',
    emoji: '👱‍♀️',
    selectedBorder: 'border-pink-400',
    selectedBg: 'bg-pink-50',
    checkBg: 'bg-pink-400',
  },
];

export const GenderStep = ({ characterName, onComplete }: GenderStepProps) => {
  const setGender = useGameStore((s) => s.setGender);
  const [selected, setSelected] = useState<Gender | null>(null);

  const handleComplete = () => {
    if (!selected) return;
    setGender(selected);
    onComplete();
  };

  return (
    <div className="min-h-screen bg-linear-to-b from-blue-500 to-blue-600 flex flex-col items-center justify-center px-6">
      <SetupStepIndicator currentStep={2} />

      <div className="w-full max-w-xs bg-white rounded-3xl shadow-2xl px-7 py-8 animate-in fade-in slide-in-from-bottom-3 duration-400">
        <div className="flex justify-center mb-5" aria-hidden="true">
          <div className="w-16 h-16 rounded-2xl bg-blue-500 flex items-center justify-center shadow-lg">
            <User className="w-8 h-8 text-white" />
          </div>
        </div>

        <h2 className="text-xl font-black text-gray-900 text-center mb-2">
          성별을 선택하세요
        </h2>
        <p className="text-sm text-gray-500 text-center mb-6">
          <span className="text-seulgeum-blue font-bold">{characterName}</span>님의 성별은?
        </p>

        {/* 선택지 – radiogroup으로 접근성 보장 */}
        <div
          className="space-y-3 mb-6"
          role="radiogroup"
          aria-label="성별 선택"
        >
          {GENDER_OPTIONS.map((opt) => {
            const isSelected = selected === opt.value;
            return (
              <button
                key={opt.value}
                role="radio"
                aria-checked={isSelected}
                onClick={() => setSelected(opt.value)}
                className={`w-full flex items-center gap-4 px-5 py-4 rounded-2xl border-2
                            transition-all text-left focus-visible:outline-2
                            focus-visible:outline-offset-2 focus-visible:outline-seulgeum-blue ${
                  isSelected
                    ? `${opt.selectedBorder} ${opt.selectedBg}`
                    : 'border-gray-200 bg-white hover:border-gray-300'
                }`}
              >
                <span className="text-2xl" aria-hidden="true">{opt.emoji}</span>
                <span className="font-bold text-gray-800 text-base flex-1">
                  {opt.label}
                </span>
                {isSelected && (
                  <div
                    className={`w-6 h-6 rounded-full flex items-center justify-center ${opt.checkBg}`}
                    aria-hidden="true"
                  >
                    <Check className="w-3.5 h-3.5 text-white" strokeWidth={3} />
                  </div>
                )}
              </button>
            );
          })}
        </div>

        <button
          onClick={handleComplete}
          disabled={!selected}
          aria-disabled={!selected}
          className={`w-full py-3.5 rounded-2xl font-bold text-white text-base
                      flex items-center justify-center gap-2 transition-all ${
            selected
              ? 'bg-seulgeum-blue hover:bg-blue-700 active:scale-95 shadow-lg shadow-blue-200'
              : 'bg-blue-300 cursor-not-allowed'
          }`}
        >
          완료
          <ChevronRight className="w-5 h-5" aria-hidden="true" />
        </button>
      </div>
    </div>
  );
};
