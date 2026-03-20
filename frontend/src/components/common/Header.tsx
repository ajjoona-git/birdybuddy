// import { useTimeStore } from "../../store/timeStore";
import { dummyStatus } from "../../types/dummies";

const Header = () => {
  const time = new Date();
  const status = dummyStatus;
  // const time = useTimeStore().displayTime;
  const formattedTime = time.toLocaleString('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });

  return (
    <header className="w-full h-18 py-4 flex flex-row justify-between items-end bg-bg-primary text-text-primary pr-4">
      <span>
        <h1 className="font-bold text-3xl">허수아비 (Scarecrow)</h1>
      </span>
      <span className="text-sm text-text-tertiary">
        {formattedTime} | 기온: {status.temp} | 풍속: {status.wind} | 날씨: {status.weather}
      </span>
    </header>
  );
};

export default Header;