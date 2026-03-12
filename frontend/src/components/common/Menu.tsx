import { NavLink } from 'react-router-dom';

const Menu = () => {
  // 활성화된 탭의 스타일을 정의
  const activeClass = "text-blue-500";
  const inactiveClass = "text-gray-200";

  return (
    <nav className="flex items-center gap-6 px-2 border-b w-full h-10">
      <NavLink 
        to="/" 
        className={({ isActive }) => isActive ? activeClass : inactiveClass}
      >
        실시간 조회
      </NavLink>
      <NavLink 
        to="/long-term" 
        className={({ isActive }) => isActive ? activeClass : inactiveClass}
      >
        장기 조회
      </NavLink>
    </nav>
  );
};

export default Menu;