/**
 * DialogueBox.tsx
 * 게임 내 대화 한 줄을 표시하는 컴포넌트.
 * 16:9 가로 레이아웃의 하단 대화창 스타일.
 * 화자 이름 배지 + 대사 텍스트로 구성.
 */
import type { DialogueLine } from '@/types/game';

interface DialogueBoxProps {
  line: DialogueLine;
}

const SPEAKER_COLOR: Record<string, string> = {
  '나':   'bg-blue-500 text-white',
  '엄마': 'bg-pink-400 text-white',
  '동료': 'bg-emerald-500 text-white',
  'Mike': 'bg-orange-400 text-white',
};

export const DialogueBox = ({ line }: DialogueBoxProps) => {
  const { speaker, text } = line;

  // 내레이터: 반투명 검정 배경의 중앙 텍스트
  if (speaker === '내레이터') {
    return (
      <div className="px-8 py-4 bg-black/60 backdrop-blur-sm border-t border-white/10">
        <p className="text-white/90 text-sm leading-relaxed italic text-center">{text}</p>
      </div>
    );
  }

  const badgeClass = SPEAKER_COLOR[speaker] ?? 'bg-indigo-500 text-white';

  return (
    <div className="px-5 py-4 bg-white/95 backdrop-blur-sm border-t border-gray-200 shadow-lg">
      {/* 화자 이름 배지 */}
      <span className={`inline-block text-xs font-bold px-3 py-0.5 rounded-full mb-2 ${badgeClass}`}>
        {speaker}
      </span>
      {/* 대사 */}
      <p className="text-gray-900 text-sm leading-relaxed">{text}</p>
    </div>
  );
};
