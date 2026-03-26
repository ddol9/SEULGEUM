/**
 * LedgerModal.tsx
 * 가계부 모달: 월별 탭 이동 + 캐시 메모이제이션.
 * 이미 조회한 월은 API 재호출 없이 캐시에서 표시한다.
 */
import { useCallback, useEffect, useRef, useState } from 'react';
import { useGameStore } from '@/stores/useGameStore';
import { Modal } from './Modal';
import { TrendingUp, TrendingDown, Wallet, RefreshCw, ChevronLeft, ChevronRight } from 'lucide-react';
import { getAccountBook } from '@/services/gameService';
import type { ApiAccountBookResponse, ApiAccountEntry } from '@/types/game';

interface LedgerModalProps {
  onClose: () => void;
}

export const LedgerModal = ({ onClose }: LedgerModalProps) => {
  const { sessionId, month: currentGameMonth } = useGameStore();

  // 현재 보고 있는 월 (초기값: 현재 게임 월)
  const [selectedMonth, setSelectedMonth] = useState(currentGameMonth);

  // 월 → 데이터 캐시 (모달이 열려있는 동안 유지)
  const cache = useRef<Record<number, ApiAccountBookResponse>>({});

  const [data, setData] = useState<ApiAccountBookResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchMonth = useCallback((m: number) => {
    if (!sessionId) return;
    // 캐시에 있으면 API 호출 없이 즉시 표시
    if (cache.current[m]) {
      setData(cache.current[m]);
      setError(null);
      return;
    }
    setIsLoading(true);
    setError(null);
    setData(null);
    getAccountBook(sessionId, m)
      .then((res) => {
        cache.current[m] = res;
        setData(res);
      })
      .catch((e) => setError(String(e)))
      .finally(() => setIsLoading(false));
  }, [sessionId]);

  // 선택된 월이 바뀔 때마다 데이터 로드
  useEffect(() => {
    fetchMonth(selectedMonth);
  }, [selectedMonth, fetchMonth]);

  // 이동 가능한 월 범위: 1 ~ currentGameMonth (미래 월은 비활성)
  const canGoPrev = selectedMonth > 1;
  const canGoNext = selectedMonth < currentGameMonth;

  return (
    <Modal title="📒 가계부" onClose={onClose} size="md">
      {/* ── 월 탭 네비게이션 ── */}
      <div className="flex items-center justify-between px-5 pt-4 pb-2 border-b border-gray-100">
        <button
          onClick={() => setSelectedMonth((m) => m - 1)}
          disabled={!canGoPrev}
          className="p-1.5 rounded-full hover:bg-gray-100 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
        >
          <ChevronLeft size={16} className="text-gray-500" />
        </button>

        {/* 월 탭 버튼들 */}
        <div className="flex gap-1">
          {Array.from({ length: currentGameMonth }, (_, i) => i + 1).map((m) => (
            <button
              key={m}
              onClick={() => setSelectedMonth(m)}
              className={`w-8 h-8 rounded-full text-xs font-bold transition-colors ${
                m === selectedMonth
                  ? 'bg-seulgeum-blue text-white shadow-sm'
                  : 'text-gray-400 hover:bg-gray-100'
              }`}
            >
              {m}월
            </button>
          ))}
        </div>

        <button
          onClick={() => setSelectedMonth((m) => m + 1)}
          disabled={!canGoNext}
          className="p-1.5 rounded-full hover:bg-gray-100 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
        >
          <ChevronRight size={16} className="text-gray-500" />
        </button>
      </div>

      <div className="p-5 space-y-4">
        {isLoading && (
          <div className="flex items-center justify-center py-10 text-gray-400 gap-2">
            <RefreshCw size={16} className="animate-spin" />
            <span className="text-sm">불러오는 중...</span>
          </div>
        )}

        {error && !isLoading && (
          <div className="text-center py-8 space-y-2">
            <p className="text-red-500 text-sm">{error}</p>
            <button
              onClick={() => fetchMonth(selectedMonth)}
              className="text-xs text-blue-500 underline"
            >
              다시 시도
            </button>
          </div>
        )}

        {data && !isLoading && (
          <>
            {/* 현재 잔액 요약 */}
            <div className="bg-blue-50 rounded-xl p-4 text-center">
              <p className="text-xs text-gray-500 font-medium mb-1">{data.month}월</p>
              <div className="flex items-baseline justify-center gap-1">
                {data.currentBalance >= 0 ? (
                  <TrendingUp size={20} className="text-blue-500 self-center" />
                ) : (
                  <TrendingDown size={20} className="text-red-500 self-center" />
                )}
                <span className={`text-3xl font-black ${data.currentBalance >= 0 ? 'text-blue-600' : 'text-red-500'}`}>
                  {data.currentBalance >= 0 ? '+' : '−'}
                  {new Intl.NumberFormat('ko-KR').format(Math.abs(data.currentBalance))}
                </span>
                <span className="text-gray-400 text-sm">원</span>
              </div>
              <p className="text-xs text-gray-400 mt-1">현재 잔액</p>
            </div>

            {/* 수입/지출 요약 */}
            <div className="grid grid-cols-2 gap-3">
              <div className="bg-green-50 rounded-xl p-3 text-center">
                <p className="text-xs text-gray-500 mb-1">총 수입</p>
                <p className="text-base font-black text-green-600">
                  +{new Intl.NumberFormat('ko-KR').format(data.totalIncome)}원
                </p>
              </div>
              <div className="bg-red-50 rounded-xl p-3 text-center">
                <p className="text-xs text-gray-500 mb-1">총 지출</p>
                <p className="text-base font-black text-red-500">
                  −{new Intl.NumberFormat('ko-KR').format(Math.abs(data.totalExpense))}원
                </p>
              </div>
            </div>

            {/* 항목 목록 */}
            <div className="space-y-2">
              <h3 className="text-xs font-bold text-gray-400 uppercase tracking-wider">{data.month}월 내역</h3>
              <div className="max-h-48 overflow-y-auto space-y-1 pr-1">
                {data.entries.length === 0 && (
                  <p className="text-xs text-gray-400 text-center py-4">내역이 없습니다.</p>
                )}
                {data.entries.map((entry) => (
                  <LedgerEntryRow key={entry.entryId} entry={entry} />
                ))}
              </div>
            </div>
          </>
        )}
      </div>
    </Modal>
  );
};

// ──────────────────────────────────────────────────────────
// 항목 행
// ──────────────────────────────────────────────────────────
const ENTRY_TYPE_LABEL: Record<string, string> = {
  INCOME: '수입',
  FIXED_EXPENSE: '고정지출',
  CHOICE: '선택소비',
  ADJUSTMENT: '조정',
};

const LedgerEntryRow = ({ entry }: { entry: ApiAccountEntry }) => {
  const isIncome = entry.amount > 0;
  const abs = new Intl.NumberFormat('ko-KR').format(Math.abs(entry.amount));
  const typeLabel = ENTRY_TYPE_LABEL[entry.entryType] ?? entry.entryType;

  return (
    <div className="flex items-center justify-between py-2 border-b border-gray-50">
      <div className="flex items-center gap-2 min-w-0">
        <div className="w-7 h-7 rounded-full bg-gray-50 flex items-center justify-center shrink-0">
          {isIncome
            ? <Wallet size={14} className="text-blue-500" />
            : <TrendingDown size={14} className="text-red-400" />}
        </div>
        <div className="min-w-0">
          <p className="text-sm text-gray-700 truncate">{entry.title}</p>
          <p className="text-[10px] text-gray-400">{typeLabel}</p>
        </div>
      </div>
      <span className={`text-sm font-bold shrink-0 ml-2 ${isIncome ? 'text-blue-600' : 'text-red-500'}`}>
        {isIncome ? '+' : '−'}{abs}원
      </span>
    </div>
  );
};


