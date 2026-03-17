/**
 * QuizCard.tsx
 * 퀴즈 문제 하나와 보기를 표시하고, 답변 선택 후 결과를 보여준다.
 */
import { useState } from 'react';
import type { Quiz, QuizAnswerResult } from '@/types/game';
import { CheckCircle2, XCircle, ChevronRight } from 'lucide-react';

interface QuizCardProps {
  quiz: Quiz;
  result: QuizAnswerResult | null;
  isLoading: boolean;
  onAnswer: (selectedIndex: number) => void;
  onNext: () => void;
  onRetry: () => void;
  quizNumber: number;
  totalQuizzes: number;
}

export const QuizCard = ({
  quiz,
  result,
  isLoading,
  onAnswer,
  onNext,
  onRetry,
  quizNumber,
  totalQuizzes,
}: QuizCardProps) => {
  const [selected, setSelected] = useState<number | null>(null);
  const isAnswered = result !== null;

  const handleSelect = (index: number) => {
    if (isAnswered || isLoading) return;
    setSelected(index);
    onAnswer(index);
  };

  const handleRetry = () => {
    setSelected(null);
    onRetry();
  };

  return (
    <div className="bg-white rounded-2xl shadow-lg overflow-hidden">
      {/* 퍼즈 번호 및 진행도 */}
      <div className="px-5 pt-4 pb-3 border-b border-gray-100">
        <QuizProgress current={quizNumber} total={totalQuizzes} />
      </div>

      <div className="p-4 space-y-3">
        {/* 질문 */}
        <div className="bg-blue-50 rounded-xl p-3">
          <p className="text-gray-900 font-bold text-sm leading-relaxed text-center">
            {quiz.question}
          </p>
        </div>

        {/* 보기 */}
        <div className="space-y-1.5">
          {quiz.options.map((option, index) => (
            <QuizOption
              key={index}
              index={index}
              text={option}
              isSelected={selected === index}
              isAnswered={false}
              isCorrect={undefined}
              onClick={handleSelect}
              disabled={isLoading}
            />
          ))}
        </div>

        {/* 정답/오답 피드백 모달 */}
        {isAnswered && result && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm">
            <div className="bg-white rounded-2xl shadow-2xl p-6 w-[90%] max-w-sm">
              {/* 아이콘 + 타이틀 */}
              <div className="text-center mb-4">
                {result.correct ? (
                  <CheckCircle2 size={52} className="text-green-500 mx-auto mb-3" />
                ) : (
                  <XCircle size={52} className="text-red-500 mx-auto mb-3" />
                )}
                <p className={`text-xl font-black ${
                  result.correct ? 'text-green-700' : 'text-red-700'
                }`}>
                  {result.correct ? '정답입니다! 🎉' : '틀렸습니다 😓'}
                </p>
              </div>

              {/* 해설 */}
              <div className={`rounded-xl p-4 mb-5 ${
                result.correct ? 'bg-green-50 border border-green-100' : 'bg-red-50 border border-red-100'
              }`}>
                <p className="text-gray-700 text-sm leading-relaxed">{result.explanation}</p>
              </div>

              {/* 정답: 다음으로 / 오답: 다시 시도 */}
              {result.correct ? (
                <button
                  onClick={onNext}
                  className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-seulgeum-blue hover:bg-blue-600 text-white font-bold text-sm transition-all shadow-sm"
                >
                  다음으로 <ChevronRight size={16} />
                </button>
              ) : (
                <button
                  onClick={handleRetry}
                  className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-red-500 hover:bg-red-600 text-white font-bold text-sm transition-all shadow-sm"
                >
                  다시 시도 하기
                </button>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

// ──────────────────────────────────────────────────────────
// Sub-components
// ──────────────────────────────────────────────────────────

const QuizProgress = ({ current, total }: { current: number; total: number }) => (
  <div className="flex items-center justify-between">
    <span className="text-gray-500 text-xs font-medium">금융 퀴즈 ({current}/{total})</span>
    <div className="flex gap-1.5">
      {Array.from({ length: total }).map((_, i) => (
        <div
          key={i}
          className={`w-2 h-2 rounded-full transition-all ${
            i < current - 1
              ? 'bg-seulgeum-blue'
              : i === current - 1
              ? 'bg-blue-400'
              : 'bg-gray-200'
          }`}
        />
      ))}
    </div>
  </div>
);

interface QuizOptionProps {
  index: number;
  text: string;
  isSelected: boolean;
  isAnswered: boolean;
  isCorrect?: boolean;
  disabled: boolean;
  onClick: (index: number) => void;
}

const QuizOption = ({
  index,
  text,
  isSelected,
  isAnswered,
  isCorrect,
  disabled,
  onClick,
}: QuizOptionProps) => {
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
      onClick={() => onClick(index)}
      disabled={disabled}
      className={`
        w-full text-left p-3.5 rounded-xl border text-sm font-medium
        flex items-center gap-3 transition-all
        disabled:cursor-default active:scale-[0.99]
        ${style}
      `}
    >
      <span className="w-6 h-6 rounded-full border border-current flex items-center justify-center text-xs shrink-0 font-bold">
        {index + 1}
      </span>
      <span className="flex-1">{text}</span>
      {icon}
    </button>
  );
};
