/**
 * QuizPage.tsx
 * 2~6월 0주차 퀴즈 진행 페이지.
 */

import { useEffect } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';
import { QuizCard } from '@/components/game/quiz/QuizCard';

export const QuizPage = () => {
  const {
    quizList,
    currentQuizIndex,
    lastQuizResult,
    isLoading,
    error,
    month,
    loadQuiz,
    submitQuizAnswer,
    nextQuiz,
    clearQuizResult,
  } = useGameStore();

  useEffect(() => {
    if (quizList.length === 0) {
      loadQuiz();
    }
  }, []);

  const currentQuiz = quizList[currentQuizIndex];

  if (isLoading && quizList.length === 0) {
    return (
      <GameLayout>
          <div className="absolute inset-0 flex flex-col pt-12 overflow-auto">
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
            <button
              onClick={loadQuiz}
              className="bg-seulgeum-blue text-white px-6 py-2.5 rounded-xl font-bold text-sm"
            >
              다시 시도
            </button>
          </div>
        </div>
      </GameLayout>
    );
  }

  return (
    <GameLayout>
      {/* GameLayout 헤더 아래 전체 영역: 스크롤 없이 꽉 채움 */}
      <div className="absolute inset-0 flex flex-col pt-12 overflow-hidden">
        {/* 퀴즈 헤더 */}
        <div className="shrink-0 px-6 pt-7 pb-5">
          <p className="text-seulgeum-blue/80 text-sm font-semibold uppercase tracking-widest">월간 퀴즈</p>
          <h2 className="text-seulgeum-blue text-xl font-black mt-0.5">{month}월 금융 상식 확인</h2>
          <p className="text-gray-500 text-base mt-0.5">지난 달에 배운 내용을 확인해볼게요!</p>
        </div>

        {/* 퀴즈 콘텐츠: 남은 공간 꽉 채우고 스크롤 없음 */}
        <div className="flex-1 overflow-hidden px-6 pb-3">
          {currentQuiz ? (
            <QuizCard
              key={currentQuizIndex}
              quiz={currentQuiz}
              result={lastQuizResult}
              isLoading={isLoading}
              onAnswer={submitQuizAnswer}
              onNext={nextQuiz}
              onRetry={clearQuizResult}
              quizNumber={currentQuizIndex + 1}
              totalQuizzes={quizList.length}
            />
          ) : (
            <div className="flex items-center justify-center h-full">
              <p className="text-black/40 text-sm">퀴즈 데이터를 불러올 수 없습니다.</p>
            </div>
          )}
        </div>
      </div>
    </GameLayout>
  );
};
