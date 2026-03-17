/**
 * CounselingModal.tsx
 * 상담 모달: 상담사 목록을 보여주고, 선택 시 채팅 화면으로 이동.
 * 채팅 화면에서 메시지를 입력하면 자동 응답을 보여준다.
 */
import { useState, useRef, useEffect } from 'react';
import { ChevronLeft, Send } from 'lucide-react';
import { Modal } from './Modal';

interface CounselingModalProps {
  onClose: () => void;
}

// ──────────────────────────────────────────────────────────
// Mock 데이터
// ──────────────────────────────────────────────────────────
interface Counselor {
  id: number;
  name: string;
  title: string;
  avatar: string;
  preview: string;
  autoReplies: string[];
}

const COUNSELORS: Counselor[] = [
  {
    id: 1,
    name: '김민준',
    title: '재무 상담사',
    avatar: '💼',
    preview: '저축과 소비 습관에 대해 상담해 드려요.',
    autoReplies: [
      '안녕하세요! 재무 상담사 김민준입니다. 어떤 부분이 걱정되시나요?',
      '지출을 줄이는 가장 좋은 방법은 소비 패턴을 기록하는 것입니다.',
      '비상금은 최소 3개월치 생활비를 목표로 모아두는 게 좋아요.',
      '월급의 10~20%를 저축하는 것을 목표로 해보세요!',
      '재정 목표를 세우는 것이 중요합니다. 단기·중기·장기로 나눠 계획해보세요.',
    ],
  },
  {
    id: 2,
    name: '이지은',
    title: '사회복지사 멘토',
    avatar: '🌱',
    preview: '직장 생활 적응을 도와드립니다.',
    autoReplies: [
      '안녕하세요! 직장 초년생 멘토 이지은입니다. 어떤 고민이 있으신가요?',
      '직장 생활 초반에는 인간관계가 가장 중요해요. 먼저 경청하는 자세를 갖추세요.',
      '실수를 두려워하지 마세요. 실수에서 배우는 게 가장 빠른 성장입니다.',
      '연차, 퇴직금 등 근로기준법에 대해 꼭 공부해 두세요!',
      '번아웃을 예방하려면 퇴근 후 루틴을 만드는 것이 도움이 됩니다.',
    ],
  },
  {
    id: 3,
    name: '박현수',
    title: '경력 개발 코치',
    avatar: '🎯',
    preview: '커리어 목표 설정을 도와드립니다.',
    autoReplies: [
      '안녕하세요! 커리어 코치 박현수입니다. 커리어 고민이 있으신가요?',
      '명확한 목표가 있어야 방향을 잡을 수 있어요. 5년 후 어떤 모습이 되고 싶으신가요?',
      '자기계발을 위해 매일 30분이라도 꾸준히 공부하는 습관이 중요합니다.',
      '네트워킹은 커리어 개발의 핵심입니다. 다양한 사람들과 교류해보세요.',
      '현재 직무에서 강점을 찾고 발전시키는 것이 첫 번째 단계입니다.',
    ],
  },
];

interface Message {
  id: number;
  from: 'user' | 'counselor';
  text: string;
}

// ──────────────────────────────────────────────────────────
// 메인 컴포넌트
// ──────────────────────────────────────────────────────────
export const CounselingModal = ({ onClose }: CounselingModalProps) => {
  const [selectedCounselor, setSelectedCounselor] = useState<Counselor | null>(null);

  return (
    <Modal
      title={selectedCounselor ? `${selectedCounselor.name} ${selectedCounselor.title}` : '💬 상담하기'}
      onClose={onClose}
      size="lg"
    >
      {selectedCounselor ? (
        <ChatScreen
          counselor={selectedCounselor}
          onBack={() => setSelectedCounselor(null)}
        />
      ) : (
        <CounselorList counselors={COUNSELORS} onSelect={setSelectedCounselor} />
      )}
    </Modal>
  );
};

// ──────────────────────────────────────────────────────────
// 상담사 목록
// ──────────────────────────────────────────────────────────
interface CounselorListProps {
  counselors: Counselor[];
  onSelect: (c: Counselor) => void;
}

const CounselorList = ({ counselors, onSelect }: CounselorListProps) => (
  <div className="divide-y divide-gray-50">
    {counselors.map((c) => (
      <button
        key={c.id}
        onClick={() => onSelect(c)}
        className="w-full flex items-center gap-4 px-5 py-4 hover:bg-blue-50 transition-colors text-left"
      >
        <div className="w-12 h-12 rounded-full bg-blue-100 flex items-center justify-center text-2xl shrink-0">
          {c.avatar}
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-2">
            <span className="text-sm font-bold text-gray-900">{c.name}</span>
            <span className="text-xs text-blue-500 font-medium bg-blue-50 px-2 py-0.5 rounded-full">
              {c.title}
            </span>
          </div>
          <p className="text-xs text-gray-500 mt-0.5 truncate">{c.preview}</p>
        </div>
        <ChevronLeft size={16} className="text-gray-300 rotate-180 shrink-0" />
      </button>
    ))}
  </div>
);

// ──────────────────────────────────────────────────────────
// 채팅 화면
// ──────────────────────────────────────────────────────────
interface ChatScreenProps {
  counselor: Counselor;
  onBack: () => void;
}

const ChatScreen = ({ counselor, onBack }: ChatScreenProps) => {
  const [messages, setMessages] = useState<Message[]>([
    { id: 0, from: 'counselor', text: counselor.autoReplies[0] },
  ]);
  const [input, setInput] = useState('');
  const [replyIndex, setReplyIndex] = useState(1);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const sendMessage = () => {
    const trimmed = input.trim();
    if (!trimmed) return;

    const userMsg: Message = { id: Date.now(), from: 'user', text: trimmed };
    setInput('');

    // 자동 응답 선택
    const replyText = counselor.autoReplies[replyIndex % counselor.autoReplies.length];
    setReplyIndex((i) => i + 1);

    setMessages((prev) => [...prev, userMsg]);

    // 약간 딜레이 후 응답
    setTimeout(() => {
      setMessages((prev) => [
        ...prev,
        { id: Date.now() + 1, from: 'counselor', text: replyText },
      ]);
    }, 600);
  };

  return (
    <div className="flex flex-col h-72">
      {/* 뒤로 가기 버튼 */}
      <div className="px-4 py-2 border-b border-gray-50">
        <button
          onClick={onBack}
          className="flex items-center gap-1 text-xs text-blue-500 font-medium hover:underline"
        >
          <ChevronLeft size={14} />
          상담사 목록으로
        </button>
      </div>

      {/* 메시지 목록 */}
      <div className="flex-1 overflow-y-auto px-4 py-3 space-y-3">
        {messages.map((msg) => (
          <div
            key={msg.id}
            className={`flex gap-2 ${msg.from === 'user' ? 'flex-row-reverse' : 'flex-row'}`}
          >
            {msg.from === 'counselor' && (
              <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-base shrink-0 self-end">
                {counselor.avatar}
              </div>
            )}
            <div
              className={`
                max-w-[75%] px-3 py-2 rounded-2xl text-sm leading-relaxed
                ${msg.from === 'user'
                  ? 'bg-seulgeum-blue text-white rounded-br-sm'
                  : 'bg-gray-100 text-gray-800 rounded-bl-sm'
                }
              `}
            >
              {msg.text}
            </div>
          </div>
        ))}
        <div ref={bottomRef} />
      </div>

      {/* 입력 */}
      <div className="px-4 py-3 border-t border-gray-100 flex gap-2">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && sendMessage()}
          placeholder="메시지를 입력하세요..."
          className="flex-1 bg-gray-50 border border-gray-200 rounded-full px-4 py-2 text-sm text-gray-900 placeholder-gray-400 outline-none focus:border-blue-400"
        />
        <button
          onClick={sendMessage}
          className="w-9 h-9 rounded-full bg-seulgeum-blue flex items-center justify-center hover:bg-blue-600 transition-colors"
        >
          <Send size={15} className="text-white" />
        </button>
      </div>
    </div>
  );
};
