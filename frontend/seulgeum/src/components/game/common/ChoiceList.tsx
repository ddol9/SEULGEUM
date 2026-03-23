/**
 * ChoiceList.tsx
 * 에피소드 선택지 목록을 표시하는 컴포넌트.
 */

import type { Choice } from '@/types/game';

interface ChoiceListProps {
  choices: Choice[];
  onSelect: (choiceId: string) => void;
  disabled?: boolean;
}

export const ChoiceList = ({ choices, onSelect, disabled = false }: ChoiceListProps) => {
  return (
    <div className="p-4 space-y-3 bg-black/40 backdrop-blur-sm">
      {choices.map((choice) => (
        <ChoiceButton
          key={choice.choiceId}
          choice={choice}
          onSelect={onSelect}
          disabled={disabled}
        />
      ))}
    </div>
  );
};

// ──────────────────────────────────────────────────────────

interface ChoiceButtonProps {
  choice: Choice;
  onSelect: (choiceId: string) => void;
  disabled: boolean;
}

const ChoiceButton = ({ choice, onSelect, disabled }: ChoiceButtonProps) => {
  return (
    <button
      onClick={() => onSelect(choice.choiceId)}
      disabled={disabled}
      className="
        w-full text-left p-4 rounded-lg
        bg-white/10 border border-white/20
        hover:bg-seulgeum-blue/50 hover:border-seulgeum-blue
        active:scale-[0.98]
        transition-all disabled:opacity-50
        group
      "
    >
      <p className="text-white font-bold text-base">{choice.displayCost}</p>
      <p className="text-white/70 text-sm mt-1 leading-relaxed">{choice.description}</p>
    </button>
  );
};
