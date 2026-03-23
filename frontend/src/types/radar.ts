export interface RadarBirdResponse {
  radarId: number;
  birds: RadarBirdData[];
}

export interface RadarBirdData {
  birdId: number;
  x: number;
  y: number;
  z: number;
}

export interface RadarHeatmapData {
  x: number;
  y: number;
  count: number;
}

export interface RadarHeatmapResponse {
  period: 'DAY' | 'WEEK' | 'MONTH' | 'YEAR';
  height: 1000 | 3000 | 5000;
  birds: RadarHeatmapData[];
}
