import type { StatusResponse } from '../types/status';
import { axiosInstance } from './axiosInstance';

// 오로지 날씨만을 위한 파일
export const getStatusInfo = async (): Promise<StatusResponse> => {
  const resp = await axiosInstance.get<StatusResponse>('/api/status');
  return resp.data;
};
