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
      return Promise.reject(new Error(apiResponse.message));
    }

    response.data = apiResponse.data;
    return response;
  },
  (error) => {
    console.error('API 오류:', error.response?.status, error.message);
    return Promise.reject(error);
  },
);
