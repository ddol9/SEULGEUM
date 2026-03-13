interface DotIndicatorProps {
  total: number;
  current: number; // 0-based
}

export const DotIndicator = ({ total, current }: DotIndicatorProps) => (
  <div className="flex gap-2 justify-center mt-6" role="tablist" aria-label="슬라이드 위치">
    {Array.from({ length: total }, (_, i) => (
      <div
        key={i}
        role="tab"
        aria-selected={i === current}
        aria-label={`${i + 1}번 슬라이드`}
        className={`rounded-full transition-all duration-300 ${
          i === current
            ? 'w-6 h-2.5 bg-white'
            : 'w-2.5 h-2.5 bg-white/30'
        }`}
      />
    ))}
  </div>
);
