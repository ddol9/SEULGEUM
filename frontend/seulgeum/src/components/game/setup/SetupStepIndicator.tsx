// 캐릭터 설정 2단계 진행 상태 표시 (① — ②)

interface SetupStepIndicatorProps {
  currentStep: 1 | 2;
}

export const SetupStepIndicator = ({ currentStep }: SetupStepIndicatorProps) => (
  <div className="flex items-center gap-2 mb-8" aria-label={`2단계 중 ${currentStep}단계`}>
    <StepCircle number={1} isActive={currentStep === 1} isDone={currentStep > 1} />
    <div className="w-8 h-0.5 bg-blue-300/60" aria-hidden="true" />
    <StepCircle number={2} isActive={currentStep === 2} isDone={false} />
  </div>
);

const StepCircle = ({
  number,
  isActive,
  isDone,
}: {
  number: number;
  isActive: boolean;
  isDone: boolean;
}) => (
  <div
    className={`w-9 h-9 rounded-full flex items-center justify-center text-sm font-bold border-2 transition-all ${
      isActive || isDone
        ? 'bg-white text-seulgeum-blue border-white'
        : 'bg-transparent text-white/50 border-white/40'
    }`}
    aria-current={isActive ? 'step' : undefined}
  >
    {number}
  </div>
);
