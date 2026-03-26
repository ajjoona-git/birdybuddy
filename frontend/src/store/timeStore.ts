// store/timeStore.ts
import { create } from 'zustand';
import { getStatusInfo } from '../api/commonService';
import { formatTimeDiff, getTimeDiff } from '../utils/timeUtils';

interface TimeStore {
  displayTime: Date | null;
  baseServerTime: Date | null;
  baseLocalTime: number | null;
  statusInfo: {
    temp: number | null;
    windSpeed: number | null;
    windDirection: string | null;
    weather: string | null;
  } | null;
  fetchServerTime: () => Promise<void>;
  tick: () => void;
  getDiffFromNow: (target: Date) => string | null;
}

export const useTimeStore = create<TimeStore>((set, get) => ({
  displayTime: null,
  baseServerTime: null,
  baseLocalTime: null,
  statusInfo: null,

  //api호출로 시간 초기화
  fetchServerTime: async () => {
    try {
      console.log('⏱️[TimeStore] 서버 시간 요청 중...');
      const data = await getStatusInfo();
      console.log('⏱️[TimeStore] 서버 응답 성공:', data);

      const prevStatus = get().statusInfo;

      set({
        baseServerTime: new Date(data.serverTime),
        baseLocalTime: Date.now(),
        // 신규 데이터가 null인 경우 기존 데이터를 캐싱하여 사용 (폴백 로직)
        statusInfo: {
          temp: data.temp ?? prevStatus?.temp ?? null,
          windSpeed: data.windSpeed ?? prevStatus?.windSpeed ?? null,
          windDirection: data.windDirection ?? prevStatus?.windDirection ?? null,
          weather: data.weather ?? prevStatus?.weather ?? null,
        },
      });
    } catch (error) {
      console.error('⏱️[TimeStore] 서버 시간 요청 실패:', error);
    }
  },

  //흐른 시간 보여줌
  tick: () => {
    const { baseServerTime, baseLocalTime } = get();
    if (!baseServerTime || !baseLocalTime) return;
    const elapsed = Date.now() - baseLocalTime; //api호출 후 흐른 시간 계산
    set({ displayTime: new Date(baseServerTime.getTime() + elapsed) });
  },

  //시간 차이 보여줌
  getDiffFromNow: (target: Date) => {
    const { displayTime } = get();
    if (!displayTime) return null;
    const diff = getTimeDiff(target, displayTime);
    return formatTimeDiff(diff);
  },
}));
