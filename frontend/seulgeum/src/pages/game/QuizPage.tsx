/**
 * QuizPage.tsx
 * 월간 퀴즈 진행 + 결과 표시.
 * 각 문제별 isAnswer 필드로 즉시 피드백 (API 호출 없음).
 * 모든 답변 완료 후 submitAllQuizAnswers()로 일괄 제출.
 */

import { useState } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';
import { QuizCard } from '@/components/game/quiz/QuizCard';
import { ChevronRight } from 'lucide-react';

export const QuizPage = () => {
  const {
    currentQuiz,
    quizSummary,
    subPhase,
    isLoading,
    error,
    month,
    week,
    balance,
    submitQuizAnswer,
    finalizeQuiz,
    advanceFromQuizResult,
    loadEpisode,
  } = useGameStore();

  // 현재 문제 인덱스
  const [questionIndex, setQuestionIndex] = useState(0);

  const handleAnswer = async (choiceId: string, isFirstAttempt: boolean): Promise<{ isCorrect: boolean; description: string }> => {
    if (!currentQuiz) return { isCorrect: false, description: '' };
    const questionId = currentQuiz.questions[questionIndex].questionId;
    const result = await submitQuizAnswer(questionId, choiceId, isFirstAttempt);
    return result ?? { isCorrect: false, description: '' };
  };

  const handleNext = () => {
    if (!currentQuiz) return;
    const isLast = questionIndex >= currentQuiz.questions.length - 1;
    if (isLast) {
      finalizeQuiz();
    } else {
      setQuestionIndex((i) => i + 1);
    }
  };

  // ── 오류 화면 ────────────────────────────────────────────────────────────
  if (error) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center px-6 bg-white/50">
          <div className="text-center space-y-4 bg-white rounded-2xl p-6 shadow-lg">
            <p className="text-red-500 text-sm">{error}</p>
            <button
              onClick={() => loadEpisode(month, week)}
              className="bg-seulgeum-blue text-white px-6 py-2.5 rounded-xl font-bold text-sm"
            >
              다시 시도
            </button>
          </div>
        </div>
      </GameLayout>
    );
  }

  // ── 퀴즈 결과 화면 (quiz-result) ─────────────────────────────────────────
  if (subPhase === 'quiz-result' && quizSummary) {
    const totalQuestions = currentQuiz?.questions.length ?? 5;
    return (
      <GameLayout hideHeader hideSideButtons>
        <div className="absolute inset-0 flex flex-col items-center justify-center px-6 gap-6">
          <div className="bg-white/90 backdrop-blur-sm rounded-3xl shadow-2xl p-8 w-full max-w-sm space-y-6">
            <div className="text-center">
              <div className="text-5xl mb-3">🎊</div>
              <h2 className="text-gray-900 text-xl font-black">{month}월 퀴즈 완료!</h2>
              <p className="text-gray-500 text-sm mt-1">
                {totalQuestions}문제 중{' '}
                <span className="font-bold text-seulgeum-blue">{quizSummary.correctCount}개</span>{' '}
                정답
              </p>
            </div>

            <div className="space-y-3">
              <div className="bg-blue-50 rounded-2xl px-5 py-4">
                <p className="text-xs font-semibold text-gray-400 mb-1">정답 보너스</p>
                <p className="text-2xl font-black text-seulgeum-blue">
                  +{new Intl.NumberFormat('ko-KR').format(quizSummary.bonusAmount)}원
                </p>
              </div>
              <div className="bg-gray-50 rounded-2xl px-5 py-4">
                <p className="text-xs font-semibold text-gray-400 mb-1">현재 잔액</p>
                <p className="text-2xl font-black text-gray-900">
                  {new Intl.NumberFormat('ko-KR').format(quizSummary.balanceAfter)}원
                </p>
              </div>
            </div>

            <button
              onClick={advanceFromQuizResult}
              disabled={isLoading}
              className="w-full bg-seulgeum-blue text-white py-3.5 rounded-2xl font-bold text-sm flex items-center justify-center gap-2 hover:bg-blue-600 transition-all disabled:opacity-50 shadow-lg"
            >
              {isLoading ? '로딩 중...' : `${month}월 에피소드 시작!`}
              <ChevronRight size={16} />
            </button>
          </div>
        </div>
      </GameLayout>
    );
  }

  // ── 퀴즈 진행 화면 ───────────────────────────────────────────────────────
  if (!currentQuiz) {
    return (
      <GameLayout>
        <div className="absolute inset-0 flex items-center justify-center">
          <div className="w-10 h-10 border-2 border-seulgeum-blue border-t-transparent rounded-full animate-spin" />
        </div>
      </GameLayout>
    );
  }

  const currentQuestion = currentQuiz.questions[questionIndex];

  return (
    <GameLayout>
      <div className="absolute inset-0 flex flex-col overflow-y-auto">
        {/* 헤더 + 카드 전체를 세로 중앙 정렬 */}
        <div className="flex-1 flex flex-col justify-center px-6 py-6 gap-4">
          {/* 퀴즈 헤더 */}
          <div>
            <p className="text-seulgeum-blue/80 text-base font-semibold uppercase tracking-widest">월간 퀴즈</p>
            <h2 className="text-seulgeum-blue text-3xl font-black mt-0.5">{month}월 금융 상식 확인</h2>
            <p className="text-gray-500 text-lg mt-1">지금까지 배운 내용을 확인해보세요!</p>
            <p className="text-sm text-amber-600 font-semibold mt-2">💡 첫 시도에 맞히면 문제당 +5만원 보너스!</p>
          </div>

          {currentQuestion ? (
            <QuizCard
              key={questionIndex}
              question={currentQuestion}
              onAnswer={handleAnswer}
              onNext={handleNext}
              questionNumber={questionIndex + 1}
              totalQuestions={currentQuiz.questions.length}
            />
          ) : (
            <div className="flex items-center justify-center h-full">
              <p className="text-black/40 text-sm">퀴즈 데이터를 불러오지 못했습니다.</p>
            </div>
          )}
        </div>

        {/* 제출 로딩 오버레이 */}
        {isLoading && (
          <div className="absolute inset-0 z-50 flex items-center justify-center bg-white/70">
            <div className="text-center space-y-2">
              <div className="w-10 h-10 border-2 border-seulgeum-blue border-t-transparent rounded-full animate-spin mx-auto" />
              <p className="text-gray-600 text-sm font-medium">답안 제출 중...</p>
            </div>
          </div>
        )}
      </div>
    </GameLayout>
  );
};
