import type { GraphResponse } from '../types/graph';
import type { RadarHeatmapResponse } from '../types/radar';
import { axiosInstance } from './axiosInstance';

// 장기페이지 - 레이더 그래프
export const getRadarTrends = async (
  period: 'YEAR' | 'MONTH' | 'DAY' | 'HOUR' = 'DAY',
): Promise<GraphResponse> => {
  const resp = await axiosInstance.get<GraphResponse>(
    '/api/radar/long/trends',
    {
      params: { period },
    },
  );
  return resp.data;
};

// 장기 페이지 - 히트맵
export const getRadarHeatmap = async (
  period: 'YEAR' | 'MONTH' | 'DAY' | 'HOUR' = 'DAY',
  height: 1000 | 3000 | 5000 = 1000,
): Promise<RadarHeatmapResponse> => {
  const resp = await axiosInstance.get<RadarHeatmapResponse>(
    '/api/radar/long/heatmap',
    {
      params: { period, height },
    },
  );
  return resp.data;
};
