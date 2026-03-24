import { useEffect } from 'react';
import { useBirdStore } from '../store/radarStore';
import { useAlertStore } from '../store/alertStore';
import type { RadarBirdResponse } from '../types/radar';
import type { CctvLogResponse } from '../types/cctv';

export function useSSE(endpoint: string) {
  const setBirds = useBirdStore((state) => state.setBirds);
  const showAlert = useAlertStore((state) => state.showAlert);

  useEffect(() => {
    const eventSource = new EventSource(endpoint);
    console.log('[SSE] 연결 시작:', endpoint);

    eventSource.addEventListener('radar-update', (event) => {
      const data: RadarBirdResponse = JSON.parse(event.data);
      setBirds(data.birds);
    });

    eventSource.addEventListener('cctv-alert', (event) => {
      const data: CctvLogResponse = JSON.parse(event.data);
      console.log('cctv-alert 수신:', data);
      showAlert(data.cameraId);
    });

    eventSource.onerror = (error) => {
      console.error('SSE 오류:', error);
      eventSource.close();
    };

    // 개발 편의를 위한 임시 테스트 함수 (dev only)
    if (import.meta.env.MODE === 'development') {
      // @ts-ignore
      window.triggerCctvAlert = (cameraId: number) => {
        showAlert(cameraId);
        console.log('[DEV] triggerCctvAlert 호출:', cameraId);
      };
    }

    return () => {
      console.log('[SSE] 연결 종료:', endpoint);
      eventSource.close();
    };
  }, [endpoint, setBirds, showAlert]);
}
