export interface StatusResponse {
  serverTime: string;
  temp: number | null;
  windSpeed: number | null;
  windDirection: string | null;
  weather: string | null;
}
