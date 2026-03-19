import type {
  CctvLogResponse,
  CctvMapResponse,
  CctvReportResponse,
} from '../types/cctv';
import { axiosInstance } from './axiosInstance';

// 실시간 페이지 - cctv위치정보
export const getCctvMap = async (): Promise<CctvMapResponse> => {
  const resp = await axiosInstance.get<CctvMapResponse>('/api/cctv/short/map');
  return resp.data;
};

// 실시간 페이지 - cctv로그 가져오기
export const getCctvLogs = async (
  cctvId: number | string,
  limit: number,
): Promise<CctvLogResponse> => {
  const resp = await axiosInstance.get<CctvLogResponse>(
    `/api/cctv/short/logs`,
    {
      params: { cctvId, limit },
    },
  );
  return resp.data;
};

// 장기 페이지 - cctv 그래프
export const getCctvTrends = async (
  period: string = 'DAY',
): Promise<CctvReportResponse> => {
  const resp = await axiosInstance.get<CctvReportResponse>(
    '/api/cctv/long/trends',
    {
      params: { period },
    },
  );
  return resp.data;
};

// 장기 페이지 - cctv보고서
export const getCctvReport = async (): Promise<CctvReportResponse> => {
  const resp = await axiosInstance.get<CctvReportResponse>(
    '/api/cctv/long/angle',
  );
  return resp.data;
};
