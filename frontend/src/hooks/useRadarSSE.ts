import { useEffect } from 'react';
import { useBirdStore } from '../store/useBirdStore';
import type { RadarBirdResponse } from '../types/radar';

export function useRadarSSE(endpoint: string) {
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    const eventSource = new EventSource(endpoint);

    eventSource.onmessage = (event) => {
      const data: RadarBirdResponse = JSON.parse(event.data);
      setBirds(data.birds);
    };

    eventSource.onerror = (error) => {
      console.error("SSE Connection Error:", error);
      eventSource.close();
    };

    return () => {
      eventSource.close();
    };
  }, [endpoint, setBirds]);
}