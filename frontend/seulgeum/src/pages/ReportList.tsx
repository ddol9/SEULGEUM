import { useAuthStore } from '@/stores/useAuthStore';

export const ReportList = () => {
  const { user } = useAuthStore();

  // 실제로는 API로 가져오겠지만, 지금은 test.html처럼 가짜 데이터를 만듭니다.
  const reports = [
    { id: 1, title: '1개월 차: 금융의 기초', date: '2024-03-01', score: 85, status: '완료' },
    { id: 2, title: '2개월 차: 소비와 저축', date: '2024-03-08', score: 92, status: '완료' },
    { id: 3, title: '3개월 차: 보이스피싱 예방', date: '-', score: 0, status: '진행 중' },
  ];

  return (
    <div className="max-w-4xl mx-auto px-6 py-12 animate-in fade-in duration-500">
      <header className="mb-12">
        <h2 className="text-3xl font-black text-gray-900 mb-2">
          <span className="text-seulgeum-blue">{user?.name || '사용자'}</span> 님의 성장 기록
        </h2>
        <p className="text-gray-500 font-medium">지금까지 학습한 금융 리포트를 확인할 수 있어요.</p>
      </header>

      <div className="grid gap-6">
        {reports.map((report) => (
          <div 
            key={report.id}
            className="group bg-white border border-gray-100 p-8 rounded-3xl flex flex-col md:flex-row justify-between items-center hover:shadow-xl hover:shadow-blue-100/50 hover:border-seulgeum-blue/30 transition-all cursor-pointer"
          >
            <div className="flex items-center gap-6 mb-4 md:mb-0">
              <div className={`w-14 h-14 rounded-2xl flex items-center justify-center text-2xl ${
                report.status === '완료' ? 'bg-blue-50 text-seulgeum-blue' : 'bg-gray-100 text-gray-400'
              }`}>
                {report.status === '완료' ? '📜' : '🔒'}
              </div>
              <div>
                <h4 className="text-xl font-bold text-gray-900 group-hover:text-seulgeum-blue transition-colors">
                  {report.title}
                </h4>
                <p className="text-gray-400 text-sm font-medium">학습일: {report.date}</p>
              </div>
            </div>

            <div className="flex items-center gap-8 w-full md:w-auto border-t md:border-t-0 pt-4 md:pt-0">
              <div className="text-center">
                <p className="text-xs text-gray-400 font-bold uppercase tracking-wider mb-1">Score</p>
                <p className={`text-2xl font-black ${report.score >= 90 ? 'text-green-500' : 'text-seulgeum-blue'}`}>
                  {report.score > 0 ? `${report.score}점` : '-'}
                </p>
              </div>
              <button className={`flex-1 md:flex-none px-6 py-3 rounded-xl font-bold transition-all ${
                report.status === '완료' 
                ? 'bg-gray-900 text-white hover:bg-black' 
                : 'bg-gray-100 text-gray-400 cursor-not-allowed'
              }`}>
                리포트 보기
              </button>
            </div>
          </div>
        ))}
      </div>

      <div className="mt-12 bg-blue-50 p-8 rounded-4xl text-center">
        <p className="text-seulgeum-blue font-bold mb-2">💡 다음 목표</p>
        <h4 className="text-xl font-black text-gray-900">
          보이스피싱 예방 단계를 완료하고 리포트를 받아보세요!
        </h4>
      </div>
    </div>
  );
};