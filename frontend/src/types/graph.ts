export interface GraphData {
  label: string;
  count: number;
}

export interface GraphDataResponse {
  period: "DAY" | "WEEK" | "MONTH"; 
  data: GraphData[];
}