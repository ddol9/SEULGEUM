/**
 * EpisodeTitlePage.tsx
 * STORY 에피소드 시작 전 표시되는 타이틀 화면.
 * 주차 정보와 에피소드 제목을 보여주고 "시작하기" 버튼으로 본편 진입.
 */

import { ChevronRight } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';

export const EpisodeTitlePage = () => {
  const { month, week, currentEpisode, startEpisode } = useGameStore();

  if (!currentEpisode) return null;

  return (
    <GameLayout hideHeader hideSideButtons>
      <div className="absolute inset-0 flex flex-col items-center justify-center px-6">
        <div className="bg-white/90 backdrop-blur-sm rounded-3xl shadow-2xl px-10 py-12 w-full max-w-md flex flex-col items-center gap-6">
          {/* 주차 서브텍스트 */}
          <span className="text-sm font-semibold text-blue-500 tracking-widest uppercase">
            {month}월 {week}주차
          </span>

          {/* 에피소드 타이틀 */}
          <h1 className="text-2xl font-black text-gray-900 text-center leading-snug">
            {currentEpisode.title}
          </h1>

          {/* 구분선 */}
          <div className="w-12 h-1 rounded-full bg-blue-200" />

          {/* 시작하기 버튼 */}
          <button
            onClick={startEpisode}
            className="mt-2 flex items-center gap-2 px-8 py-3 rounded-full bg-blue-500 hover:bg-blue-600 active:scale-95 transition-all text-white font-bold text-base shadow-lg shadow-blue-200"
          >
            시작하기
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      </div>
    </GameLayout>
  );
};
