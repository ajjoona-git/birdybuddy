// 장기 페이지 보고서용
export interface CctvReport {
  cctvId: number;
  ingestCount: number;
  totalCount: number;
  offsetX: number;
  offsetY: number;
  direction?: string;
}

//------------------------------------------
// 실시간 페이지 지도 시각화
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

//------------------------------------------
// 실시간 페이지 로그용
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

export interface CctvWebRtcResponse {
  cctvId: number;
  cameraName: string | null;
  streamPath: string;
  sourceStreamUrl: string | null;
  whepUrl: string;
}
