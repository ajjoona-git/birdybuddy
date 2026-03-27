import { useEffect, useState } from 'react';
import { getRadarHeatmap } from '../api/radarService';
import type { RadarHeatmapData } from '../types/radar';

export type HeatmapPeriod = 'DAY' | 'MONTH' | 'YEAR';
export type HeatmapHeight = 1000 | 3000 | 5000;

export const useHeatmap = () => {
  const [heatmapData, setHeatmapData] = useState<RadarHeatmapData[]>([]);
  const [period, setPeriod] = useState<HeatmapPeriod>('DAY');
  const [height, setHeight] = useState<HeatmapHeight>(1000);

  useEffect(() => {
    console.log('[Heatmap] 요청 파라미터:', { period, height });
    getRadarHeatmap(period, height)
      .then((data) => {
        console.log('[Heatmap] API 응답 전체:', data);
        if (data && data.birds) {
          console.log('[Heatmap] birds 데이터 개수:', data.birds.length);
          console.log('[Heatmap] birds 첫 10개:', data.birds.slice(0, 10));
          setHeatmapData(data.birds);
        } else {
          console.warn('[Heatmap] birds 데이터 없음. data:', data);
        }
      })
      .catch((error) => {
        console.error('Failed to fetch heatmap data:', error);
        setHeatmapData([]);
      });
  }, [period, height]);

  const periodSelect = (periodId: string) => {
    setPeriod(periodId as HeatmapPeriod);
  };

  const heightSelect = (heightId: string) => {
    setHeight(Number(heightId) as HeatmapHeight);
  };

  return {
    heatmapData,
    period,
    height,
    periodSelect,
    heightSelect,
  };
};
