import type { Cctv, CctvLogResponse, CctvReport } from "./cctv";
import type { RadarBirdData } from "./radar";
import type { StatusResponse } from "./status";

export const dummyCctvReport: CctvReport[] = [
      { cctvId: 1, ingestCount: 10, totalCount: 30, offsetX: 0, offsetY: 0 },
      { cctvId: 2, ingestCount: 1, totalCount: 45, offsetX: 0, offsetY: 0 },
      { cctvId: 3, ingestCount: 12, totalCount: 35, offsetX: 0, offsetY: 0 },
      { cctvId: 4, ingestCount: 5, totalCount: 20, offsetX: 0, offsetY: 0 },
    ];


export const dummyStatus: StatusResponse = {
  serverTime: "2026-03-20T14:30:00",
  temp: 22.5,
  wind: 3.2,
  weather: "맑음",
};

export const dummyCctvList: Cctv[] = [
  {
    cctvId: 1,
    mapX: 0.22,
    mapY: 0.6,
    headingDeg: 330,
    fovDeg: 90,
    ingestCount: 5,
    totalCount: 45,
  },
  {
    cctvId: 2,
    mapX: 0.51,
    mapY: 0.25,
    headingDeg: 300,
    fovDeg: 90,
    ingestCount: 12,
    totalCount: 45,
  },
  {
    cctvId: 3,
    mapX: 0.55,
    mapY: 0.39,
    headingDeg: 160,
    fovDeg: 90,
    ingestCount: 8,
    totalCount: 45,
  },
  {
    cctvId: 4,
    mapX: 0.35,
    mapY: 0.63,
    headingDeg: 140,
    fovDeg: 90,
    ingestCount: 15,
    totalCount: 45,
  },
];


export const dummyBirds: RadarBirdData[] = [
    { birdId: 1, x: -0.5, y: 0.5, z: 100 }, 
    { birdId: 2, x: -0.3, y: 0.7, z: 5000 }, 
    { birdId: 3, x: 0.4, y: -0.4, z: 202 }, 
    { birdId: 4, x: 0.2, y: -0.8, z: 1547 }, 
    { birdId: 5, x: 0, y: 0, z: 2984 }, 
    { birdId: 6, x: 0.8, y: 0.3, z: 1526 },
    { birdId: 7, x: 0.6, y: -0.2, z: 1338 },
    { birdId: 8, x: -0.7, y: 0.4, z: 786 },
    { birdId: 9, x: 0.9, y: -0.1, z: 4999 },
    { birdId: 10, x: 0.1, y: 0.9, z: 3060 },
    { birdId: 11, x: 0.2, y: -0.6, z: 3175 },
    { birdId: 12, x: 0.3, y: -0.4, z: 2214 },
    { birdId: 13, x: -0.5, y: 0.2, z: 83 },
    { birdId: 14, x: 0.9, y: -0.5, z: 3210 },
    { birdId: 15, x: -0.8, y: 0.8, z: 170 },
    { birdId: 16, x: -0.4, y: 0.1, z: 4465 },
    { birdId: 17, x: -0.1, y: 0.3, z: 1388 },
    { birdId: 18, x: 0.7, y: -0.7, z: 2116 },
    { birdId: 19, x: 0.6, y: -0.9, z: 4021 },
    { birdId: 20, x: -0.2, y: 0.6, z: 19 },
];
export const dummyCctvLogs: CctvLogResponse[] = [
    {
        cameraId: 1,
        ingestId: 1,
        ingestedAt: "2026-03-19T10:00:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 1, bboxX: 100, bboxY: 120, bboxW: 80, bboxH: 90 }
        ]
    },
    {
        cameraId: 1,
        ingestId: 2,
        ingestedAt: "2026-03-19T10:01:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 2, bboxX: 200, bboxY: 150, bboxW: 60, bboxH: 70 },
            { detectionId: 3, bboxX: 400, bboxY: 300, bboxW: 120, bboxH: 140 }
        ]
    },
    {
        cameraId: 1,
        ingestId: 3,
        ingestedAt: "2026-03-19T10:02:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 4, bboxX: 50, bboxY: 80, bboxW: 40, bboxH: 50 },
            { detectionId: 5, bboxX: 600, bboxY: 400, bboxW: 100, bboxH: 110 },
            { detectionId: 6, bboxX: 900, bboxY: 200, bboxW: 70, bboxH: 80 }
        ]
    },
    {
        cameraId: 1,
        ingestId: 4,
        ingestedAt: "2026-03-19T10:03:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 7, bboxX: 300, bboxY: 250, bboxW: 90, bboxH: 100 },
            { detectionId: 8, bboxX: 700, bboxY: 100, bboxW: 60, bboxH: 70 },
            { detectionId: 9, bboxX: 1000, bboxY: 500, bboxW: 120, bboxH: 130 },
            { detectionId: 10, bboxX: 150, bboxY: 600, bboxW: 50, bboxH: 60 }
        ]
    },
    {
        cameraId: 1,
        ingestId: 5,
        ingestedAt: "2026-03-19T10:04:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 11, bboxX: 100, bboxY: 100, bboxW: 50, bboxH: 60 },
            { detectionId: 12, bboxX: 200, bboxY: 200, bboxW: 60, bboxH: 70 },
            { detectionId: 13, bboxX: 300, bboxY: 300, bboxW: 70, bboxH: 80 },
            { detectionId: 14, bboxX: 400, bboxY: 400, bboxW: 80, bboxH: 90 },
            { detectionId: 15, bboxX: 500, bboxY: 500, bboxW: 90, bboxH: 100 }
        ]
    },

    // cameraId: 2
    {
        cameraId: 2,
        ingestId: 6,
        ingestedAt: "2026-03-19T10:05:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 16, bboxX: 120, bboxY: 140, bboxW: 80, bboxH: 90 }
        ]
    },
    {
        cameraId: 2,
        ingestId: 7,
        ingestedAt: "2026-03-19T10:06:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 17, bboxX: 220, bboxY: 160, bboxW: 60, bboxH: 70 },
            { detectionId: 18, bboxX: 420, bboxY: 320, bboxW: 120, bboxH: 140 }
        ]
    },
    {
        cameraId: 2,
        ingestId: 8,
        ingestedAt: "2026-03-19T10:07:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 19, bboxX: 60, bboxY: 90, bboxW: 40, bboxH: 50 },
            { detectionId: 20, bboxX: 620, bboxY: 420, bboxW: 100, bboxH: 110 },
            { detectionId: 21, bboxX: 920, bboxY: 220, bboxW: 70, bboxH: 80 }
        ]
    },
    {
        cameraId: 2,
        ingestId: 9,
        ingestedAt: "2026-03-19T10:08:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 22, bboxX: 320, bboxY: 270, bboxW: 90, bboxH: 100 },
            { detectionId: 23, bboxX: 720, bboxY: 120, bboxW: 60, bboxH: 70 },
            { detectionId: 24, bboxX: 1020, bboxY: 520, bboxW: 120, bboxH: 130 },
            { detectionId: 25, bboxX: 170, bboxY: 620, bboxW: 50, bboxH: 60 }
        ]
    },
    {
        cameraId: 2,
        ingestId: 10,
        ingestedAt: "2026-03-19T10:09:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 26, bboxX: 150, bboxY: 150, bboxW: 50, bboxH: 60 },
            { detectionId: 27, bboxX: 250, bboxY: 250, bboxW: 60, bboxH: 70 },
            { detectionId: 28, bboxX: 350, bboxY: 350, bboxW: 70, bboxH: 80 },
            { detectionId: 29, bboxX: 450, bboxY: 450, bboxW: 80, bboxH: 90 },
            { detectionId: 30, bboxX: 550, bboxY: 550, bboxW: 90, bboxH: 100 }
        ]
    },

    // cameraId: 3
    {
        cameraId: 3,
        ingestId: 11,
        ingestedAt: "2026-03-19T10:10:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 31, bboxX: 130, bboxY: 140, bboxW: 80, bboxH: 90 }
        ]
    },
    {
        cameraId: 3,
        ingestId: 12,
        ingestedAt: "2026-03-19T10:11:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 32, bboxX: 230, bboxY: 160, bboxW: 60, bboxH: 70 },
            { detectionId: 33, bboxX: 430, bboxY: 320, bboxW: 120, bboxH: 140 }
        ]
    },
    {
        cameraId: 3,
        ingestId: 13,
        ingestedAt: "2026-03-19T10:12:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 34, bboxX: 70, bboxY: 90, bboxW: 40, bboxH: 50 },
            { detectionId: 35, bboxX: 630, bboxY: 420, bboxW: 100, bboxH: 110 },
            { detectionId: 36, bboxX: 930, bboxY: 220, bboxW: 70, bboxH: 80 }
        ]
    },
    {
        cameraId: 3,
        ingestId: 14,
        ingestedAt: "2026-03-19T10:13:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 37, bboxX: 330, bboxY: 270, bboxW: 90, bboxH: 100 },
            { detectionId: 38, bboxX: 730, bboxY: 120, bboxW: 60, bboxH: 70 },
            { detectionId: 39, bboxX: 1030, bboxY: 520, bboxW: 120, bboxH: 130 },
            { detectionId: 40, bboxX: 180, bboxY: 620, bboxW: 50, bboxH: 60 }
        ]
    },
    {
        cameraId: 3,
        ingestId: 15,
        ingestedAt: "2026-03-19T10:14:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 41, bboxX: 160, bboxY: 150, bboxW: 50, bboxH: 60 },
            { detectionId: 42, bboxX: 260, bboxY: 250, bboxW: 60, bboxH: 70 },
            { detectionId: 43, bboxX: 360, bboxY: 350, bboxW: 70, bboxH: 80 },
            { detectionId: 44, bboxX: 460, bboxY: 450, bboxW: 80, bboxH: 90 },
            { detectionId: 45, bboxX: 560, bboxY: 550, bboxW: 90, bboxH: 100 }
        ]
    },

    // cameraId: 4
    {
        cameraId: 4,
        ingestId: 16,
        ingestedAt: "2026-03-19T10:15:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 46, bboxX: 140, bboxY: 140, bboxW: 80, bboxH: 90 }
        ]
    },
    {
        cameraId: 4,
        ingestId: 17,
        ingestedAt: "2026-03-19T10:16:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 47, bboxX: 240, bboxY: 160, bboxW: 60, bboxH: 70 },
            { detectionId: 48, bboxX: 440, bboxY: 320, bboxW: 120, bboxH: 140 }
        ]
    },
    {
        cameraId: 4,
        ingestId: 18,
        ingestedAt: "2026-03-19T10:17:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 49, bboxX: 80, bboxY: 90, bboxW: 40, bboxH: 50 },
            { detectionId: 50, bboxX: 640, bboxY: 420, bboxW: 100, bboxH: 110 },
            { detectionId: 51, bboxX: 940, bboxY: 220, bboxW: 70, bboxH: 80 }
        ]
    },
    {
        cameraId: 4,
        ingestId: 19,
        ingestedAt: "2026-03-19T10:18:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 52, bboxX: 340, bboxY: 270, bboxW: 90, bboxH: 100 },
            { detectionId: 53, bboxX: 740, bboxY: 120, bboxW: 60, bboxH: 70 },
            { detectionId: 54, bboxX: 1040, bboxY: 520, bboxW: 120, bboxH: 130 },
            { detectionId: 55, bboxX: 190, bboxY: 620, bboxW: 50, bboxH: 60 }
        ]
    },
    {
        cameraId: 4,
        ingestId: 20,
        ingestedAt: "2026-03-19T10:19:00",
        s3Path: "https://picsum.photos/1280/720",
        frameWidth: 1280,
        frameHeight: 720,
        detections: [
            { detectionId: 56, bboxX: 170, bboxY: 150, bboxW: 50, bboxH: 60 },
            { detectionId: 57, bboxX: 270, bboxY: 250, bboxW: 60, bboxH: 70 },
            { detectionId: 58, bboxX: 370, bboxY: 350, bboxW: 70, bboxH: 80 },
            { detectionId: 59, bboxX: 470, bboxY: 450, bboxW: 80, bboxH: 90 },
            { detectionId: 60, bboxX: 570, bboxY: 550, bboxW: 90, bboxH: 100 }
        ]
    }
];