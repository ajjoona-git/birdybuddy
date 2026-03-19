import { axiosInstance } from './axiosInstance';

// 장기페이지 - 레이더 그래프
export const getRadarTrends = (period: string = 'DAY') => {
  return axiosInstance.get('/api/radar/long/trends', {
    params: { period },
  });
};

// 장기 페이지 - 히트맵
export const getRadarHeatmap = (period: string, height: number) => {
  return axiosInstance.get('/api/radar/long/heatmap', {
    params: { period, height },
  });
};
