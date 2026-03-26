// hooks/useTimeInit.ts
import { useEffect } from 'react';
import { useTimeStore } from '../store/timeStore';

export const useTime = () => {
  useEffect(() => {
    const { fetchServerTime, tick } = useTimeStore.getState();
    fetchServerTime();

    const syncInterval = setInterval(fetchServerTime, 60 * 60 * 1000); //1시간마다 서버 시간 동기화
    const tickInterval = setInterval(tick, 1000); //1초마다 보여주는 시간 갱신

    return () => {
      clearInterval(syncInterval);
      clearInterval(tickInterval);
    };
  }, []);
};
