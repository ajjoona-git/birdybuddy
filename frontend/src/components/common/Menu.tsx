import { NavLink } from 'react-router-dom';

const Menu = () => {
  // 활성화된 탭의 스타일을 정의
  const activeClass = "h-full text-center px-4 py-2 text-text-primary font-bold border-b-4 border-text-primary bg-bg-primary";
  const inactiveClass = "h-full text-center px-4 py-2 font-bold text-text-secondary";

  return (
    <nav className="flex items-center w-full h-12 bg-bg-secondary text-center">
      <NavLink 
        to="/" 
        className={({ isActive }) => ` ${isActive ? activeClass : inactiveClass}`}
        >
        <span> 실시간 조회</span>
      </NavLink>
        


      <NavLink 
        to="/long-term" 
        className={({ isActive }) => `${isActive ? activeClass : inactiveClass}`}
        >
        <span>장기 조회</span>
      </NavLink>

    </nav>
  );
};

export default Menu;