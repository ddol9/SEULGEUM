import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ChevronLeft } from 'lucide-react';
import { getReport } from '@/services/gameService';
import { ApiException } from '@/services/apiClient';
import type { ApiReportDetail } from '@/types/game';

const GRADE_STYLE: Record<string, { bg: string; text: string; label: string }> = {
  S: { bg: 'bg-purple-100', text: 'text-purple-600', label: '최우수' },
  A: { bg: 'bg-green-100', text: 'text-green-600', label: '우수' },
  B: { bg: 'bg-blue-100', text: 'text-blue-600', label: '양호' },
  F: { bg: 'bg-red-100', text: 'text-red-500', label: '분발 필요' },
};

interface FeedbackItem {
  label: string;
  emoji: string;
  key: keyof ApiReportDetail['feedback'];
}

const FEEDBACK_ITEMS: FeedbackItem[] = [
  { label: '금융 지식', emoji: '🧠', key: 'finKnow' },
  { label: '금융 행동', emoji: '💼', key: 'finAct' },
  { label: '충동소비', emoji: '🛒', key: 'finImpulse' },
  { label: '금융사기 대응', emoji: '🛡️', key: 'finCheat' },
  { label: '종합 평가', emoji: '⭐', key: 'finAll' },
];

export const ReportDetail = () => {
  const { reportId } = useParams<{ reportId: string }>();
  const navigate = useNavigate();

  const [report, setReport] = useState<ApiReportDetail | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!reportId) return;
    setIsLoading(true);
    setError(null);
    getReport(reportId)
      .then(setReport)
      .catch((e) => {
        if (e instanceof ApiException && e.status === 409) {
          setError('보고서 생성에 실패했어요. 목록에서 다시 시도해 주세요.');
        } else {
          setError('보고서를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.');
        }
      })
      .finally(() => setIsLoading(false));
  }, [reportId]);

  if (isLoading) {
    return (
      <div className="max-w-3xl mx-auto px-6 py-24 flex flex-col items-center gap-4">
        <div className="w-10 h-10 rounded-full border-4 border-seulgeum-blue border-t-transparent animate-spin" />
        <p className="text-gray-400 text-sm">리포트를 불러오는 중...</p>
      </div>
    );
  }

  if (error || !report) {
    return (
      <div className="max-w-3xl mx-auto px-6 py-24 flex flex-col items-center gap-4">
        <p className="text-red-500 font-medium">{error ?? '알 수 없는 오류가 발생했어요.'}</p>
        <button
          onClick={() => navigate('/report')}
          className="bg-seulgeum-blue text-white px-6 py-2 rounded-xl font-bold text-sm hover:bg-blue-600 transition-all"
        >
          목록으로 돌아가기
        </button>
      </div>
    );
  }

  const gradeStyle = GRADE_STYLE[report.endingGrade] ?? { bg: 'bg-gray-100', text: 'text-gray-600', label: '알 수 없음' };
  const formattedBalance = new Intl.NumberFormat('ko-KR').format(report.finalBalance);

  return (
    <div className="max-w-3xl mx-auto px-6 py-12 animate-in fade-in duration-500 space-y-8">
      {/* 뒤로 가기 */}
      <button
        onClick={() => navigate('/report')}
        className="flex items-center gap-1 text-sm text-gray-500 hover:text-seulgeum-blue transition-colors font-medium"
      >
        <ChevronLeft size={16} />
        목록으로
      </button>

      {/* 헤더: 등급 + 주요 수치 */}
      <div className="bg-white border border-gray-100 rounded-3xl p-8 flex flex-col sm:flex-row items-center gap-6">
        <div className={`w-20 h-20 rounded-2xl ${gradeStyle.bg} flex flex-col items-center justify-center shrink-0`}>
          <span className={`text-4xl font-black ${gradeStyle.text}`}>{report.endingGrade}</span>
          <span className={`text-xs font-bold ${gradeStyle.text}`}>{gradeStyle.label}</span>
        </div>
        <div className="flex-1 grid grid-cols-2 sm:grid-cols-4 gap-4 w-full">
          <Stat label="최종 잔액" value={`${formattedBalance}원`} />
          <Stat label="충동소비" value={`${report.impulseCount}회`} />
          <Stat label="사기 피해" value={`${report.fraudCount}회`} />
          <Stat label="올바른 금융행동" value={`${report.financialBehaviorCount}회`} />
        </div>
      </div>

      {/* AI 피드백 */}
      <div className="space-y-3">
        <h3 className="text-lg font-black text-gray-900">AI 분석 피드백</h3>
        {FEEDBACK_ITEMS.map(({ label, emoji, key }) => (
          <div key={key} className="bg-white border border-gray-100 rounded-2xl p-5">
            <div className="flex items-center gap-2 mb-2">
              <span className="text-lg">{emoji}</span>
              <span className="text-sm font-bold text-gray-700">{label}</span>
            </div>
            <p className="text-sm text-gray-600 leading-relaxed">{report.feedback[key]}</p>
          </div>
        ))}
      </div>

      {/* 생성일 */}
      <p className="text-xs text-gray-400 text-center">
        생성일: {new Date(report.createdAt).toLocaleString('ko-KR')}
      </p>
    </div>
  );
};

const Stat = ({ label, value }: { label: string; value: string }) => (
  <div className="text-center sm:text-left">
    <p className="text-xs text-gray-400 font-semibold mb-1">{label}</p>
    <p className="text-base font-black text-gray-900">{value}</p>
  </div>
);
