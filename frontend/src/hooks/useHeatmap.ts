import { useEffect, useState } from 'react';
import { getRadarHeatmap } from '../api/radarService';
import type { RadarHeatmapData } from '../types/radar';

export const useHeatmap = () => {
  const [heatmapData, setHeatmapData] = useState<RadarHeatmapData[]>([]);
  const [period, setPeriod] = useState<string>('DAY');
  const [height, setHeight] = useState<number>(1000);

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
    setPeriod(periodId);
  };

  const heightSelect = (heightId: string) => {
    setHeight(parseInt(heightId));
  };

  return {
    heatmapData,
    period,
    height,
    periodSelect,
    heightSelect,
  };
};
