/**
 * LedgerModal.tsx
 * 가계부 모달: 현재 저축 현황과 이번 달 수입/지출 요약을 표시한다.
 */
import { useGameStore } from '@/stores/useGameStore';
import { Modal } from './Modal';
import { TrendingUp, TrendingDown, Wallet } from 'lucide-react';

interface LedgerModalProps {
  onClose: () => void;
}

export const LedgerModal = ({ onClose }: LedgerModalProps) => {
  const { month, week, totalSavings } = useGameStore();
  const formatted = new Intl.NumberFormat('ko-KR').format(Math.abs(totalSavings));
  const isPositive = totalSavings >= 0;

  return (
    <Modal title="📒 가계부" onClose={onClose} size="md">
      <div className="p-5 space-y-4">
        {/* 현재 현황 요약 */}
        <div className="bg-blue-50 rounded-xl p-4 text-center">
          <p className="text-xs text-gray-500 font-medium mb-1">{month}월 {week}주차 현재</p>
          <div className="flex items-baseline justify-center gap-1">
            {isPositive ? (
              <TrendingUp size={20} className="text-blue-500 self-center" />
            ) : (
              <TrendingDown size={20} className="text-red-500 self-center" />
            )}
            <span className={`text-3xl font-black ${isPositive ? 'text-blue-600' : 'text-red-500'}`}>
              {isPositive ? '+' : '−'}{formatted}
            </span>
            <span className="text-gray-400 text-sm">원</span>
          </div>
          <p className="text-xs text-gray-400 mt-1">누적 저축액</p>
        </div>

        {/* 내역 표 */}
        <div className="space-y-3">
          <h3 className="text-xs font-bold text-gray-400 uppercase tracking-wider">이번 달 내역</h3>
          <LedgerRow
            icon={<Wallet size={16} className="text-blue-500" />}
            label="월급"
            amount={2400000}
            type="income"
          />
          <LedgerRow
            icon={<TrendingDown size={16} className="text-red-400" />}
            label="고정 지출"
            amount={-800000}
            type="expense"
          />
          {totalSavings < 0 && (
            <LedgerRow
              icon={<TrendingDown size={16} className="text-orange-400" />}
              label="소비 지출"
              amount={totalSavings - (-800000)}
              type="expense"
            />
          )}
        </div>

        <div className="border-t border-gray-100 pt-3">
          <div className="flex justify-between items-center">
            <span className="text-sm font-bold text-gray-700">총 저축</span>
            <span className={`text-sm font-black ${isPositive ? 'text-blue-600' : 'text-red-500'}`}>
              {isPositive ? '+' : '−'}{formatted}원
            </span>
          </div>
        </div>

        <p className="text-xs text-gray-400 text-center">
          * 선택에 따라 지출이 발생합니다
        </p>
      </div>
    </Modal>
  );
};

// ──────────────────────────────────────────────────────────
interface LedgerRowProps {
  icon: React.ReactNode;
  label: string;
  amount: number;
  type: 'income' | 'expense';
}

const LedgerRow = ({ icon, label, amount, type }: LedgerRowProps) => {
  const abs = new Intl.NumberFormat('ko-KR').format(Math.abs(amount));
  return (
    <div className="flex items-center justify-between py-2 border-b border-gray-50">
      <div className="flex items-center gap-2">
        <div className="w-7 h-7 rounded-full bg-gray-50 flex items-center justify-center">
          {icon}
        </div>
        <span className="text-sm text-gray-700">{label}</span>
      </div>
      <span className={`text-sm font-bold ${type === 'income' ? 'text-blue-600' : 'text-red-500'}`}>
        {type === 'income' ? '+' : '−'}{abs}원
      </span>
    </div>
  );
};
