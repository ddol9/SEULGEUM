/**
 * DialogueViewer.tsx
 * 대화 목록을 순서대로 한 줄씩 표시한다.
 * 클릭 / Next 버튼으로 다음 대사로 넘어간다.
 * 모든 대화가 끝나면 onComplete 콜백 호출.
 */
import { useState, useMemo, useEffect } from 'react';
import { ChevronRight } from 'lucide-react';
import type { ApiDialogue } from '@/types/game';
import { DialogueBox } from './DialogueBox';

interface DialogueViewerProps {
  dialogues: ApiDialogue[];
  onComplete: () => void;
  completeLabel?: string;
  /** 마지막 대화의 버튼 스타일 */
  completeVariant?: 'default' | 'choice' | 'complete';
  /** 현재 표시 중인 대사가 바뀔 때마다 호출 (캐릭터/배경 업데이트용) */
  onDialogueChange?: (dialogue: ApiDialogue) => void;
}

const COMPLETE_BTN_CLASS: Record<string, string> = {
  default: 'bg-seulgeum-blue text-white hover:bg-blue-600',
  choice:  'bg-green-500 text-white hover:bg-green-600',
  complete: 'bg-amber-500 text-white hover:bg-amber-600',
};

export const DialogueViewer = ({
  dialogues,
  onComplete,
  completeLabel = '선택하기',
  completeVariant = 'default',
  onDialogueChange,
}: DialogueViewerProps) => {
  const [visibleIndex, setVisibleIndex] = useState(0);
  const isLast = visibleIndex >= dialogues.length - 1;

  // 현재 대사가 바뀔 때마다 (마운트 포함) 부모에게 알림
  useEffect(() => {
    if (dialogues[visibleIndex]) {
      onDialogueChange?.(dialogues[visibleIndex]);
    }
  // visibleIndex만 의존: key prop으로 씬 변경 시 컴포넌트가 리마운트되어 자동 초기화됨
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [visibleIndex]);

  const handleAdvance = () => {
    if (isLast) {
      onComplete();
    } else {
      setVisibleIndex((i) => i + 1);
    }
  };

  const currentLine = useMemo(() => dialogues[visibleIndex], [dialogues, visibleIndex]);

  // 진행 표시 (현재 / 전체)
  const progress = `${visibleIndex + 1} / ${dialogues.length}`;

  // 대화가 없으면 렌더링하지 않음
  if (!currentLine) return null;

  return (
    /* 전체 클릭 시 다음으로 */
    <div
      className="cursor-pointer select-none"
      onClick={handleAdvance}
    >
      {/* 대화 내용 */}
      <DialogueBox line={currentLine} />

      {/* 하단 컨트롤 바 */}
      <div
        className="flex items-center justify-between px-5 py-2 bg-black/45 backdrop-blur-sm border-t border-white/10"
        onClick={(e) => e.stopPropagation()}
      >
        <span className="text-xs text-white/40">{progress}</span>
        <button
          onClick={handleAdvance}
          className={`
            flex items-center gap-1 px-4 py-1.5 rounded-full text-xs font-bold transition-all shadow-sm
            ${isLast ? COMPLETE_BTN_CLASS[completeVariant] : 'bg-seulgeum-blue text-white hover:bg-blue-600'}
          `}
        >
          {isLast ? completeLabel : '다음'}
          <ChevronRight size={14} />
        </button>
      </div>
    </div>
  );
};
