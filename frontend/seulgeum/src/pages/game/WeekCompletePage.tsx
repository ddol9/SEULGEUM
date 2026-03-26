/**
 * WeekCompletePage.tsx
 * 주차 완료 화면.  savePoint 결과로 받은 상태에서 goToNext()로 다음 흐름을 진행한다.
 */

import { useState } from 'react';
import { ChevronRight } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { GameLayout } from '@/components/game/common/GameLayout';

export const WeekCompletePage = () => {
  const { month, week, balance, nextMonth, nextWeek, goToNext, isLoading, choiceResult } = useGameStore();

  // 버튼 클릭 시 store 값이 갱신되어 텍스트가 바뀌는 것을 방지
  const [displayMonth] = useState(month);
  const [displayWeek] = useState(week);
  const [displayBalance] = useState(balance);
  const [displayDelta] = useState(choiceResult?.balanceDelta ?? null);

  const isLastWeek = nextMonth === null || nextWeek === null;

  const nextLabel = isLastWeek
    ? '결과 보고서 확인'
    : nextMonth !== displayMonth
    ? `${nextMonth}월 시작`
    : nextWeek === 0
    ? `${nextMonth}월 퀴즈 시작`
    : nextWeek === 4
    ? `${nextMonth}월 학습 자료 보기`
    : `${nextMonth}월 ${nextWeek}주차 시작`;

  const formattedBalance = new Intl.NumberFormat('ko-KR').format(Math.abs(displayBalance));
  const isPositive = displayBalance >= 0;
  // 1주차 완료 = 이번 달 월급이 잔액에 반영된 시점
  const isSalaryWeek = displayWeek === 1;
  const SALARY_AMOUNT = 180; //180만원
  // 3주차 완료 = 고정 지출(월세 등) 120만원이 빠지는 시점
  const isFixedExpenseWeek = displayWeek === 3;
  const FIXED_EXPENSE_AMOUNT = 120; //120만원

  return (
    <GameLayout hideHeader hideSideButtons>
      <div className="absolute inset-0 flex flex-col items-center justify-center px-6 gap-6">
        <div className="bg-white/90 backdrop-blur-sm rounded-3xl shadow-2xl p-8 w-full max-w-sm space-y-6">
          {/* 완료 아이콘 */}
          <div className="text-center">
            <div className="w-16 h-16 rounded-full bg-blue-50 flex items-center justify-center text-3xl mx-auto mb-3">
              🎉
            </div>
            <h2 className="text-gray-900 text-xl font-black">
              {displayWeek === 4
                ? `${displayMonth}월 학습 완료!`
                : `${displayMonth}월 ${displayWeek}주차 완료!`}
            </h2>
            <p className="text-gray-500 text-sm mt-1">
              {displayWeek === 3
                ? '3주차 에피소드를 모두 마쳤어요.'
                : displayWeek === 4
                ? '이번 달 학습을 마쳤어요!'
                : '이번 주 에피소드를 완료했어요.'}
            </p>
          </div>

          {/* 1주차 월급 안내 */}
          {isSalaryWeek && (
            <div className="bg-green-50 border border-green-200 rounded-2xl px-4 py-3 flex items-center gap-3">
              <span className="text-xl">💰</span>
              <div>
                <p className="text-xs font-bold text-green-700">월급 입금</p>
                <p className="text-sm text-green-600">
                  이번 달 월급{' '}
                  <span className="font-black">
                    {new Intl.NumberFormat('ko-KR').format(SALARY_AMOUNT)}만 원
                  </span>
                  이 입금됐어요.
                </p>
              </div>
            </div>
          )}

          {/* 3주차 고정 지출 안내 */}
          {isFixedExpenseWeek && (
            <div className="bg-orange-50 border border-orange-200 rounded-2xl px-4 py-3 flex items-center gap-3">
              <span className="text-xl">🏠</span>
              <div>
                <p className="text-xs font-bold text-orange-700">고정 지출</p>
                <p className="text-sm text-orange-600">
                  월세 등 고정 지출{' '}
                  <span className="font-black">
                    {new Intl.NumberFormat('ko-KR').format(FIXED_EXPENSE_AMOUNT)}만 원
                  </span>
                  이 빠져나갔어요.
                </p>
              </div>
            </div>
          )}

          {/* 이번 주 선택 지출/수입 */}
          {displayDelta !== null && displayDelta !== 0 && (
            <div
              className={`border rounded-2xl px-4 py-3 flex items-center gap-3 ${
                displayDelta < 0
                  ? 'bg-red-50 border-red-200'
                  : 'bg-blue-50 border-blue-200'
              }`}
            >
              <span className="text-xl">{displayDelta < 0 ? '💸' : '💵'}</span>
              <div>
                <p className={`text-xs font-bold ${displayDelta < 0 ? 'text-red-700' : 'text-blue-700'}`}>
                  {displayDelta < 0 ? '이번 주 지출' : '이번 주 수입'}
                </p>
                <p className={`text-sm font-black ${displayDelta < 0 ? 'text-red-600' : 'text-blue-600'}`}>
                  {displayDelta < 0 ? '-' : '+'}{new Intl.NumberFormat('ko-KR').format(Math.abs(displayDelta))}만 원
                </p>
              </div>
            </div>
          )}

          {/* 잔액 */}
          <div className="bg-gray-50 rounded-2xl px-5 py-4">
            <p className="text-xs font-semibold text-gray-400 mb-2">현재 잔액</p>
            <div className="flex items-baseline gap-1">
              <span className={`text-3xl font-black ${isPositive ? 'text-blue-600' : 'text-red-500'}`}>
                {isPositive ? '+' : '-'}{formattedBalance}
              </span>
              <span className="text-gray-400 text-sm">원</span>
            </div>
          </div>

          {/* 다음 버튼 */}
          <button
            onClick={goToNext}
            disabled={isLoading}
            className="w-full bg-seulgeum-blue text-white py-3.5 rounded-2xl font-bold text-sm flex items-center justify-center gap-2 hover:bg-blue-600 transition-all disabled:opacity-50 shadow-lg"
          >
            {isLoading ? '로딩 중...' : nextLabel}
            <ChevronRight size={16} />
          </button>
        </div>
      </div>
    </GameLayout>
  );
};
