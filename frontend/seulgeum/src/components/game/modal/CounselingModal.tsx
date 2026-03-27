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
  gameSessionId?: string;
}

// ──────────────────────────────────────────────────────────
// Mock 데이터
// ──────────────────────────────────────────────────────────
interface Counselor {
  id: number;
  name: string;
  avatar: string;
  preview: string;
  relation: string;
  greeting: string;
}

const COUNSELORS: Counselor[] = [
  {
    id: 1,
    name: '엄마',
    avatar: '👩',
    preview: '돈 걱정, 직장 고민... 엄마한테 털어놔봐.',
    relation: 'mother',
    greeting: '무슨 일 있어? 엄마한테 말해봐~',
  },
  {
    id: 2,
    name: '애인',
    avatar: '🧡',
    preview: '오늘 하루 어땠어? 뭐든 얘기해.',
    relation: 'partner',
    greeting: '왜, 무슨 일 있어? 나한테 말해봐.',
  },
];

interface Message {
  id: number;
  from: 'user' | 'counselor';
  text: string;
}

// ──────────────────────────────────────────────────────────
// localStorage 유틸
// ──────────────────────────────────────────────────────────
const STORAGE_KEY = (id: number) => `chat_prev_${id}`;

const loadSavedMessages = (id: number): Message[] => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY(id));
    return raw ? (JSON.parse(raw) as Message[]) : [];
  } catch {
    return [];
  }
};

const persistMessages = (id: number, msgs: Message[]) => {
  // greeting(id:0) 제외하고 마지막 2개 저장
  const toSave = msgs.filter((m) => m.id !== 0).slice(-2);
  if (toSave.length > 0) {
    localStorage.setItem(STORAGE_KEY(id), JSON.stringify(toSave));
  }
};

export const clearAllChatHistory = () => {
  COUNSELORS.forEach((c) => localStorage.removeItem(STORAGE_KEY(c.id)));
};

// ──────────────────────────────────────────────────────────
// 메인 컴포넌트
// ──────────────────────────────────────────────────────────
export const CounselingModal = ({ onClose, gameSessionId }: CounselingModalProps) => {
  const [selectedCounselor, setSelectedCounselor] = useState<Counselor | null>(null);

  // 이전 세션에서 복원한 메시지 수 (상담사별)
  const [prevCountMap] = useState<Record<number, number>>(() =>
    Object.fromEntries(COUNSELORS.map((c) => [c.id, loadSavedMessages(c.id).length]))
  );

  // 각 상대방별 메시지 히스토리 (이전 저장 메시지 + greeting)
  const [historyMap, setHistoryMap] = useState<Record<number, Message[]>>(() =>
    Object.fromEntries(
      COUNSELORS.map((c) => {
        const saved = loadSavedMessages(c.id);
        if (saved.length > 0) {
          // 이전 대화가 있으면 greeting 없이 이전 대화만 표시
          return [c.id, saved];
        }
        const greeting = { id: 0, from: 'counselor' as const, text: c.greeting };
        return [c.id, [greeting]];
      })
    )
  );

  const updateHistory = (counselorId: number, msgs: Message[]) => {
    setHistoryMap((prev) => ({ ...prev, [counselorId]: msgs }));
    persistMessages(counselorId, msgs);
  };

  const lastMessageOf = (c: Counselor) => {
    const msgs = historyMap[c.id];
    if (!msgs || msgs.length === 0) return c.preview;
    const last = msgs[msgs.length - 1];
    return (last.from === 'user' ? '나: ' : '') + last.text;
  };

  return (
    <Modal
      title={selectedCounselor ? selectedCounselor.name : '💬 채팅하기'}
      onClose={onClose}
      size="lg"
    >
      {selectedCounselor ? (
        <ChatScreen
          counselor={selectedCounselor}
          messages={historyMap[selectedCounselor.id]}
          prevCount={prevCountMap[selectedCounselor.id]}
          onMessagesChange={(msgs) => updateHistory(selectedCounselor.id, msgs)}
          onBack={() => setSelectedCounselor(null)}
          gameSessionId={gameSessionId}
        />
      ) : (
        <CounselorList
          counselors={COUNSELORS}
          lastMessageOf={lastMessageOf}
          onSelect={setSelectedCounselor}
        />
      )}
    </Modal>
  );
};

// ──────────────────────────────────────────────────────────
// 상담사 목록
// ──────────────────────────────────────────────────────────
interface CounselorListProps {
  counselors: Counselor[];
  lastMessageOf: (c: Counselor) => string;
  onSelect: (c: Counselor) => void;
}

const CounselorList = ({ counselors, lastMessageOf, onSelect }: CounselorListProps) => (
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
          <span className="text-sm font-bold text-gray-900">{c.name}</span>
          <p className="text-xs text-gray-500 mt-0.5 truncate">{lastMessageOf(c)}</p>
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
  messages: Message[];
  prevCount: number;
  onMessagesChange: (msgs: Message[]) => void;
  onBack: () => void;
  gameSessionId?: string;
}

const AI_API_BASE = 'https://controllably-copacetic-johan.ngrok-free.dev';

const ChatScreen = ({ counselor, messages, prevCount, onMessagesChange, onBack, gameSessionId }: ChatScreenProps) => {
  const [input, setInput] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);
  const textareaRef = useRef<HTMLTextAreaElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleInput = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    setInput(e.target.value);
    const ta = textareaRef.current;
    if (ta) {
      ta.style.height = 'auto';
      ta.style.height = `${ta.scrollHeight}px`;
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  const sendMessage = async () => {
    const trimmed = input.trim();
    if (!trimmed || isLoading) return;

    const userMsg: Message = { id: Date.now(), from: 'user', text: trimmed };
    setInput('');
    setIsLoading(true);
    if (textareaRef.current) {
      textareaRef.current.style.height = 'auto';
    }

    onMessagesChange([...messages, userMsg]);

    try {
      const history = messages.map((m) => ({
        role: m.from === 'user' ? 'user' : 'assistant',
        content: m.text,
      }));

      const res = await fetch(`${AI_API_BASE}/chat`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'ngrok-skip-browser-warning': 'true',
        },
        body: JSON.stringify({ message: trimmed, history, relation: counselor.relation, ...(gameSessionId ? { gameSessionId } : {}) }),
      });

      if (!res.ok) throw new Error('API error');
      const data = await res.json();

      onMessagesChange([
        ...messages,
        userMsg,
        { id: Date.now() + 1, from: 'counselor', text: data.response },
      ]);
    } catch {
      onMessagesChange([
        ...messages,
        userMsg,
        { id: Date.now() + 1, from: 'counselor', text: '죄송해요, 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요.' },
      ]);
    } finally {
      setIsLoading(false);
    }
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
          목록으로
        </button>
      </div>

      {/* 메시지 목록 */}
      <div className="flex-1 overflow-y-auto overflow-x-hidden px-4 py-3">
        {/* 이전 세션 메시지 */}
        {prevCount > 0 && (
          <div className="space-y-3 opacity-40 mb-3">
            {messages.slice(0, prevCount).map((msg) => (
              <div
                key={msg.id}
                className={`flex gap-2 min-w-0 ${msg.from === 'user' ? 'flex-row-reverse' : 'flex-row'}`}
              >
                {msg.from === 'counselor' && (
                  <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-base shrink-0 self-end">
                    {counselor.avatar}
                  </div>
                )}
                <div
                  className={`max-w-[75%] min-w-0 wrap-break-word px-3 py-2 rounded-2xl text-sm leading-relaxed ${
                    msg.from === 'user'
                      ? 'bg-seulgeum-blue text-white rounded-br-sm'
                      : 'bg-gray-100 text-gray-800 rounded-bl-sm'
                  }`}
                >
                  {msg.text}
                </div>
              </div>
            ))}
          </div>
        )}

        {/* 구분선 */}
        {prevCount > 0 && (
          <div className="flex items-center gap-2 my-3">
            <hr className="flex-1 border-dashed border-gray-200" />
            <span className="text-xs text-gray-400 shrink-0">새 대화 시작</span>
            <hr className="flex-1 border-dashed border-gray-200" />
          </div>
        )}

        {/* 현재 세션 메시지 */}
        <div className="space-y-3">
          {messages.slice(prevCount).map((msg) => (
            <div
              key={msg.id}
              className={`flex gap-2 min-w-0 ${msg.from === 'user' ? 'flex-row-reverse' : 'flex-row'}`}
            >
              {msg.from === 'counselor' && (
                <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-base shrink-0 self-end">
                  {counselor.avatar}
                </div>
              )}
              <div
                className={`max-w-[75%] min-w-0 wrap-break-word px-3 py-2 rounded-2xl text-sm leading-relaxed ${
                  msg.from === 'user'
                    ? 'bg-seulgeum-blue text-white rounded-br-sm'
                    : 'bg-gray-100 text-gray-800 rounded-bl-sm'
                }`}
              >
                {msg.text}
              </div>
            </div>
          ))}
        </div>
        <div ref={bottomRef} />
      </div>

      {/* 입력 */}
      <div className="px-4 py-3 border-t border-gray-100 flex gap-2 items-end">
        <textarea
          ref={textareaRef}
          rows={1}
          value={input}
          onChange={handleInput}
          onKeyDown={handleKeyDown}
          placeholder={isLoading ? '상대방이 입력 중입니다...' : '메시지를 입력하세요...'}
          disabled={isLoading}
          className="flex-1 min-w-0 resize-none overflow-hidden bg-gray-50 border border-gray-200 rounded-2xl px-4 py-2 text-sm text-gray-900 placeholder-gray-400 outline-none focus:border-blue-400 disabled:opacity-60 leading-relaxed"
        />
        <button
          onClick={sendMessage}
          disabled={isLoading}
          className="w-9 h-9 rounded-full bg-seulgeum-blue flex items-center justify-center hover:bg-blue-600 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
        >
          <Send size={15} className="text-white" />
        </button>
      </div>
    </div>
  );
};
