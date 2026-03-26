import { useEffect, useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '@/stores/useAuthStore';
import { getReports, createReport, getDashboard } from '@/services/gameService';
import type { ApiReportListItem, ReportStatus, ApiDashboardReport } from '@/types/game';

// ── 공통 상수 ─────────────────────────────────────────────

const STATUS_LABEL: Record<ReportStatus, string> = {
  COMPLETED: '완료',
  FAILED_AI_ERROR: 'AI 오류',
  FAILED_DATA_ERROR: '데이터 오류',
  FAILED: '실패',
};

const STATUS_COLOR: Record<ReportStatus, string> = {
  COMPLETED: 'bg-green-100 text-green-700',
  FAILED_AI_ERROR: 'bg-yellow-100 text-yellow-700',
  FAILED_DATA_ERROR: 'bg-red-100 text-red-700',
  FAILED: 'bg-red-100 text-red-700',
};

const GRADE_COLOR: Record<string, string> = {
  S: 'text-purple-600',
  A: 'text-green-600',
  B: 'text-blue-600',
  F: 'text-red-500',
};

const GRADE_BADGE: Record<string, string> = {
  S: 'bg-purple-100 text-purple-700 border-purple-200',
  A: 'bg-green-100 text-green-700 border-green-200',
  B: 'bg-blue-100 text-blue-600 border-blue-200',
  F: 'bg-red-100 text-red-500 border-red-200',
};

const GRADE_VALUE: Record<string, number> = { S: 4, A: 3, B: 2, F: 1 };

type TrendDir = 'up' | 'down' | 'same';
const getTrend = (prev: number, curr: number): TrendDir => {
  if (curr > prev) return 'up';
  if (curr < prev) return 'down';
  return 'same';
};

// ── 대시보드 서브 컴포넌트 ────────────────────────────────

const TrendArrow = ({ trend, goodDir = 'up' }: { trend: TrendDir; goodDir?: 'up' | 'down' }) => {
  if (trend === 'same') return <span className="text-gray-300 text-xs">─</span>;
  const isGood = trend === goodDir;
  return (
    <span className={`text-sm font-bold ${isGood ? 'text-green-500' : 'text-red-400'}`}>
      {trend === 'up' ? '↑' : '↓'}
    </span>
  );
};

const GradeTimeline = ({ reports }: { reports: ApiDashboardReport[] }) => (
  <div className="bg-white border border-gray-100 rounded-2xl p-5">
    <h4 className="text-sm font-bold text-gray-700 mb-4">📈 등급 추이</h4>
    <div className="flex items-center gap-1 overflow-x-auto pb-1">
      {reports.map((r, i) => {
        const trend =
          i > 0
            ? getTrend(
                GRADE_VALUE[reports[i - 1].endingGrade] ?? 0,
                GRADE_VALUE[r.endingGrade] ?? 0,
              )
            : 'same';
        return (
          <div key={r.reportId} className="flex items-center gap-1 shrink-0">
            {i > 0 && (
              <div className="flex items-center justify-center w-6">
                <TrendArrow trend={trend} goodDir="up" />
              </div>
            )}
            <div className="flex flex-col items-center gap-1">
              <div
                className={`w-10 h-10 rounded-xl flex items-center justify-center text-sm font-black border ${
                  GRADE_BADGE[r.endingGrade] ?? 'bg-gray-100 text-gray-500 border-gray-200'
                }`}
              >
                {r.endingGrade}
              </div>
              <span className="text-[10px] text-gray-400">{i + 1}회</span>
            </div>
          </div>
        );
      })}
    </div>
  </div>
);

const BalanceChart = ({ reports }: { reports: ApiDashboardReport[] }) => {
  const maxAbs = Math.max(...reports.map((r) => Math.abs(r.finalBalance)), 1);
  const CHART_H = 72;
  return (
    <div className="bg-white border border-gray-100 rounded-2xl p-5">
      <h4 className="text-sm font-bold text-gray-700 mb-4">💰 최종 잔액 추이</h4>
      <div className="flex items-end gap-2">
        {reports.map((r, i) => {
          const ratio = Math.abs(r.finalBalance) / maxAbs;
          const height = Math.max(ratio * CHART_H, 6);
          const isPositive = r.finalBalance >= 0;
          const formatted = new Intl.NumberFormat('ko-KR', {
            notation: 'compact',
            maximumFractionDigits: 1,
          }).format(r.finalBalance);
          return (
            <div key={r.reportId} className="flex-1 flex flex-col items-center gap-1 min-w-0">
              <span className="text-[9px] text-gray-500 truncate w-full text-center">
                {formatted}원
              </span>
              <div
                className={`w-full rounded-t-md ${isPositive ? 'bg-seulgeum-blue' : 'bg-red-400'}`}
                style={{ height: `${height}px` }}
              />
              <span className="text-[10px] text-gray-400">{i + 1}회</span>
            </div>
          );
        })}
      </div>
    </div>
  );
};

const StatRow = ({
  label,
  emoji,
  first,
  latest,
  goodDir,
}: {
  label: string;
  emoji: string;
  first: number;
  latest: number;
  goodDir: 'up' | 'down';
}) => {
  const delta = latest - first;
  const trend = getTrend(first, latest);
  const isGood = trend === goodDir || trend === 'same';
  return (
    <div className="flex items-center justify-between py-3 border-b border-gray-50 last:border-0">
      <div className="flex items-center gap-2">
        <span className="text-base">{emoji}</span>
        <span className="text-sm text-gray-700">{label}</span>
      </div>
      <div className="flex items-center gap-2">
        <span className="text-xs text-gray-400">{first}회</span>
        <span className="text-gray-300 text-xs">→</span>
        <span className="text-sm font-bold text-gray-900">{latest}회</span>
        {delta !== 0 ? (
          <span
            className={`text-xs font-bold px-1.5 py-0.5 rounded-full flex items-center gap-0.5 ${
              isGood ? 'bg-green-100 text-green-600' : 'bg-red-100 text-red-500'
            }`}
          >
            {delta > 0 ? '+' : ''}
            {delta}
            <TrendArrow trend={trend} goodDir={goodDir} />
          </span>
        ) : (
          <span className="text-[11px] text-gray-400 px-1 py-0.5">변화없음</span>
        )}
      </div>
    </div>
  );
};

const StatsComparison = ({
  first,
  latest,
}: {
  first: ApiDashboardReport;
  latest: ApiDashboardReport;
}) => (
  <div className="bg-white border border-gray-100 rounded-2xl p-5">
    <h4 className="text-sm font-bold text-gray-700 mb-1">
      📊 행동 지표 변화{' '}
      <span className="text-xs text-gray-400 font-normal">(1회차 → 최근)</span>
    </h4>
    <StatRow
      label="충동소비"
      emoji="🛒"
      first={first.impulseCount}
      latest={latest.impulseCount}
      goodDir="down"
    />
    <StatRow
      label="사기 피해"
      emoji="🎣"
      first={first.fraudCount}
      latest={latest.fraudCount}
      goodDir="down"
    />
    <StatRow
      label="올바른 금융행동"
      emoji="✅"
      first={first.financialBehaviorCount}
      latest={latest.financialBehaviorCount}
      goodDir="up"
    />
  </div>
);

const AILatestComment = ({
  text,
  grade,
  date,
}: {
  text: string;
  grade: string;
  date: string;
}) => (
  <div className="bg-blue-50 border border-blue-100 rounded-2xl p-5">
    <div className="flex items-center gap-2 mb-3">
      <span className="text-sm">💬</span>
      <h4 className="text-sm font-bold text-blue-700">최근 회차 AI 종합 평가</h4>
      <span
        className={`text-xs font-black px-2 py-0.5 rounded-full border ${
          GRADE_BADGE[grade] ?? 'bg-gray-100 text-gray-600 border-gray-200'
        }`}
      >
        {grade}등급
      </span>
    </div>
    <p className="text-sm text-gray-700 leading-relaxed italic">"{text}"</p>
    <p className="text-xs text-gray-400 mt-2 text-right">
      {new Date(date).toLocaleDateString('ko-KR', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
      })}
    </p>
  </div>
);

const DashboardView = ({ reports }: { reports: ApiDashboardReport[] }) => {
  if (reports.length === 0) {
    return (
      <div className="bg-blue-50 rounded-3xl p-12 text-center">
        <div className="text-5xl mb-4">📊</div>
        <h4 className="text-xl font-black text-gray-900 mb-2">아직 비교할 데이터가 없어요</h4>
        <p className="text-gray-500 text-sm">게임을 완료하면 여기서 기록을 비교할 수 있어요.</p>
      </div>
    );
  }
  const latest = reports[reports.length - 1];
  const first = reports[0];
  return (
    <div className="space-y-4">
      <GradeTimeline reports={reports} />
      <BalanceChart reports={reports} />
      {reports.length >= 2 && <StatsComparison first={first} latest={latest} />}
      <AILatestComment
        text={latest.feedback.finAll}
        grade={latest.endingGrade}
        date={latest.createdAt}
      />
    </div>
  );
};

// ── 메인 컴포넌트 ─────────────────────────────────────────

export const ReportList = () => {
  const { user } = useAuthStore();
  const navigate = useNavigate();

  const [activeTab, setActiveTab] = useState<'dashboard' | 'list'>('dashboard');

  // 목록
  const [reports, setReports] = useState<ApiReportListItem[]>([]);
  const [listLoading, setListLoading] = useState(true);
  const [listError, setListError] = useState<string | null>(null);
  const [retryingId, setRetryingId] = useState<string | null>(null);

  // 대시보드
  const [dashReports, setDashReports] = useState<ApiDashboardReport[]>([]);
  const [dashLoading, setDashLoading] = useState(true);
  const [dashError, setDashError] = useState<string | null>(null);
  const dashLoaded = useRef(false);

  const fetchReports = async () => {
    setListLoading(true);
    setListError(null);
    try {
      const data = await getReports();
      setReports(data.reports);
    } catch {
      setListError('보고서 목록을 불러오지 못했어요. 잠시 후 다시 시도해 주세요.');
    } finally {
      setListLoading(false);
    }
  };

  const fetchDashboard = async () => {
    setDashLoading(true);
    setDashError(null);
    try {
      const data = await getDashboard();
      setDashReports(data.reports);
      dashLoaded.current = true;
    } catch {
      setDashError('대시보드 데이터를 불러오지 못했어요.');
    } finally {
      setDashLoading(false);
    }
  };

  // 마운트 시 둘 다 병렬 로드
  useEffect(() => {
    fetchReports();
    fetchDashboard();
  }, []);

  const handleRetry = async (report: ApiReportListItem) => {
    setRetryingId(report.reportId);
    try {
      await createReport(report.sessionId);
      await fetchReports();
    } catch {
      await fetchReports();
    } finally {
      setRetryingId(null);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-6 py-12 animate-in fade-in duration-500">
      {/* 헤더 */}
      <header className="mb-8">
        <h2 className="text-3xl font-black text-gray-900 mb-2">
          <span className="text-seulgeum-blue">{user?.name || '사용자'}</span> 님의 성장 기록
        </h2>
        <p className="text-gray-500 font-medium">AI가 분석한 나의 금융 습관 리포트를 확인해 보세요.</p>
      </header>

      {/* 탭 */}
      <div className="flex gap-1 bg-gray-100 rounded-xl p-1 mb-8 w-fit">
        {(['dashboard', 'list'] as const).map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`px-5 py-2 rounded-lg text-sm font-bold transition-all ${
              activeTab === tab
                ? 'bg-white text-gray-900 shadow-sm'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            {tab === 'dashboard' ? '📊 대시보드' : '📋 목록'}
          </button>
        ))}
      </div>

      {/* 대시보드 탭 */}
      {activeTab === 'dashboard' && (
        <>
          {dashLoading ? (
            <div className="flex flex-col items-center gap-4 py-20">
              <div className="w-10 h-10 rounded-full border-4 border-seulgeum-blue border-t-transparent animate-spin" />
              <p className="text-gray-400 text-sm">대시보드를 불러오는 중...</p>
            </div>
          ) : dashError ? (
            <div className="flex flex-col items-center gap-4 py-20">
              <p className="text-red-500 font-medium">{dashError}</p>
              <button
                onClick={fetchDashboard}
                className="bg-seulgeum-blue text-white px-6 py-2 rounded-xl font-bold text-sm hover:bg-blue-600 transition-all"
              >
                다시 시도
              </button>
            </div>
          ) : (
            <DashboardView reports={dashReports} />
          )}
        </>
      )}

      {/* 목록 탭 */}
      {activeTab === 'list' && (
        <>
          {listLoading ? (
            <div className="flex flex-col items-center gap-4 py-20">
              <div className="w-10 h-10 rounded-full border-4 border-seulgeum-blue border-t-transparent animate-spin" />
              <p className="text-gray-400 text-sm">보고서를 불러오는 중...</p>
            </div>
          ) : listError ? (
            <div className="flex flex-col items-center gap-4 py-20">
              <p className="text-red-500 font-medium">{listError}</p>
              <button
                onClick={fetchReports}
                className="bg-seulgeum-blue text-white px-6 py-2 rounded-xl font-bold text-sm hover:bg-blue-600 transition-all"
              >
                다시 시도
              </button>
            </div>
          ) : reports.length === 0 ? (
            <div className="bg-blue-50 rounded-3xl p-12 text-center">
              <div className="text-5xl mb-4">📋</div>
              <h4 className="text-xl font-black text-gray-900 mb-2">아직 보고서가 없어요</h4>
              <p className="text-gray-500 text-sm">게임을 완료하면 AI 분석 보고서가 생성됩니다.</p>
            </div>
          ) : (
            <div className="grid gap-4">
              {reports.map((report) => {
                const isCompleted = report.reportStatus === 'COMPLETED';
                const isRetryable = report.reportStatus === 'FAILED_AI_ERROR';
                const isRetrying = retryingId === report.reportId;
                return (
                  <div
                    key={report.reportId}
                    className={`bg-white border rounded-2xl p-6 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 transition-all ${
                      isCompleted
                        ? 'border-gray-100 hover:shadow-lg hover:border-seulgeum-blue/30 cursor-pointer'
                        : 'border-gray-100'
                    }`}
                    onClick={() => isCompleted && navigate(`/report/${report.reportId}`)}
                  >
                    <div className="flex items-center gap-4">
                      <div className="w-14 h-14 rounded-2xl bg-gray-50 flex items-center justify-center shrink-0">
                        {isCompleted ? (
                          <span className={`text-3xl font-black ${GRADE_COLOR[report.endingGrade] ?? 'text-gray-400'}`}>
                            {report.endingGrade}
                          </span>
                        ) : (
                          <span className="text-2xl">📋</span>
                        )}
                      </div>
                      <div>
                        <div className="flex items-center gap-2 mb-1">
                          <span className={`text-xs font-bold px-2 py-0.5 rounded-full ${STATUS_COLOR[report.reportStatus]}`}>
                            {STATUS_LABEL[report.reportStatus]}
                          </span>
                        </div>
                        <p className="text-sm text-gray-500">
                          {new Date(report.createdAt).toLocaleDateString('ko-KR', {
                            year: 'numeric',
                            month: 'long',
                            day: 'numeric',
                          })}
                        </p>
                        {isCompleted && (
                          <p className="text-xs text-gray-400 mt-0.5">
                            최종 잔액: {new Intl.NumberFormat('ko-KR').format(report.finalBalance)}원
                          </p>
                        )}
                        {!isCompleted && !isRetryable && (
                          <p className="text-xs text-red-400 mt-0.5">보고서 생성에 실패했어요.</p>
                        )}
                      </div>
                    </div>
                    <div className="shrink-0">
                      {isCompleted && (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            navigate(`/report/${report.reportId}`);
                          }}
                          className="bg-gray-900 text-white px-5 py-2.5 rounded-xl font-bold text-sm hover:bg-black transition-all"
                        >
                          리포트 보기
                        </button>
                      )}
                      {isRetryable && (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            handleRetry(report);
                          }}
                          disabled={isRetrying}
                          className="bg-yellow-500 text-white px-5 py-2.5 rounded-xl font-bold text-sm hover:bg-yellow-600 transition-all disabled:opacity-60"
                        >
                          {isRetrying ? '재시도 중...' : '다시 생성하기'}
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}
    </div>
  );
};