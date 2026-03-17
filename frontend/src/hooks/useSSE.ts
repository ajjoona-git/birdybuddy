import { useEffect } from 'react';
import { useBirdStore } from '../store/useBirdStore';
import type { RadarBirdResponse } from '../types/radar';

export function useSSE(endpoint: string) {
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    const eventSource = new EventSource(endpoint);

    // ✅ named event 수신
    eventSource.addEventListener('radar-update', (event) => {
      const data: RadarBirdResponse = JSON.parse(event.data);
      setBirds(data.birds);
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
