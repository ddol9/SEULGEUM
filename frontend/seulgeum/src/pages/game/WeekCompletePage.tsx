/**
 * WeekCompletePage.tsx
 * 주차 완료 후 다음 주차로 이동하는 중간 화면.
 */

import { useState } from 'react';
import { ChevronRight } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';

export const WeekCompletePage = () => {
  const { month, week, totalSavings, completeWeekAndAdvance, isLoading } = useGameStore();

  // 버튼 클릭 시 store 값이 즉시 갱신되어 텍스트가 바뀌는 것을 방지
  // 화면에는 고정된 값만 보여주고, 이동 후에만 갱신
  const [displayMonth, setDisplayMonth] = useState(month);
  const [displayWeek, setDisplayWeek] = useState(week);
  const [displaySavings, setDisplaySavings] = useState(totalSavings);

  // 이동 완료 후 값 갱신
  const handleCompleteWeek = async () => {
    await completeWeekAndAdvance();
    setDisplayMonth(month);
    setDisplayWeek(week);
    setDisplaySavings(totalSavings);
  };

  const isIntroWeek = displayWeek === 0;
  const nextWeek = displayWeek + 1;
  const isLastWeekBeforeLearning = displayWeek === 3;

  const nextLabel = isIntroWeek
    ? `${displayMonth}월 1주차 시작`
    : isLastWeekBeforeLearning
    ? `${displayMonth}월 학습 내용 보기`
    : `${displayMonth}월 ${nextWeek}주차 시작`;

  const savings = new Intl.NumberFormat('ko-KR').format(Math.abs(displaySavings));
  const isPositive = displaySavings >= 0;

  return (
    <GameLayout hideHeader hideSideButtons>
      {/* 전체 화면을 게임 배경 위에 올려서 중앙 정렬 */}
      <div className="absolute inset-0 flex flex-col items-center justify-center px-6 gap-6">
        {/* 카드 */}
        <div className="bg-white/90 backdrop-blur-sm rounded-3xl shadow-2xl p-8 w-full max-w-sm space-y-6">
          {/* 완료 아이콘 */}
          <div className="text-center">
            <div className="w-16 h-16 rounded-full bg-blue-50 flex items-center justify-center text-3xl mx-auto mb-3">
              🎉
            </div>
            <h2 className="text-gray-900 text-xl font-black">
              {isIntroWeek ? `${displayMonth}월 인트로 완료!` : `${displayMonth}월 ${displayWeek}주차 완료!`}
            </h2>
            <p className="text-gray-500 text-sm mt-1">
              {isIntroWeek
                ? '이번 달의 이야기가 시작됐어요.'
                : isLastWeekBeforeLearning
                ? '3주차 에피소드를 모두 마쳤어요.'
                : '이번 주 에피소드를 모두 마쳤어요.'}
            </p>
          </div>

          {/* 저축 현황 */}
          <div className="bg-gray-50 rounded-2xl px-5 py-4">
            <p className="text-xs font-semibold text-gray-400 mb-2">현재 저축 현황</p>
            <div className="flex items-baseline gap-1">
              <span className={`text-3xl font-black ${isPositive ? 'text-blue-600' : 'text-red-500'}`}>
                {isPositive ? '+' : '−'}{savings}
              </span>
              <span className="text-gray-400 text-sm">원</span>
            </div>
          </div>

          {/* 다음 버튼 */}
          <button
            onClick={handleCompleteWeek}
            disabled={isLoading}
            className="w-full bg-seulgeum-blue text-white py-3.5 rounded-2xl font-bold text-sm flex items-center justify-center gap-2 hover:bg-blue-600 transition-all disabled:opacity-50 shadow-lg"
          >
            {nextLabel}
            <ChevronRight size={16} />
          </button>
        </div>
      </div>
    </GameLayout>
  );
};
