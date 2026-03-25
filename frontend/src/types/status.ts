export interface StatusResponse {
  serverTime: string;
  temp: number | null;
  wind: number | null;
  weather: string | null;
}
