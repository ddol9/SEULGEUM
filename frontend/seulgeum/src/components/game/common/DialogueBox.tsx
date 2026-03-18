/**
 * DialogueBox.tsx
 * 게임 내 대화 한 줄을 표시하는 컴포넌트.
 * 16:9 가로 레이아웃의 하단 대화창 스타일.
 * 화자 이름 배지 + 대사 텍스트로 구성.
 */
import type { ApiDialogue } from '@/types/game';

interface DialogueBoxProps {
  line: ApiDialogue;
}

/** speaker → 한국어 표시명 */
const SPEAKER_LABEL: Record<string, string> = {
  ME: '나',
  MOM: '엄마',
  FRIEND: '친구',
  PARTNER: '파트너',
  NPC: 'NPC',
  SYSTEM: '내레이터',
};

const SPEAKER_COLOR: Record<string, string> = {
  ME: 'bg-blue-500 text-white',
  MOM: 'bg-pink-400 text-white',
  FRIEND: 'bg-emerald-500 text-white',
  PARTNER: 'bg-violet-500 text-white',
  NPC: 'bg-orange-400 text-white',
};

export const DialogueBox = ({ line }: DialogueBoxProps) => {
  const { speaker, talk } = line;

  // SYSTEM = 내레이터: 반투명 검정 배경의 중앙 텍스트
  if (speaker === 'SYSTEM') {
    return (
      <div className="px-8 py-4 bg-black/60 backdrop-blur-sm border-t border-white/10">
        <p className="text-white/90 text-sm leading-relaxed italic text-center">{talk}</p>
      </div>
    );
  }

  const label = SPEAKER_LABEL[speaker] ?? speaker;
  const badgeClass = SPEAKER_COLOR[speaker] ?? 'bg-indigo-500 text-white';

  return (
    <div className="px-5 py-4 bg-white/95 backdrop-blur-sm border-t border-gray-200 shadow-lg">
      <span className={`inline-block text-xs font-bold px-3 py-0.5 rounded-full mb-2 ${badgeClass}`}>
        {label}
      </span>
      <p className="text-gray-900 text-sm leading-relaxed">{talk}</p>
    </div>
  );
};
