const Header = () => {
  return (
    <header className="w-full h-18 py-4 flex flex-row justify-between items-end bg-bg-primary text-text-primary">
      <span>
        <h1 className="font-bold text-3xl">허수아비 (Scarecrow)</h1>
      </span>
      <span className="text-sm text-text-tertiary">
        날짜 데이터
      </span>
    </header>
  );
};

export default Header;