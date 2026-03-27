/**
 * ChoiceModal.tsx
 * 선택지 모달: 에피소드 선택지를 중앙 모달로 표시한다.
 */
import type { ApiChoice } from '@/types/game';
import { Modal } from './Modal';

interface ChoiceModalProps {
  choices: ApiChoice[];
  onSelect: (choiceId: string) => void;
  disabled?: boolean;
}

export const ChoiceModal = ({ choices, onSelect, disabled = false }: ChoiceModalProps) => {
  return (
    <Modal title="어떻게 할까요?" onClose={() => {}} size="md" showCloseButton={false}>
      <div className="p-4 space-y-3">
        {choices.map((choice, index) => (
          <button
            key={choice.choiceId}
            onClick={() => onSelect(choice.choiceId)}
            disabled={disabled}
            className={`
              w-full text-left p-4 rounded-xl border border-gray-100 border-l-4
              border-l-seulgeum-blue
              bg-white hover:bg-blue-50 hover:border-blue-200
              active:scale-[0.98] transition-all disabled:opacity-50
              group shadow-sm flex items-start gap-3
            `}
          >
            <span
              className="flex-none w-6 h-6 rounded-full text-white text-xs font-black bg-seulgeum-blue flex items-center justify-center mt-0.5 shrink-0"
            >
              {index + 1}
            </span>
            <div className="min-w-0">
              <p className="text-gray-900 font-bold text-sm group-hover:text-blue-600 transition-colors">
                {choice.displayCost}
              </p>
              <p className="text-gray-500 text-xs mt-1 leading-relaxed">{choice.description}</p>
            </div>
          </button>
        ))}
        <p className="text-xs text-gray-400 text-center pt-1">
          선택은 저축에 영향을 미칩니다
        </p>
      </div>
    </Modal>
  );
};
