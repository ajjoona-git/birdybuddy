const ALTITUDE_RANGES = [
  { max: 1000, color: '#f87171', label:"1~1000m" }, //빨강
  { max: 2000, color: '#fbbf24', label:"1001~2000m" }, //주황
  { max: 3000, color: '#22d3ee', label:"2001~3000m" }, //파랑
  { max: 4000, color: '#C084FC', label:"3001~4000m" }, //보라
  { max: 5000, color: '#FB7185', label:"4001~5000m" }, //분홍 - 너무 구분 안되는데....
] as const;

export const getAltitudeColor = (altitude: number): string => { 
    return ALTITUDE_RANGES.find(({ max }) => altitude <= max)?.color ?? '#e879f9'; //혹시 이상한 값 오면 기본값으로 처리..?
}