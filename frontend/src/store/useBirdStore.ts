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

const dummyBirds = [
  { birdId: 1, x: 0.5, y: 0.5, z: 10 }, // 1사분면
  { birdId: 2, x: -0.3, y: 0.7, z: 5 }, // 2사분면
  { birdId: 3, x: -0.4, y: -0.4, z: 20 }, // 3사분면
  { birdId: 4, x: 0.2, y: -0.8, z: 15 }, // 4사분면
  { birdId: 5, x: 0, y: 0, z: 2 }, // 중심 근처
];
