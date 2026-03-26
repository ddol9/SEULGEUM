/**
 * DialogueBox.tsx
 * 게임 내 대화 한 줄을 표시하는 컴포넌트.
 * speaker 필드는 서버에서 이미 한국어 표시명으로 내려옴 (닉네임, "엄마", "친구" 등)
 */
import { useAuthStore } from '@/stores/useAuthStore';
import type { ApiDialogue } from '@/types/game';

interface DialogueBoxProps {
  line: ApiDialogue;
}

function getSpeakerColor(speaker: string, nickname: string): string {
  if (speaker === nickname) return 'bg-blue-500 text-white';   // 나(ME)
  switch (speaker) {
    case '엄마':                          return 'bg-rose-800 text-white';
    case '친구':                          return 'bg-emerald-800 text-white';
    case '여자친구':
    case '남자친구':                       return 'bg-violet-800 text-white';
    case '동료':
    case '동창':
    case '지인':
    case '???':                           return 'bg-amber-800 text-white';
    default:                              return 'bg-indigo-500 text-white';
  }
}

export const DialogueBox = ({ line }: DialogueBoxProps) => {
  const { speaker, talk } = line;
  const nickname = useAuthStore((s) => s.user?.name ?? '');

  // 내레이터: 반투명 검정 배경의 중앙 텍스트
  if (speaker === '내레이터') {
    return (
      <div className="px-8 pt-5 pb-8 pr-32 bg-black/50 backdrop-blur-sm border-t border-white/10">
        <p className="text-white/90 text-lg leading-relaxed italic text-center">{talk}</p>
      </div>
    );
  }

  const badgeClass = getSpeakerColor(speaker, nickname);

  return (
    <div className="px-5 pt-4 pb-8 pr-32 bg-black/55 backdrop-blur-sm border-t border-white/10">
      <span className={`inline-block text-base font-bold px-3.5 py-1 rounded-full mb-2 ${badgeClass}`}>
        {speaker}
      </span>
      <p className="text-white text-xl leading-relaxed">{talk}</p>
    </div>
  );
};
