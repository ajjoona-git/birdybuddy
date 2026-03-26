import { useEffect } from 'react';
import { useCctvLogStore } from '../store/cctvStore';
import { getCctvLogs } from '../api/cctvService';

// CCTV 로그데이터용 API호출 및 데이터 저장을 합니다.
const MAX_LOGS = 5;
export const useCctvLogs = (cctvId: number) => {
  const logs = useCctvLogStore((state) => state.logs[cctvId]?.data ?? []);
  const setLogs = useCctvLogStore((state) => state.setLogs);
  const isInitialized = useCctvLogStore((state) => state.isInitialized);

  useEffect(() => {
    // 이미 초기화된 경우 스킵
    if (isInitialized(cctvId)) return;

    getCctvLogs(cctvId, MAX_LOGS)
      .then((resp) => setLogs(cctvId, [resp]))
      .catch((err) => console.error('CCTV 로그 fetch 실패:', err));
  }, [cctvId]);

  return logs;
};
