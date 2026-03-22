import { useEffect, useState } from 'react';
import { getRadarHeatmap } from '../api/radarService';

export const useHeatmap = () => {
  const [period, setPeriod] = useState<string>('DAY');
  const [height, setHeight] = useState<number>(1000);

  useEffect(() => {
    getRadarHeatmap(period, height)
      .then((data) => {
        console.log('Heatmap data:', data);
      })
      .catch((error) => {
        console.error('Failed to fetch heatmap data:', error);
      });
  }, [period, height]);

  const periodSelect = (periodId: string) => {
    setPeriod(periodId);
  };

  const heightSelect = (heightId: string) => {
    setHeight(parseInt(heightId));
  };

  return {
    period,
    height,
    periodSelect,
    heightSelect,
  };
};
