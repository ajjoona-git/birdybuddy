import { Outlet } from 'react-router-dom';
import Menu from '../common/Menu';
import Header from '../common/Header';

export const DefaultLayout = () => {
  return (
    // 실시간 화면은 최소값으로, 장기 데이터 페이지는 좀 넓게
    <div className="min-h-screen md:max-h-[110vh] min-w-sm w-full flex flex-col px-4 bg-bg-primary">
      <Header/>
      <Menu/>
      <main className="flex flex-1 flex-col w-full h-full min-h-0">
        <Outlet />
      </main>
    </div>
  );
};