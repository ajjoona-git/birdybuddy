import { axiosInstance } from './axiosInstance';

// 오로지 날씨만을 위한 파일
export const getStatusInfo = () => {
  return axiosInstance.get('/api/status');
};
