import { Outlet } from 'react-router-dom';
import Menu from '../common/Menu';
import Header from '../common/Header';

export const DefaultLayout = () => {
  return (
    // 실시간 화면은 최소값으로, 장기 데이터 페이지는 좀 넓게
    <div className="bg-bg-primary flex min-h-screen w-full min-w-sm flex-col px-4 lg:max-h-[100vh]">
      <Header />
      <Menu />
      <main className="flex h-full min-h-0 w-full flex-1 flex-col">
        <Outlet />
      </main>
    </div>
  );
};
