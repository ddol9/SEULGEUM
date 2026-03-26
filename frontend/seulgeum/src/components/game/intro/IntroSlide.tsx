import { ChevronRight, Play } from 'lucide-react';
import type { SlideData, TextLine } from './introSlideData';
import { DotIndicator } from './DotIndicator';
import { ProgressBar } from './ProgressBar';

interface IntroSlideProps {
  slide: SlideData;
  slideIndex: number; // 0-based
  totalSlides: number;
  onNext: () => void;
}

// ─── 텍스트 라인 렌더러 ──────────────────────────────────────────────
// 경계선 지능인을 위해 한 줄씩 짧게, 강조는 파란색 굵은 글씨로 표시
function renderLine(line: TextLine, idx: number) {
  if (line.kind === 'spacer') {
    return <div key={idx} className="h-3" aria-hidden="true" />;
  }

  if (line.kind === 'simple') {
    return (
      <p key={idx} className="text-gray-700 text-[15px] leading-relaxed text-center">
        {line.text}
      </p>
    );
  }

  if (line.kind === 'fullHighlight') {
    return (
      <p
        key={idx}
        className="text-seulgeum-blue font-extrabold text-[15px] leading-relaxed text-center"
      >
        {line.text}
      </p>
    );
  }

  // kind === 'part'
  return (
    <p key={idx} className="text-gray-700 text-[15px] leading-relaxed text-center">
      {line.before && <span>{line.before}</span>}
      <span className="text-seulgeum-blue font-extrabold">{line.highlight}</span>
      {line.after && <span>{line.after}</span>}
    </p>
  );
}

export const IntroSlide = ({
  slide,
  slideIndex,
  totalSlides,
  onNext,
}: IntroSlideProps) => {
  const Icon = slide.icon;
  const isSuccess = slide.buttonVariant === 'success';

  return (
    <div className="min-h-screen bg-linear-to-b from-[#1B2847] to-[#1e3461] flex flex-col items-center justify-center px-6 py-12">
      {/* 상단 진행 바 */}
      {/* <div className="w-full max-w-xs mb-8">
        <ProgressBar current={slideIndex + 1} total={totalSlides} />
      </div> */}

      {/* 내용 카드 – 인지 부하 감소를 위해 여백을 충분히 확보 */}
      <article
        key={slideIndex}
        className="w-full max-w-xs bg-white rounded-3xl shadow-2xl px-7 py-8
                   animate-in fade-in slide-in-from-bottom-3 duration-400"
        aria-live="polite"
        aria-label={`${slideIndex + 1}번째 안내: ${slide.title}`}
      >
        {/* 아이콘 – 이중 부호화(Dual Coding): 텍스트와 시각 정보를 함께 제공 */}
        <div className="flex justify-center mb-5">
          <div
            className={`w-16 h-16 rounded-2xl ${slide.iconBg} flex items-center justify-center shadow-lg`}
            aria-hidden="true"
          >
            <Icon className="w-8 h-8 text-white" />
          </div>
        </div>

        {/* 제목 */}
        <h2 className="text-xl font-black text-gray-900 text-center mb-5">
          {slide.title}
        </h2>

        {/* 본문 – 한 줄씩 나눠 짧게 표시, 인지 부하 최소화 */}
        <div className="space-y-2.5 mb-7">
          {slide.lines.map((line, idx) => renderLine(line, idx))}
        </div>

        {/* 액션 버튼 – 화면당 단 하나, 충분한 터치 영역 */}
        <button
          onClick={onNext}
          className={`w-full py-3.5 rounded-2xl font-bold text-white text-base
                      flex items-center justify-center gap-2
                      transition-all active:scale-95 focus-visible:outline-2
                      focus-visible:outline-offset-2 ${
            isSuccess
              ? 'bg-green-500 hover:bg-green-600 shadow-lg shadow-green-200 focus-visible:outline-green-500'
              : 'bg-seulgeum-blue hover:bg-blue-700 shadow-lg shadow-blue-200 focus-visible:outline-seulgeum-blue'
          }`}
        >
          {slide.buttonText}
          {isSuccess ? (
            <Play className="w-4 h-4 fill-white" aria-hidden="true" />
          ) : (
            <ChevronRight className="w-5 h-5" aria-hidden="true" />
          )}
        </button>
      </article>

      {/* 하단 도트 인디케이터 */}
      <DotIndicator total={totalSlides} current={slideIndex} />
    </div>
  );
};
