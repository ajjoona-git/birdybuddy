export interface CctvReport {
  cctvId: number;
  ingestCount: number;
  totalCount: number;
}

export interface CctvReportResponse {
  period: "DAY" | "WEEK" | "MONTH" | "YEAR"; 
  report: CctvReport[]; 
}