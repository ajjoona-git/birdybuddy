import type { StatusResponse } from '../types/status';
import { axiosInstance } from './axiosInstance';

// 오로지 날씨만을 위한 파일
export const getStatusInfo = async (): Promise<StatusResponse> => {
  const resp = await axiosInstance.get<StatusResponse>('/api/short/status');
  const data = resp.data;
  return {
    serverTime: data.serverTime ?? '', //server가 null이 아닌 이유: 전역에서 사용되는 핵심 기능이라 없으면 안됨. -> 못받으면 터트려야 함
    temp: data.temp ?? null,
    windSpeed: data.windSpeed ?? null,
    windDirection: data.windDirection ?? null,
    weather: data.weather ?? null,
  };
};
