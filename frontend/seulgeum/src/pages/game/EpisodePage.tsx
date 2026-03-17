/**
 * EpisodePage.tsx
 * 1~3주차 에피소드 대화 + 선택지(모달) + 선택 결과를 처리하는 페이지.
 */
import { useEffect } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';
import { DialogueViewer } from '@/components/game/common/DialogueViewer';
import { ChoiceModal } from '@/components/game/modal/ChoiceModal';

export const EpisodePage = () => {
  const {
    subPhase,
    currentEpisode,
    choiceResult,
    isLoading,
    error,
    loadEpisode,
    submitChoice,
    advanceAfterChoiceResult,
  } = useGameStore();

  useEffect(() => {
    if (!currentEpisode) {
      loadEpisode();
    }
  }, []);

  if (isLoading && !currentEpisode) {
    return (
      <GameLayout>
        <LoadingScreen />
      </GameLayout>
    );
  }

  if (error) {
    return (
      <GameLayout>
        <ErrorScreen message={error} onRetry={loadEpisode} />
      </GameLayout>
    );
  }

  if (!currentEpisode) return null;

  const hasChoices = (currentEpisode.choices?.length ?? 0) > 0;

  return (
    <GameLayout>
      {/* 대화창: 화면 하단 고정 */}
      <div className="absolute bottom-0 left-0 right-0">
        {subPhase === 'choice-result' && choiceResult ? (
          <DialogueViewer
            dialogues={choiceResult.dialogues}
            onComplete={advanceAfterChoiceResult}
            completeLabel="주차 완료!"
            completeVariant="complete"
          />
        ) : subPhase === 'episode' ? (
          <DialogueViewer
            dialogues={currentEpisode.dialogues}
            onComplete={() =>
              useGameStore.setState({ subPhase: hasChoices ? 'choice' : 'week-complete' })
            }
            completeLabel={hasChoices ? '선택하기' : '다음'}
            completeVariant={hasChoices ? 'choice' : 'default'}
          />
        ) : null}
      </div>

      {/* 선택지: 선택지가 있는 에피소드에서만 표시 */}
      {subPhase === 'choice' && hasChoices && (
        <ChoiceModal
          choices={currentEpisode.choices!}
          onSelect={submitChoice}
          disabled={isLoading}
        />
      )}
    </GameLayout>
  );
};

// ──────────────────────────────────────────────────────────
// 공통 로딩/에러 화면
// ──────────────────────────────────────────────────────────

const LoadingScreen = () => (
  <div className="absolute inset-0 flex items-center justify-center bg-white/50">
    <div className="text-center space-y-3">
      <div className="w-10 h-10 border-2 border-seulgeum-blue border-t-transparent rounded-full animate-spin mx-auto" />
      <p className="text-gray-500 text-sm">불러오는 중...</p>
    </div>
  </div>
);

const ErrorScreen = ({ message, onRetry }: { message: string; onRetry: () => void }) => (
  <div className="absolute inset-0 flex items-center justify-center px-6 bg-white/50">
    <div className="text-center space-y-4 bg-white rounded-2xl p-6 shadow-lg">
      <p className="text-red-500 text-sm">{message}</p>
      <button
        onClick={onRetry}
        className="bg-seulgeum-blue text-white px-6 py-2.5 rounded-xl font-bold text-sm"
      >
        다시 시도
      </button>
    </div>
  </div>
);
