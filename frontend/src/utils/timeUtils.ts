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