import { create } from 'zustand';
import type { RadarBirdData } from '../types/radar';

interface BirdState {
  birds: RadarBirdData[];
  setBirds: (newBirds: RadarBirdData[]) => void;
}

export const useBirdStore = create<BirdState>((set) => ({
  birds: [],
  setBirds: (newBirds) => {
    const validBirds = newBirds.filter(
      (bird) =>
        typeof bird.birdId === 'number' &&
        typeof bird.x === 'number' &&
        typeof bird.y === 'number' &&
        typeof bird.z === 'number',
    );

    if (validBirds.length !== newBirds.length) {
      console.warn(
        '[RadarStore] 일부 bird데이터 형식 오류, 유효한 데이터만 반영',
      );
    }

    set({ birds: validBirds });
  },
}));
