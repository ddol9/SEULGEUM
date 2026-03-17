/**
 * LearningPage.tsx
 * 4주차 학습 내용을 보여주는 페이지.
 */

import { useEffect, useState } from 'react';
import { ChevronRight } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';

export const LearningPage = () => {
  const {
    learningContent,
    isLoading,
    error,
    loadLearning,
    completeWeekAndAdvance,
    month,
  } = useGameStore();

  // 버튼 클릭 시 store의 month가 즉시 갱신되어 텍스트가 바뀌는 것을 방지
  // 마운트 시점의 값을 고정해서 사용
  const [displayMonth] = useState(month);

  useEffect(() => {
    if (!learningContent) {
      loadLearning();
    }
  }, []);

  if (isLoading && !learningContent) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center bg-white/50">
          <div className="w-10 h-10 border-2 border-seulgeum-blue border-t-transparent rounded-full animate-spin" />
        </div>
      </GameLayout>
    );
  }

  if (error) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center px-6 bg-white/50">
          <div className="text-center space-y-4 bg-white rounded-2xl p-6 shadow-lg">
            <p className="text-red-500 text-sm">{error}</p>
            <button onClick={loadLearning} className="bg-seulgeum-blue text-white px-6 py-2.5 rounded-xl font-bold text-sm">
              다시 시도
            </button>
          </div>
        </div>
      </GameLayout>
    );
  }

  if (!learningContent) return null;

  return (
    <GameLayout hideSideButtons>
      {/* 학습 콘텐츠: 화면 중앙에 스크롤리스트 */}
      <div className="absolute inset-0 overflow-y-auto px-8 py-16">
        <div className="max-w-2xl mx-auto space-y-6">
          {/* 헤더 */}
          <div>
            <span className="inline-block bg-blue-100 text-blue-700 text-xs font-bold px-3 py-1 rounded-full">
              {displayMonth}월 4주차 학습
            </span>
            <h2 className="text-gray-900 text-2xl font-black mt-3">{learningContent.title}</h2>
          </div>

          {/* 학습 섹션 */}
          <div className="space-y-4">
            {learningContent.sections.map((section, i) => (
              <div
                key={i}
                className="bg-white rounded-2xl px-5 py-5 space-y-2 shadow-sm border border-gray-100"
              >
                <h3 className="text-blue-600 font-bold text-sm">{section.heading}</h3>
                <p className="text-gray-700 text-sm leading-relaxed whitespace-pre-line">
                  {section.body}
                </p>
              </div>
            ))}
          </div>

          {/* 완료 버튼 */}
          <button
            onClick={completeWeekAndAdvance}
            disabled={isLoading}
            className="w-full bg-seulgeum-blue text-white py-4 rounded-2xl font-bold text-base flex items-center justify-center gap-2 hover:bg-blue-600 transition-all disabled:opacity-50 shadow-lg"
          >
            {displayMonth >= 6 ? '게임 완료!' : `${displayMonth + 1}월로 이동`}
            <ChevronRight size={18} />
          </button>
        </div>
      </div>
    </GameLayout>
  );
};
