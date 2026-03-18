import { create } from 'zustand';
import type { CctvLogResponse } from '../types/cctv';

const MAX_LOGS = 5; //이걸 런타임에서 정할 수 없을까?
interface CctvLogStore {
  logs: Record<
    number,
    {
      data: CctvLogResponse[];
      isInitialized: boolean;
      lastReceivedAt: string;
    }
  >;
  isInitialized: (cctvId: number) => boolean;
  setLogs: (cctvId: number, data: CctvLogResponse[]) => void;
  addLog: (cctvId: number, newLog: CctvLogResponse) => void;
}

export const useCctvLogStore = create<CctvLogStore>((set, get) => ({
  logs: {},

  // 초기화 여부 확인
  isInitialized: (cctvId) => {
    return get().logs[cctvId]?.isInitialized ?? false;
  },

  // 로그 N개 세팅
  setLogs: (cctvId, data) => {
    set((state) => ({
      logs: {
        ...state.logs,
        [cctvId]: {
          data,
          isInitialized: true,
          lastReceivedAt: new Date().toISOString(),
        },
      },
    }));
  },

  // sse로 전달된 로그 추가
  addLog: (cctvId, newLog) => {
    set((state) => {
      const prev = state.logs[cctvId]?.data ?? [];
      return {
        logs: {
          ...state.logs,
          [cctvId]: {
            ...state.logs[cctvId],
            data: [newLog, ...prev].slice(0, MAX_LOGS),
            lastReceivedAt: new Date().toISOString(),
          },
        },
      };
    });
  },
}));
