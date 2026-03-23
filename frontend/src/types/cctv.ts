// 장기 페이지 보고서용
export interface CctvReport {
  cctvId: number;
  ingestCount: number;
  totalCount: number;
  offsetX: number;
  offsetY: number;
  direction?: string;
}

// 혹시 모르니까 남겨는 둘게용
// export interface CctvReportResponse {
//   report: CctvReport[];
// }


//-------------------------------------------
// 장기 페이지 그래프용
export interface CctvGraphData {
  key: string;
  label: string;
  count: number;
}

export interface CctvGraphResponse {
  sensortype: "cctv";
  granularity: "day" | "week" | "month" | "year";
  fixedSize: number;
  range: {
    from: string;
    to: string;
  };
  data: CctvGraphData[]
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
