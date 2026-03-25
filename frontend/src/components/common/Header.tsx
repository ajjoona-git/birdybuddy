import { useTimeStore } from '../../store/timeStore';
// import { dummyStatus } from '../../types/dummies';

const Header = () => {
  // const time = new Date();
  // const status = dummyStatus;
  const displayTime = useTimeStore((state) => state.displayTime);
  const statusInfo = useTimeStore((state) => state.statusInfo);

  const formattedTime =
    displayTime?.toLocaleString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    }) ?? '로딩중입니다';

  return (
    <header className="bg-bg-primary text-text-primary flex h-18 w-full flex-row items-end justify-between py-4 pr-4">
      <span>
        <h1 className="text-3xl font-bold">허수아비 (Scarecrow)</h1>
      </span>
      <span className="text-text-tertiary text-sm">
        {formattedTime} | 날씨: {statusInfo?.weather ?? '-'} | 기온:{' '}
        {statusInfo?.temp ?? '-'}℃ | 풍속:
        {statusInfo?.windSpeed ?? '-'}m/s | 풍향:{' '}
        {statusInfo?.windDirection ?? '-'}
      </span>
    </header>
  );
};

export default Header;
