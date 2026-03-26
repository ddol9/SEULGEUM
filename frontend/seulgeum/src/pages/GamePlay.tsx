/**
 * GamePlay.tsx
 * 게임 플레이 중 subPhase에 따라 적절한 페이지를 렌더링하는 라우터.
 * App.tsx에서 phase === 'playing' 일 때 이 컴포넌트를 표시한다.
 */

import { useGameStore } from '@/stores/useGameStore';
import { EpisodePage } from './game/EpisodePage';
import { EpisodeTitlePage } from './game/EpisodeTitlePage';
import { QuizPage } from './game/QuizPage';
import { LearningPage } from './game/LearningPage';
import { WeekCompletePage } from './game/WeekCompletePage';

export const GamePlay = () => {
  const subPhase = useGameStore((s) => s.subPhase);

  switch (subPhase) {
    case 'prologue':
    case 'episode':
    case 'choice':
    case 'choice-result':
      return <EpisodePage />;

    case 'episode-title':
      return <EpisodeTitlePage />;

    case 'quiz':
    case 'quiz-result':
      return <QuizPage />;

    case 'learning':
      return <LearningPage />;

    case 'week-complete':
      return <WeekCompletePage />;

    default:
      return <EpisodePage />;
  }
};
