/**
 * EpisodePage.tsx
 * prologue / 1~3二쇱감 STORY ?먰뵾?뚮뱶 (???⑥쐞 ???+ ?좏깮吏 + 寃곌낵 ??? 泥섎━.
 */
import { useState } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';
import { DialogueViewer } from '@/components/game/common/DialogueViewer';
import { ChoiceModal } from '@/components/game/modal/ChoiceModal';

export const EpisodePage = () => {
  const {
    subPhase,
    prologueScenes,
    currentEpisode,
    choiceResult,
    isLoading,
    error,
    loadEpisode,
    month,
    week,
    completePrologue,
    advanceToChoice,
    submitChoice,
    completeChoiceResult,
  } = useGameStore();

  // 프롤로그 씬 인덱스 (씬 단위 진행)
  const [prologueSceneIndex, setPrologueSceneIndex] = useState(0);
  // STORY 에피소드에서 현재 씬 인덱스
  const [sceneIndex, setSceneIndex] = useState(0);

  // episode ?먮뒗 choice-result ?섏씠利덇? 諛붾뚮㈃ ???몃뜳??珥덇린??
  // (key prop ?쇰줈 EpisodePage 瑜??щ쭏?댄듃?섎뒗 寃껊낫??肄쒕갚 諛⑹떇???덉쟾)

  if (error) {
    return (
      <GameLayout>
        <ErrorScreen message={error} onRetry={() => loadEpisode(month, week)} />
      </GameLayout>
    );
  }

  // ?? 1. ?꾨·濡쒓렇 ???????????????????????????????????????????
  if (subPhase === 'prologue') {
    if (!prologueScenes.length) return null;
    const currentPrologueScene = prologueScenes[prologueSceneIndex];

    const handlePrologueSceneComplete = () => {
      if (prologueSceneIndex < prologueScenes.length - 1) {
        setPrologueSceneIndex((i) => i + 1);
      } else {
        completePrologue();
      }
    };

    const isLastPrologueScene = prologueSceneIndex >= prologueScenes.length - 1;

    return (
      <GameLayout asset={currentPrologueScene.backgroundKey ? { background: currentPrologueScene.backgroundKey } : undefined}>
        <div className="absolute bottom-0 left-0 right-0">
          <DialogueViewer
            key={`prologue-scene-${prologueSceneIndex}`}
            dialogues={currentPrologueScene.dialogues}
            onComplete={handlePrologueSceneComplete}
            completeLabel={isLastPrologueScene ? '게임 시작!' : '다음'}
            completeVariant={isLastPrologueScene ? 'complete' : 'default'}
          />
        </div>
      </GameLayout>
    );
  }

  // ?? 2. 寃곌낵 ?????????????????????????????????????????????
  if (subPhase === 'choice-result') {
    if (!choiceResult) return null;
    return (
      <GameLayout>
        <div className="absolute bottom-0 left-0 right-0">
          <DialogueViewer
            dialogues={choiceResult.resultDialogues}
            onComplete={completeChoiceResult}
            completeLabel="주차 완료!"
            completeVariant="complete"
          />
        </div>
      </GameLayout>
    );
  }

  // ?? 3. ?먰뵾?뚮뱶 ??/ ?좏깮吏 ???????????????????????????????
  if (isLoading && !currentEpisode) {
    return (
      <GameLayout>
        <LoadingScreen />
      </GameLayout>
    );
  }

  if (!currentEpisode) return null;

  const scenes = currentEpisode.scenes;
  const currentScene = scenes[sceneIndex];

  const handleSceneComplete = () => {
    if (sceneIndex < scenes.length - 1) {
      setSceneIndex((i) => i + 1);
    } else {
      // 紐⑤뱺 ???꾨즺 ???좏깮吏 ?쒖떆
      advanceToChoice();
    }
  };

  const backgroundKey = currentScene?.backgroundKey;

  return (
    <GameLayout asset={backgroundKey ? { background: backgroundKey } : undefined}>
      {/* ?????*/}
      {subPhase === 'episode' && currentScene && (
        <div className="absolute bottom-0 left-0 right-0">
          <DialogueViewer
            key={`scene-${sceneIndex}`}
            dialogues={currentScene.dialogues}
            onComplete={handleSceneComplete}
            completeLabel={sceneIndex < scenes.length - 1 ? '다음' : '선택하기'}
            completeVariant={sceneIndex < scenes.length - 1 ? 'default' : 'choice'}
          />
        </div>
      )}

      {/* ?좏깮吏 */}
      {subPhase === 'choice' && currentEpisode.choices.length > 0 && (
        <ChoiceModal
          choices={currentEpisode.choices}
          onSelect={(choiceId) => {
            setSceneIndex(0); // ?ㅼ쓬 ?먰뵾?뚮뱶瑜??꾪빐 ???몃뜳??珥덇린??
            submitChoice(choiceId);
          }}
          disabled={isLoading}
        />
      )}
    </GameLayout>
  );
};

// ??????????????????????????????????????????????????????????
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
