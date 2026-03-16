import { Outlet } from 'react-router-dom';
import Menu from '../common/Menu';
import Header from '../common/Header';

export const DefaultLayout = () => {
  return (
    <div className="min-h-screen min-w-sm w-full flex flex-col px-4 bg-amber-200">
      <Header/>
      <Menu/>
      <main className="flex flex-1 w-full h-full">
        <Outlet />
      </main>
    </div>
  );
};