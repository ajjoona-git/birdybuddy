import { create } from 'zustand';
import type { RadarBirdData } from '../types/radar';

interface BirdState {
  birds: RadarBirdData[];
  setBirds: (newBirds: RadarBirdData[]) => void;
}

export const useBirdStore = create<BirdState>((set) => ({
  birds: [],
  setBirds: (newBirds) => set({ birds: newBirds }),
}));
