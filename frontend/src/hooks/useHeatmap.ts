import { useEffect, useState } from 'react';
import { getRadarHeatmap } from '../api/radarService';
import type { RadarHeatmapData } from '../types/radar';

export type HeatmapPeriod = 'DAY' | 'MONTH' | 'YEAR' | 'HOUR';
export type HeatmapHeight = 1000 | 3000 | 5000;

export const useHeatmap = () => {
  const [heatmapData, setHeatmapData] = useState<RadarHeatmapData[]>([]);
  const [period, setPeriod] = useState<HeatmapPeriod>('DAY');
  const [height, setHeight] = useState<HeatmapHeight>(1000);

  useEffect(() => {
    getRadarHeatmap(period, height)
      .then((data) => {
        if (data && data.birds) {
          setHeatmapData(data.birds);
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
