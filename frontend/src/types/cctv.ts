export interface CctvReport {
  cctvId: number;
  ingestCount: number;
  totalCount: number;
}

export interface CctvReportResponse {
  period: 'DAY' | 'WEEK' | 'MONTH' | 'YEAR';
  report: CctvReport[];
}

export interface Cctv {
  cctvId: number;
  mapX: number;
  mapY: number;
  headingDeg: number;
  fovDeg: number;
  ingestCount: number;
  totalCount: number;
}

export interface CctvMapResponse {
  airportId: number;
  cctvList: Cctv[];
}

export interface Detection {
  detectionId: number;
  bboxX: number;
  bboxY: number;
  bboxW: number;
  bboxH: number;
}

export interface CctvLogResponse {
  cameraId: number;
  ingestId: number;
  ingestedAt: string;
  s3Path: string;
  frameWidth: number;
  frameHeight: number;
  detections: Detection[];
}
