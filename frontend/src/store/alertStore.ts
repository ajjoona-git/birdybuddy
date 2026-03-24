import { create } from 'zustand';

interface AlertState {
  isVisible: boolean;
  cameraId: number | null;
  message: string;
  flashUntil: Record<number, number>;
  showAlert: (cameraId: number) => void;
  startFlash: (cameraId: number) => void;
  stopFlash: (cameraId: number) => void;
  isFlashing: (cameraId: number) => boolean;
}

const FLASH_DURATION_MS = 5 * 60 * 1000; // 5분

export const useAlertStore = create<AlertState>((set, get) => ({
  isVisible: false,
  cameraId: null,
  message: '',
  flashUntil: {},

  showAlert: (cameraId: number) => {
    set({
      isVisible: true,
      cameraId,
      message: `${cameraId} 번 카메라 조류 탐지`,
    });

    setTimeout(() => {
      set({
        isVisible: false,
        cameraId: null,
        message: '',
      });
    }, 5000);

    get().startFlash(cameraId);
  },

  startFlash: (cameraId: number) => {
    const nextEnd = Date.now() + FLASH_DURATION_MS;
    set((state) => ({
      flashUntil: {
        ...state.flashUntil,
        [cameraId]: nextEnd,
      },
    }));
  },

  stopFlash: (cameraId: number) => {
    set((state) => {
      const next = { ...state.flashUntil };
      delete next[cameraId];
      return { flashUntil: next };
    });
  },

  isFlashing: (cameraId: number) => {
    const end = get().flashUntil[cameraId];
    return !!end && Date.now() < end;
  },
}));
