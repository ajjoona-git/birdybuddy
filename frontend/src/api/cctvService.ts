import type {
  CctvLogResponse,
  CctvMapResponse,
  CctvReport,
  CctvWebRtcResponse,
} from '../types/cctv';
import type { GraphResponse } from '../types/graph';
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
    '/api/cctv/short/logs',
    {
      params: { cctvId, limit },
    },
  );
  return resp.data;
};

// 실시간 페이지 - cctv WebRTC stream 정보 가져오기
export const getCctvStream = async (
  cctvId: number | string,
): Promise<CctvWebRtcResponse> => {
  const resp = await axiosInstance.get<CctvWebRtcResponse>('/api/cctv/webrtc', {
    params: { cctvId },
  });
  return resp.data;
};

// 장기 페이지 - cctv 그래프
export const getCctvTrends = async (
  period: 'YEAR' | 'MONTH' | 'DAY' | 'HOUR' = 'DAY',
): Promise<GraphResponse> => {
  const resp = await axiosInstance.get<GraphResponse>('/api/cctv/long/trends', {
    params: { period },
  });
  return resp.data;
};

// 장기 페이지 - cctv보고서
export const getCctvReport = async (): Promise<CctvReport[]> => {
  const resp = await axiosInstance.get<CctvReport[]>('/api/cctv/long/angle');
  return resp.data;
};
