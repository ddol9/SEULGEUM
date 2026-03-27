/**
 * GameLayout.tsx
 * 게임 플레이 화면의 공통 레이아웃 래퍼.
 * 16:9 가로 비율, 밝은 테마, 상단 정보 바, 사이드 버튼(모달 연결), 하단 콘텐츠 슬롯.
 */
import { useState, useEffect } from 'react';
import { Book, MessageSquare, ChevronLeft } from 'lucide-react';
import { useGameStore } from '@/stores/useGameStore';
import { LedgerModal } from '@/components/game/modal/LedgerModal';
import { CounselingModal } from '@/components/game/modal/CounselingModal';

interface GameLayoutProps {
  children: React.ReactNode;
  asset?: {
    background?: string;
    character?: string;
  };
  hideHeader?: boolean;
  hideSideButtons?: boolean;
}

export const GameLayout = ({
  children,
  asset,
  hideHeader = false,
  hideSideButtons = false,
}: GameLayoutProps) => {
  const { month, week, balance, resetGame, sessionId } = useGameStore();
  const [ledgerOpen, setLedgerOpen] = useState(false);
  const [counselingOpen, setCounselingOpen] = useState(false);
  const [bgError, setBgError] = useState(false);
  const [charError, setCharError] = useState(false);
  // 크로스페이드: 이전 배경을 새 배경이 로드될 때까지 유지해 깜빡임 방지
  const [prevBg, setPrevBg] = useState<string | undefined>(undefined);
  const [bgFadeIn, setBgFadeIn] = useState(false);

  // asset 변경 시 에러 상태 및 페이드 초기화
  useEffect(() => {
    setBgError(false);
    setBgFadeIn(false);
  }, [asset?.background]);
  useEffect(() => {
    setCharError(false);
  }, [asset?.character]);

  return (
    /* 전체 화면: 밝은 배경 */
    <div className="min-h-screen bg-slate-100 flex items-center justify-center p-4">
      {/* 게임 뷰포트: 가로 최대 유지, 세로는 화면 꽉 채움 */}
      <div className="relative w-full max-w-5xl" style={{ height: 'min(calc(100vh - 2rem), 680px)' }}>
        <div className="absolute inset-0 rounded-2xl overflow-hidden shadow-2xl bg-sky-50 flex flex-col">

          {/* ─── 상단 헤더 (배경 밖, 독립 영역) ─── */}
          {!hideHeader && (
            <header className="flex-none flex items-center justify-between px-4 py-3 bg-white/90 backdrop-blur-sm border-b border-white/60 shadow-sm z-40">
              <button
                onClick={resetGame}
                className="flex items-center gap-1 px-3 py-1.5 rounded-full bg-gray-100 hover:bg-gray-200 transition-colors text-gray-600 text-xs font-medium"
              >
                <ChevronLeft size={14} />
                나가기
              </button>
              <div className="flex items-center gap-2">
                <MonthWeekBadge month={month} week={week} />
                <SavingsBadge amount={balance} />
              </div>
            </header>
          )}

          {/* ─── 배경 + 콘텐츠 영역 ─── */}
          <div className="relative flex-1 overflow-hidden">

            {/* ─── 배경 이미지 (없으면 그라데이션) ─── */}
            <div className="absolute inset-0">
              {/* 폴백 그라데이션 (항상 최하단) */}
              <div className="absolute inset-0 bg-linear-to-br from-sky-100 via-blue-50 to-indigo-100" />
              {/* 이전 배경: 새 배경 로딩 중 깜빡임 방지 */}
              {prevBg && (
                <img src={prevBg} alt="" aria-hidden className="absolute inset-0 w-full h-full object-cover" />
              )}
              {/* 현재 배경: 로드 완료 후 fade-in */}
              {asset?.background && !bgError && (
                <img
                  src={asset.background}
                  alt="배경"
                  className={`absolute inset-0 w-full h-full object-cover transition-opacity duration-500 ${
                    bgFadeIn ? 'opacity-100' : 'opacity-0'
                  }`}
                  onLoad={() =>
                    requestAnimationFrame(() =>
                      requestAnimationFrame(() => setBgFadeIn(true))
                    )
                  }
                  onTransitionEnd={() => {
                    if (bgFadeIn) setPrevBg(asset.background);
                  }}
                  onError={() => setBgError(true)}
                />
              )}
            </div>

            {/* ─── 캐릭터 (배경 위, 대화창 뒤) ─── */}
            {asset?.character && !charError && (
              <img
                key={asset.character}
                src={asset.character}
                alt="캐릭터"
                className="absolute bottom-[5%] left-1/2 -translate-x-1/2 h-[78%] object-contain object-bottom z-10"
                onError={() => { /* console.warn('[GameLayout] 캐릭터 로드 실패:', asset.character); */ setCharError(true); }}
              />
            )}

            {/* ─── 사이드 버튼 ─── */}
            {!hideSideButtons && (
              <aside className="absolute top-1/2 -translate-y-1/2 right-3 z-40 flex flex-col gap-2">
                <SideButton
                  icon={<MessageSquare size={18} />}
                  label="채팅"
                  onClick={() => setCounselingOpen(true)}
                />
                <SideButton
                  icon={<Book size={18} />}
                  label="가계부"
                  onClick={() => setLedgerOpen(true)}
                />
              </aside>
            )}

            {/* ─── 메인 콘텐츠 ─── */}
            <main className="absolute inset-0 z-30">
              {children}
            </main>

            {/* ─── 모달 레이어 ─── */}
            {ledgerOpen && <LedgerModal onClose={() => setLedgerOpen(false)} />}
            {counselingOpen && <CounselingModal onClose={() => setCounselingOpen(false)} gameSessionId={sessionId ?? undefined} />}
          </div>
        </div>
      </div>
    </div>
  );
};

// ──────────────────────────────────────────────────────────
// 사이드 버튼
// ──────────────────────────────────────────────────────────
interface SideButtonProps {
  icon: React.ReactNode;
  label: string;
  onClick: () => void;
}

const SideButton = ({ icon, label, onClick }: SideButtonProps) => (
  <button
    onClick={onClick}
    className="
      w-12 h-12 rounded-xl bg-white shadow-md
      flex flex-col items-center justify-center gap-0.5
      hover:bg-blue-50 hover:shadow-lg transition-all
      border border-gray-100
    "
  >
    <span className="text-blue-500">{icon}</span>
    <span className="text-gray-600 text-[9px] font-bold">{label}</span>
  </button>
);

// ──────────────────────────────────────────────────────────
// 월/주차 배지
// ──────────────────────────────────────────────────────────
interface MonthWeekBadgeProps {
  month: number;
  week: number;
}

export const MonthWeekBadge = ({ month, week }: MonthWeekBadgeProps) => {
  const weekLabel = week === 0 ? '0주차' : week === 4 ? '4주차 학습' : `${week}주차`;
  return (
    <div className="flex items-center gap-1.5 bg-blue-50 border border-blue-100 px-3 py-1 rounded-full text-xs">
      <span className="text-blue-700 font-bold">{month}월</span>
      <span className="text-blue-400">{weekLabel}</span>
    </div>
  );
};

// ──────────────────────────────────────────────────────────
// 저축 배지
// ──────────────────────────────────────────────────────────
interface SavingsBadgeProps {
  amount: number;
}

export const SavingsBadge = ({ amount }: SavingsBadgeProps) => {
  const formatted = new Intl.NumberFormat('ko-KR').format(Math.abs(amount));
  const isPositive = amount >= 0;
  return (
    <div className={`flex items-center gap-1 px-3 py-1 rounded-full text-xs font-bold border ${
      isPositive
        ? 'bg-green-50 border-green-100 text-green-700'
        : 'bg-red-50 border-red-100 text-red-600'
    }`}>
      💰 {isPositive ? '+' : '−'}{formatted}원
    </div>
  );
};
