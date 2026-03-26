/**
 * GamePlay.tsx
 * 게임 플레이 중 subPhase에 따라 적절한 페이지를 렌더링하는 라우터.
 * App.tsx에서 phase === 'playing' 일 때 이 컴포넌트를 표시한다.
 */

import { useEffect, useRef } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { EpisodePage } from './game/EpisodePage';
import { EpisodeTitlePage } from './game/EpisodeTitlePage';
import { QuizPage } from './game/QuizPage';
import { LearningPage } from './game/LearningPage';
import { WeekCompletePage } from './game/WeekCompletePage';

export const GamePlay = () => {
  const subPhase = useGameStore((s) => s.subPhase);
  const audioRef = useRef<HTMLAudioElement | null>(null);

  // 게임 플레이 진입 시 BGM 재생, 언마운트(phase 종료) 시 정지
  useEffect(() => {
    const audio = new Audio('/assets/bgm/bgm.mp3');
    audio.loop = true;
    audio.volume = 0.4;
    audioRef.current = audio;
    audio.play().catch(() => {
      // 브라우저 자동재생 정책으로 차단된 경우 무시
    });
    return () => {
      audio.pause();
      audio.src = '';
    };
  }, []);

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
