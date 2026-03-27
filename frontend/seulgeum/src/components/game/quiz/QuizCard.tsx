/**
 * QuizCard.tsx
 */
import { useState } from 'react';
import type { ApiQuizQuestion, ApiQuizChoice } from '@/types/game';
import { CheckCircle2, XCircle, ChevronRight } from 'lucide-react';

interface QuizCardProps {
  question: ApiQuizQuestion;
  onAnswer: (choiceId: string, isFirstAttempt: boolean) => Promise<{ isCorrect: boolean; description: string }>;
  onNext: () => void;
  questionNumber: number;
  totalQuestions: number;
}

export const QuizCard = ({
  question,
  onAnswer,
  onNext,
  questionNumber,
  totalQuestions,
}: QuizCardProps) => {
  const [selectedChoiceId, setSelectedChoiceId] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<{ isCorrect: boolean; description: string } | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  // 한 번이라도 틀린 적 있으면 true → 이후 정답도 보너스 미지급
  const [hasWrongAttempt, setHasWrongAttempt] = useState(false);

  const handleSelect = async (choice: ApiQuizChoice) => {
    if (feedback || isSubmitting) return;
    setSelectedChoiceId(choice.choiceId);
    setIsSubmitting(true);
    const result = await onAnswer(choice.choiceId, !hasWrongAttempt);
    setFeedback(result);
    if (!result.isCorrect) setHasWrongAttempt(true);
    setIsSubmitting(false);
  };

  const handleRetry = () => {
    setFeedback(null);
    setSelectedChoiceId(null);
  };

  return (
    <div className="bg-white rounded-2xl shadow-lg overflow-hidden">
      {/* 진행 상황 */}
      <div className="px-5 pt-4 pb-3 border-b border-gray-100">
        <QuizProgress current={questionNumber} total={totalQuestions} />
      </div>

      <div className="p-4 space-y-3">
        {/* 질문 */}
        <div className="bg-blue-50 rounded-xl p-4">
          <p className="text-gray-900 font-bold text-lg leading-relaxed text-center">
            {question.questionText}
          </p>
        </div>

        {/* 선택지 */}
        <div className="space-y-1.5">
          {question.choices.map((choice) => (
            <QuizOption
              key={choice.choiceId}
              choice={choice}
              isSelected={selectedChoiceId === choice.choiceId}
              isAnswered={feedback !== null}
              isCorrect={feedback?.isCorrect}
              onClick={handleSelect}
            />
          ))}
        </div>

        {/* 피드백 모달 */}
        {isSubmitting && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
            <div className="w-10 h-10 border-2 border-white border-t-transparent rounded-full animate-spin" />
          </div>
        )}
        {feedback && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm">
            <div className="bg-white rounded-2xl shadow-2xl p-6 w-[90%] max-w-sm">
              <div className="text-center mb-4">
                {feedback.isCorrect ? (
                  <CheckCircle2 size={52} className="text-green-500 mx-auto mb-3" />
                ) : (
                  <XCircle size={52} className="text-red-500 mx-auto mb-3" />
                )}
                <p className={`text-xl font-black ${feedback.isCorrect ? 'text-green-700' : 'text-red-700'}`}>
                  {feedback.isCorrect ? '정답입니다!' : '틀렸습니다!'}
                </p>
                {feedback.isCorrect && !hasWrongAttempt && (
                  <p className="text-xs text-green-600 font-semibold mt-1">
                    💰 첫 시도에 맞힌 문제는 +1만원 보너스 지급!
                  </p>
                )}
              </div>

              <div className={`rounded-xl p-4 mb-5 ${
                feedback.isCorrect ? 'bg-green-50 border border-green-100' : 'bg-red-50 border border-red-100'
              }`}>
                <p className="text-gray-700 text-sm leading-relaxed">{feedback.description}</p>
              </div>

              {feedback.isCorrect ? (
                <button
                  onClick={onNext}
                  className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-seulgeum-blue hover:bg-blue-600 text-white font-bold text-sm transition-all shadow-sm"
                >
                  {questionNumber < totalQuestions ? '다음 문제' : '결과 보기'}
                  <ChevronRight size={16} />
                </button>
              ) : (
                <button
                  onClick={handleRetry}
                  className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-red-500 hover:bg-red-600 text-white font-bold text-sm transition-all shadow-sm"
                >
                  다시 시도
                </button>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

// ------------------------------
// Sub-components
// ------------------------------

const QuizProgress = ({ current, total }: { current: number; total: number }) => (
  <div className="flex items-center justify-between">
    <span className="text-gray-500 text-sm font-medium">진행 상황 ({current}/{total})</span>
    <div className="flex gap-1.5">
      {Array.from({ length: total }).map((_, i) => (
        <div
          key={i}
          className={`w-2 h-2 rounded-full transition-all ${
            i < current - 1 ? 'bg-seulgeum-blue' : i === current - 1 ? 'bg-blue-400' : 'bg-gray-200'
          }`}
        />
      ))}
    </div>
  </div>
);

interface QuizOptionProps {
  choice: ApiQuizChoice;
  isSelected: boolean;
  isAnswered: boolean;
  isCorrect?: boolean;
  onClick: (choice: ApiQuizChoice) => void;
}

const QuizOption = ({ choice, isSelected, isAnswered, isCorrect, onClick }: QuizOptionProps) => {
  let style = 'bg-white border border-gray-200 text-gray-800 hover:bg-blue-50 hover:border-blue-300';
  let icon = null;

  if (isAnswered && isSelected) {
    if (isCorrect) {
      style = 'bg-green-50 border-green-400 text-green-800';
      icon = <CheckCircle2 size={16} className="text-green-500 shrink-0" />;
    } else {
      style = 'bg-red-50 border-red-400 text-red-800';
      icon = <XCircle size={16} className="text-red-500 shrink-0" />;
    }
  } else if (!isAnswered && isSelected) {
    style = 'bg-blue-50 border-blue-400 text-blue-800';
  }

  return (
    <button
      onClick={() => onClick(choice)}
      disabled={isAnswered}
      className={`w-full text-left p-4 rounded-xl border text-base font-medium flex items-center gap-3 transition-all disabled:cursor-default active:scale-[0.99] ${style}`}
    >
      <span className="flex-1">{choice.choiceText}</span>
      {icon}
    </button>
  );
};
