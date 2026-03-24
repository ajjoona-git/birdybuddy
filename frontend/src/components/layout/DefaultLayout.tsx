import { Outlet } from 'react-router-dom';
import Menu from '../common/Menu';
import Header from '../common/Header';
import { useAlertStore } from '../../store/alertStore';

export const DefaultLayout = () => {
  const { isVisible, message } = useAlertStore();

  return (
    // 실시간 화면은 최소값으로, 장기 데이터 페이지는 좀 넓게
    <div className="bg-bg-primary flex min-h-screen w-full min-w-sm flex-col px-4 lg:max-h-[125vh]">
      <Header />
      <Menu />
      <main className="flex h-full min-h-0 w-full flex-1 flex-col">
        <Outlet />
      </main>

      {isVisible && (
        <div className="pointer-events-none fixed inset-0 z-50 flex items-center justify-center bg-red-400/50">
          <div className="pointer-events-auto rounded-lg border-5 bg-white px-6 py-3 text-7xl font-extrabold">
            {message}
          </div>
        </div>
      )}
    </div>
  );
};
