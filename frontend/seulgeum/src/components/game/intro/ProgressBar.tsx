interface ProgressBarProps {
  current: number; // 1-based 현재 슬라이드
  total: number;
}

export const ProgressBar = ({ current, total }: ProgressBarProps) => {
  const pct = Math.round((current / total) * 100);

  return (
    <div className="w-full max-w-xs mx-auto">
      <p className="text-white/70 text-sm font-bold text-center mb-2.5 tabular-nums">
        {current} / {total}
      </p>
      <div
        className="h-1.5 bg-white/20 rounded-full overflow-hidden"
        role="progressbar"
        aria-valuenow={current}
        aria-valuemin={1}
        aria-valuemax={total}
        aria-label={`${total}단계 중 ${current}단계`}
      >
        <div
          className="h-full bg-white rounded-full transition-all duration-500 ease-out"
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
};
