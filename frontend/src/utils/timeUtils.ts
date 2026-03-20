export interface TimeDiff {
  hours: number;
  minutes: number;
  seconds: number;
  isPast: boolean;  // 이게 필요할까? 오류를 잡을 수 있을지도..?
}

export const getTimeDiff = (target: Date, current: Date): TimeDiff => {
  const diffMs = target.getTime() - current.getTime();
  const totalSeconds = Math.floor(Math.abs(diffMs) / 1000);

  return {
    hours: Math.floor(totalSeconds / 3600),
    minutes: Math.floor((totalSeconds % 3600) / 60),
    seconds: totalSeconds % 60,
    isPast: diffMs < 0,
  };
};

export const formatTime = (dateStr: string): string => {
  return new Date(dateStr).toLocaleString('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false,
  });
};

export const formatTimeDiff = (diff: TimeDiff): string => {
  if (diff.hours > 0) return `${diff.hours}시간 ${diff.minutes}분 전`;
  if (diff.minutes > 0) return `${diff.minutes}분 ${diff.seconds}초 전`;
  return `${diff.seconds}초 전`;
};