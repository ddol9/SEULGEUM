/**
 * Modal.tsx
 * 게임 내 공통 모달 기반 컴포넌트.
 * 게임 화면(GameLayout) 내부에 오버레이로 표시된다.
 */
import type { ReactNode } from 'react';
import { X } from 'lucide-react';

interface ModalProps {
  title: string;
  onClose: () => void;
  children: ReactNode;
  /** 모달 너비: 기본 'md' */
  size?: 'sm' | 'md' | 'lg' | 'full';
  /** 우상단 X 버튼 표시 여부: 기본 true */
  showCloseButton?: boolean;
}

const SIZE_CLASS: Record<string, string> = {
  sm: 'max-w-xs',
  md: 'max-w-sm',
  lg: 'max-w-md',
  full: 'w-full h-full rounded-none',
};

export const Modal = ({ title, onClose, children, size = 'md', showCloseButton = true }: ModalProps) => {
  return (
    /* 오버레이 */
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm text-seulgeum-blue"
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div
        className={`
          relative flex flex-col bg-white rounded-2xl shadow-2xl overflow-hidden
          w-[90%] max-h-[85%]
          ${SIZE_CLASS[size]}
        `}
      >
        {/* 헤더 */}
        <div className="flex items-center justify-between px-5 py-4 border-b border-blue-100 bg-linear-to-r from-blue-50 to-white">
          <h2 className="text-seulgeum-blue text-base font-bold">{title}</h2>
          {showCloseButton && (
            <button
              onClick={onClose}
              className="text-gray-400 hover:text-gray-600 transition-colors"
              aria-label="닫기"
            >
              <X size={18} />
            </button>
          )}
        </div>

        {/* 콘텐츠 */}
        <div className="flex-1 overflow-y-auto">{children}</div>
      </div>
    </div>
  );
};
