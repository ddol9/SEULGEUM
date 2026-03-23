import {
  useGameStore,
  getIntroKind,
  getSlideIndex,
  INTRO_SLIDE_COUNT,
} from '@/stores/useGameStore';
import { getSlides } from '@/components/game/intro/introSlideData';
import { IntroSlide } from '@/components/game/intro/IntroSlide';
import { NameStep } from '@/components/game/setup/NameStep';
import { GenderStep } from '@/components/game/setup/GenderStep';

// GameIntro: 0~9단계를 순서대로 렌더링하는 오케스트레이션 컴포넌트
// 단계별 화면을 분기하여 보여주며, 상태는 useGameStore가 담당
export const GameIntro = () => {
  const introStep = useGameStore((s) => s.introStep);
  const characterName = useGameStore((s) => s.characterName);
  const nextStep = useGameStore((s) => s.nextStep);
  const startNewGame = useGameStore((s) => s.startNewGame);

  const kind = getIntroKind(introStep);

  if (kind === 'name') {
    return <NameStep onNext={nextStep} />;
  }

  if (kind === 'gender') {
    return (
      <GenderStep characterName={characterName} onComplete={nextStep} />
    );
  }

  // kind === 'slide'
  const slideIndex = getSlideIndex(introStep);
  const slides = getSlides(characterName);
  const slide = slides[slideIndex];
  const isLastSlide = slideIndex >= INTRO_SLIDE_COUNT - 1;

  return (
    <IntroSlide
      key={introStep}        // step이 바뀔 때마다 fade-in 애니메이션 재실행
      slide={slide}
      slideIndex={slideIndex}
      totalSlides={INTRO_SLIDE_COUNT}
      onNext={isLastSlide ? startNewGame : nextStep}
    />
  );
};
