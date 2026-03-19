import { useEffect } from 'react';
import { useBirdStore } from '../store/radarStore';
import type { RadarBirdResponse } from '../types/radar';
import type { CctvLogResponse } from '../types/cctv';

export function useSSE(endpoint: string) {
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    const eventSource = new EventSource(endpoint);

    eventSource.addEventListener('radar-update', (event) => {
      const data: RadarBirdResponse = JSON.parse(event.data);
      setBirds(data.birds);
    });

    eventSource.addEventListener('cctv-alert', (event) => {
      const data: CctvLogResponse = JSON.parse(event.data);
      console.log('cctv-alert 수신:', data);
      // setCctvAlert(data);
    });

    eventSource.onerror = (error) => {
      console.error('SSE Connection Error:', error);
      eventSource.close();
    };

    return () => {
      eventSource.close();
    };
  }, [endpoint, setBirds]);
}
