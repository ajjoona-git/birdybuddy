import { useEffect, useState } from 'react';
import { useBirdStore } from '../store/radarStore';
import { useAlertStore } from '../store/alertStore';
import { sseService } from '../api/sseService';
import type { RadarBirdResponse } from '../types/radar';
import type { CctvLogResponse } from '../types/cctv';

export function useSSE() {
  const setBirds = useBirdStore((state) => state.setBirds);
  const showAlert = useAlertStore((state) => state.showAlert);
  const [isConnected, setIsConnected] = useState(false);

  useEffect(() => {
    sseService.connect({
      onRadarUpdate: (data: RadarBirdResponse) => {
        setBirds(data.birds);
      },
      onCctvAlert: (data: CctvLogResponse) => {
        console.log('cctv-alert 수신:', data);
        showAlert(data.cameraId);
      },
      onOpen: () => {
        setIsConnected(true); // 실제 연결 성공 시점에 true
      },
      onError: (error: Event) => {
        console.error('SSE 오류:', error);
        setIsConnected(false); // 오류 시 false, 재연결은 서비스가 담당
      },
    });

    if (import.meta.env.MODE === 'development') {
      (
        window as Window & { triggerCctvAlert?: (cameraId: number) => void }
      ).triggerCctvAlert = (cameraId: number) => {
        showAlert(cameraId);
        console.log('[DEV] triggerCctvAlert 호출:', cameraId);
      };
    }

    return () => {
      sseService.disconnect();
      setIsConnected(false);
    };
  }, [setBirds, showAlert]);

  return { isConnected };
}
