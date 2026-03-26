/**
 * LearningPage.tsx
 * 4주차 SEMINAR 내용을 보여주는 페이지.
 */

import { useState } from 'react';
import { ChevronRight } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';

export const LearningPage = () => {
  const {
    currentSeminar,
    isLoading,
    error,
    completeLearning,
    month,
    week,
    loadEpisode,
  } = useGameStore();

  const [displayMonth] = useState(month);

  if (error) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center px-6 bg-white/50">
          <div className="text-center space-y-4 bg-white rounded-2xl p-6 shadow-lg">
            <p className="text-red-500 text-sm">{error}</p>
            <button onClick={() => loadEpisode(month, week)} className="bg-seulgeum-blue text-white px-6 py-2.5 rounded-xl font-bold text-sm">
              다시 시도
            </button>
          </div>
        </div>
      </GameLayout>
    );
  }

  if (isLoading && !currentSeminar) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center bg-white/50">
          <div className="w-10 h-10 border-2 border-seulgeum-blue border-t-transparent rounded-full animate-spin" />
        </div>
      </GameLayout>
    );
  }

  if (!currentSeminar) return null;

  return (
    <GameLayout hideSideButtons>
      <div className="absolute inset-0 overflow-y-auto px-8 py-16">
        <div className="max-w-2xl mx-auto space-y-6">
          {/* 헤더 */}
          <div>
            <span className="inline-block bg-blue-100 text-blue-700 text-sm font-bold px-3 py-1 rounded-full">
              {displayMonth}월 4주차 학습
            </span>
            <h2 className="text-gray-900 text-3xl font-black mt-3">{currentSeminar.seminarTitle}</h2>
            {currentSeminar.summary && (
              <p className="text-gray-500 text-base mt-2 leading-relaxed">{currentSeminar.summary}</p>
            )}
          </div>

          {/* 학습 본문 */}
          <div className="space-y-4">
            {currentSeminar.sections
              .slice()
              .sort((a, b) => a.displayOrder - b.displayOrder)
              .map((section) => (
                <div key={section.id} className="bg-white rounded-2xl px-5 py-5 shadow-sm border border-gray-100">
                  <h3 className="text-seulgeum-blue font-bold text-xl mb-3 pl-3 border-l-4 border-seulgeum-blue">{section.title}</h3>
                  {section.summary && (
                    <p className="text-gray-500 text-sm mb-3">{section.summary}</p>
                  )}
                  <div className="space-y-3">
                    {section.slidePoints
                      .slice()
                      .sort((a, b) => a.displayOrder - b.displayOrder)
                      .map((point) => (
                        <div key={point.id}>
                          <p className="text-gray-600 font-semibold text-sm mb-3 bg-gray-50 px-2 py-0.5 rounded-md inline-block">{point.header}</p>
                          {point.description && (
                            <p className="text-gray-500 text-sm mb-1">{point.description}</p>
                          )}
                          <ul className="space-y-1">
                            {point.slideItems
                              .slice()
                              .sort((a, b) => a.displayOrder - b.displayOrder)
                              .map((item) => (
                                <li key={item.id} className="text-gray-700 text-base leading-relaxed flex gap-2">
                                  <span className="text-seulgeum-blue mt-0.5 shrink-0">•</span>
                                  <span>{item.content}</span>
                                </li>
                              ))}
                          </ul>
                        </div>
                      ))}
                  </div>
                </div>
              ))}
          </div>

          {/* 완료 버튼 */}
          <button
            onClick={completeLearning}
            disabled={isLoading}
            className="w-full bg-seulgeum-blue text-white py-4 rounded-2xl font-bold text-base flex items-center justify-center gap-2 hover:bg-blue-600 transition-all disabled:opacity-50 shadow-lg"
          >
            {isLoading ? '처리 중...' : '학습 완료!'}
            <ChevronRight size={18} />
          </button>
        </div>
      </div>
    </GameLayout>
  );
};


