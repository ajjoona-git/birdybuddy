export interface MergedGraphData {
  key: string;
  label: string;
  radar?: number;
  cctv?: number;
}

export interface GraphData {
  key: string;
  label: string;
  count: number;
}

export interface GraphResponse {
  sensortype: 'CCTV' | 'RADAR';
  granularity: 'DAY' | 'WEEK' | 'MONTH' | 'YEAR';
  fixedSize: number;
  range: {
    from: string;
    to: string;
  };
  data: GraphData[];
}
