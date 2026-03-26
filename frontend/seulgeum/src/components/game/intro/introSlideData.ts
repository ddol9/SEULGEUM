import type { LucideIcon } from 'lucide-react';
import {
  Home,
  Laptop,
  Link2,
  Target,
  AlertCircle,
  Sparkles,
  Lightbulb,
  Play,
} from 'lucide-react';

// ─── 텍스트 라인 타입 ───────────────────────────────────────────────
// simple      : 일반 텍스트 한 줄
// part        : 줄 안 일부만 파란색 강조
// fullHighlight: 줄 전체 파란색 강조
// spacer      : 빈 여백 줄

export type TextLine =
  | { kind: 'simple'; text: string }
  | { kind: 'part'; before?: string; highlight: string; after?: string }
  | { kind: 'fullHighlight'; text: string }
  | { kind: 'spacer' };

export interface SlideData {
  index: number;           // 0-based (0~7)
  icon: LucideIcon;
  iconBg: string;          // tailwind bg 색상 클래스
  title: string;
  lines: TextLine[];
  buttonText: string;
  buttonVariant: 'primary' | 'success';
}

export function getSlides(name: string): SlideData[] {
  return [
    {
      index: 0,
      icon: Home,
      iconBg: 'bg-blue-500',
      title: '상황 설정',
      lines: [
        { kind: 'simple', text: `${name}님은 직장을 다니고 있습니다.` },
        { kind: 'simple', text: '바쁜 일상 속에서 하루를 보내고 있습니다.' },
        { kind: 'simple', text: '하지만 문제가 있습니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 1,
      icon: Laptop,
      iconBg: 'bg-purple-500',
      title: '목표 등장',
      lines: [
        { kind: 'simple', text: `${name}님은 노트북이 필요합니다.` },
        { kind: 'simple', text: '정말 멋진 노트북입니다.' },
        { kind: 'part', before: '가격은  ', highlight: '300만 원', after: '  입니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 2,
      icon: Link2,
      iconBg: 'bg-green-500',
      title: '현재 상태',
      lines: [
        { kind: 'simple', text: '지금 가진 돈은 많지 않습니다.' },
        { kind: 'simple', text: '그래서 목표가 있습니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 3,
      icon: Target,
      iconBg: 'bg-red-500',
      title: '핵심 목표',
      lines: [
        { kind: 'part', highlight: '6개월', after: '  동안 돈을 모읍니다.' },
        { kind: 'simple', text: '그리고 마지막에' },
        { kind: 'simple', text: '노트북을 살 수 있는지 확인합니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 4,
      icon: AlertCircle,
      iconBg: 'bg-orange-500',
      title: '게임 규칙',
      lines: [
        { kind: 'simple', text: '하지만 쉬운 일은 아닙니다.' },
        { kind: 'simple', text: '매달 여러 일이 생깁니다.' },
        { kind: 'simple', text: '사고 싶은 것도 많습니다.' },
        { kind: 'simple', text: '갑자기 돈을 달라는 사람도 있습니다.' },
        { kind: 'simple', text: '심지어 사기 문자도 옵니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 5,
      icon: Sparkles,
      iconBg: 'bg-indigo-500',
      title: '플레이 방식',
      lines: [
        { kind: 'simple', text: '상황이 나오면 선택을 해야 합니다.' },
        { kind: 'fullHighlight', text: '선택은 항상  두 개  입니다.' },
        { kind: 'simple', text: '하나를 고르면 됩니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 6,
      icon: Lightbulb,
      iconBg: 'bg-amber-500',
      title: '중요한 힌트',
      lines: [
        { kind: 'simple', text: '어떤 선택은 돈을 많이 씁니다.' },
        { kind: 'simple', text: '어떤 선택은 돈을 아낄 수 있습니다.' },
        { kind: 'simple', text: '잘 생각하고 고르세요.' },
        { kind: 'spacer' },
        { kind: 'simple', text: '선택에 따라 결과가 달라집니다.' },
        { kind: 'simple', text: '노트북을 살 수도 있습니다.' },
        { kind: 'simple', text: '못 살 수도 있습니다.' },
      ],
      buttonText: '다음으로',
      buttonVariant: 'primary',
    },
    {
      index: 7,
      icon: Play,
      iconBg: 'bg-green-500',
      title: '시작',
      lines: [
        { kind: 'simple', text: '자.' },
        { kind: 'simple', text: '돈 모으기 게임을 시작합니다.' },
      ],
      buttonText: '게임 시작!',
      buttonVariant: 'success',
    },
  ];
}
