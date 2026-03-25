import { create } from 'zustand';
import { getCctvMap } from '../api/cctvService';
import type { Cctv } from '../types/cctv';

interface CctvMapStore {
  cctvList: Cctv[];
  isLoading: boolean;
  error: string | null;
  isInitialized: boolean;
  fetchCctvMap: () => Promise<void>;
}

export const useCctvMapStore = create<CctvMapStore>((set) => ({
  cctvList: [],
  isLoading: false,
  error: null,
  isInitialized: false,

  fetchCctvMap: async () => {
    set({ isLoading: true, error: null });
    try {
      const data = await getCctvMap();
      set({
        cctvList: data.cctvList,
        isInitialized: true,
        isLoading: false,
      });
      console.log('[CctvMapStore] CCTV 맵 데이터 로드 성공');
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Unknown error';
      set({
        error: message,
        isLoading: false,
      });
      console.error('[CctvMapStore] CCTV 맵 데이터 로드 실패:', message);
    }
  },
}));
