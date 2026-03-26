// api/axiosInstance.ts
import axios from 'axios';
import type { APIResponse } from '../types/api';

export const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 5000,
  headers: { 'Content-Type': 'application/json' },
});

// 인터셉터로 apiResponse 선처리
axiosInstance.interceptors.response.use(
  (response) => {
    const apiResponse: APIResponse<unknown> = response.data;

    if (!apiResponse.success) {
      console.log(
        `🅰️[API Response] ${response.status} | ${response.config.url} | success: false (${apiResponse.message})`,
      );
      return Promise.reject(new Error(apiResponse.message));
    }
    console.log(`🅰️[API Response] ${response.status} | ${response.config.url}`);
    response.data = apiResponse.data;
    return response;
  },
  (error) => {
    console.error('🅰️[API 오류]:', error.response?.status, error.message);
    return Promise.reject(error);
  },
);

//디버깅용 요청 인터셉터
axiosInstance.interceptors.request.use(
  (config) => {
    const fullUrl = `${config.baseURL || ''}${config.url || ''}`;
    const params = config.params
      ? `?${new URLSearchParams(config.params).toString()}`
      : '';
    console.log(`🅰️[API Request] ${config.method?.toUpperCase()} | ${fullUrl}${params}`);
    return config;
  },
  (error) => {
    console.error('🅰️[Request Error]', error);
    return Promise.reject(error);
  },
);
