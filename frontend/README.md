# Frontend - 허수아비 (Scarecrow)

공항 조류 충돌 방지 모니터링 시스템의 프론트엔드입니다. 실시간 CCTV 및 레이더 탐지 현황을 확인하고, 장기 통계 및 분석 데이터를 시각화합니다.

---

## 화면 구성

| 경로                   | 페이지          | 설명                                    |
| ---------------------- | --------------- | --------------------------------------- |
| `/` 또는 `/short-term` | 실시간 모니터링 | CCTV 피드, 레이더 탐지, 알림 현황       |
| `/long-term`           | 장기 통계 분석  | 탐지 이력, 히트맵, 조류 정보, 통계 차트 |

---

## 주요 기능

### 실시간 모니터링 (Short-term)

- **SSE 연결**: 레이더 탐지 결과 및 CCTV 알림을 실시간으로 수신 (자동 재연결, 최대 3회 재시도)
- **CCTV 피드**: HLS 및 WebRTC 기반 실시간 영상 스트리밍
- **레이더 캔버스**: 조류 탐지 위치를 캔버스에 실시간 렌더링
- **알림 모달**: 탐지 이벤트 발생 시 팝업 알림

### 장기 통계 분석 (Long-term)

- **히트맵**: 조류 출현 위치 분포 시각화
- **탐지 통계 차트**: ECharts/Recharts 기반 시계열 및 집계 차트
- **CCTV 보고서**: 카메라별 탐지 로그 및 이력 조회
- **조류 정보**: 탐지된 조류 종별 정보 표시

### 상태 관리

| 스토어         | 역할                                 |
| -------------- | ------------------------------------ |
| `alertStore`   | 알림 메시지 및 모달 표시 상태        |
| `cctvStore`    | CCTV별 탐지 로그 (카메라당 최대 5건) |
| `cctvMapStore` | CCTV 지도 시각화 상태                |
| `radarStore`   | 레이더 탐지 데이터                   |
| `timeStore`    | 서버 시간 동기화 및 날씨 캐시        |

---

## 기술 스택

| 분류            | 기술                                     |
| --------------- | ---------------------------------------- |
| 프레임워크      | React 19, TypeScript 5                   |
| 빌드 도구       | Vite 7                                   |
| 라우팅          | React Router DOM 7                       |
| 상태 관리       | Zustand 5                                |
| UI 라이브러리   | Material-UI (MUI) 7, Tailwind CSS 4      |
| 데이터 시각화   | ECharts 6, Recharts 3                    |
| HTTP 클라이언트 | Axios 1                                  |
| 실시간 통신     | SSE (Server-Sent Events), HLS.js, WebRTC |
| 컨테이너        | Docker (Multi-stage), Nginx              |

---

## 프로젝트 구조

```
frontend/
├── public/                 # 정적 리소스 (이미지, 영상, 지도 등)
│   ├── birds/              # 조류 이미지
│   ├── maps/               # 지도 에셋
│   └── video/              # 영상 에셋
├── src/
│   ├── api/                # API 서비스 레이어
│   │   ├── axiosInstance.ts    # Axios 인스턴스 (인터셉터 포함)
│   │   ├── cctvService.ts      # CCTV 관련 API
│   │   ├── commonService.ts    # 공통 API (상태, 날씨 등)
│   │   ├── radarService.ts     # 레이더 관련 API
│   │   └── sseService.ts       # SSE 실시간 연결 서비스
│   ├── assets/             # 정적 에셋 (SVG, 상수 데이터)
│   ├── components/
│   │   ├── common/         # 공통 UI 컴포넌트 (Card, Dropdown, Header 등)
│   │   ├── features/
│   │   │   ├── longTerm/   # 장기 분석 관련 컴포넌트
│   │   │   └── shortTerm/  # 실시간 모니터링 관련 컴포넌트
│   │   └── layout/         # 앱 레이아웃 래퍼
│   ├── hooks/              # 커스텀 React 훅
│   ├── pages/              # 페이지 컴포넌트
│   │   ├── ShortTermPage.tsx   # 실시간 모니터링 페이지 (기본)
│   │   └── LongTermPage.tsx    # 장기 통계 분석 페이지
│   ├── store/              # Zustand 전역 상태 스토어
│   ├── types/              # TypeScript 타입 정의
│   ├── utils/              # 유틸리티 함수
│   ├── App.tsx             # 라우터 설정
│   ├── main.tsx            # 앱 엔트리포인트
│   └── index.css           # 전역 스타일
├── .env.example            # 환경 변수 템플릿
├── Dockerfile              # 멀티스테이지 Docker 빌드
├── nginx.conf              # Nginx 리버스 프록시 설정
├── vite.config.ts          # Vite 설정
├── tsconfig.json           # TypeScript 설정
└── package.json
```

---

## 아키텍처

```
┌─────────────────────────────────────────────┐
│                  Browser                    │
│                                             │
│  App.tsx (React Router)                     │
│  ├─ /short-term → ShortTermPage             │
│  └─ /long-term  → LongTermPage             │
│                                             │
│  ┌──────────┐   ┌──────────┐               │
│  │  Pages   │   │  Hooks   │               │
│  │          │──▶│ useSSE   │──▶ sseService  │
│  │          │   │ useTime  │──▶ REST API    │
│  │          │   │ useCctv* │──▶ REST API    │
│  └────┬─────┘   └────┬─────┘               │
│       │              │                      │
│  ┌────▼──────────────▼─────┐               │
│  │     Zustand Stores       │               │
│  │  alert / cctv / radar    │               │
│  │  cctvMap / time          │               │
│  └────────────┬────────────┘               │
│               │                             │
│  ┌────────────▼────────────┐               │
│  │       Components         │               │
│  │  common / features       │               │
│  └─────────────────────────┘               │
└──────────────────┬──────────────────────────┘
                   │ HTTP(Axios) / SSE
         ┌─────────▼──────────┐
         │   Nginx (Docker)    │
         │  /api/* → :8080     │
         └─────────┬──────────┘
                   │
         ┌─────────▼──────────┐
         │   Backend (Spring)  │
         └────────────────────┘
```

**데이터 흐름 요약**

- **REST**: 커스텀 훅이 마운트 시 Axios로 API를 호출 → 응답을 Zustand 스토어에 저장 → 컴포넌트가 스토어를 구독해 렌더링
- **SSE**: `sseService` 싱글톤이 `/api/short/sse` 를 구독 → `radar-update` / `cctv-alert` 이벤트 수신 → 스토어 업데이트 → UI 자동 반영
- **영상**: HLS.js 또는 WebRTC를 통해 직접 스트리밍 서버에 연결

---

## API 연동

### REST API (`axiosInstance`)

모든 REST 요청은 `src/api/axiosInstance.ts`의 Axios 인스턴스를 공유합니다. 요청/응답 인터셉터로 로깅 및 에러 처리가 일원화되어 있습니다 (타임아웃 5초).

| 서비스 파일     | 메서드 | 경로                      | 설명                                                 |
| --------------- | ------ | ------------------------- | ---------------------------------------------------- |
| `commonService` | `GET`  | `/api/short/status`       | 서버 시간·기상 정보                                  |
| `cctvService`   | `GET`  | `/api/cctv/short/map`     | 실시간 CCTV 지도 상태                                |
| `cctvService`   | `GET`  | `/api/cctv/short/logs`    | CCTV 최근 탐지 로그 (`cctvId`, `limit`)              |
| `cctvService`   | `GET`  | `/api/cctv/webrtc`        | WebRTC 스트림 정보 (`cctvId`)                        |
| `cctvService`   | `GET`  | `/api/cctv/long/trends`   | CCTV 기간별 통계 (`period`: YEAR\|MONTH\|DAY\|HOUR)  |
| `cctvService`   | `GET`  | `/api/cctv/long/angle`    | CCTV 각도 분석 보고서                                |
| `radarService`  | `GET`  | `/api/radar/long/trends`  | 레이더 기간별 통계 (`period`)                        |
| `radarService`  | `GET`  | `/api/radar/long/heatmap` | 레이더 히트맵 (`period`, `height`: 1000\|3000\|5000) |

### SSE (`sseService`)

`sseService`는 싱글톤으로, 앱 전역에서 하나의 SSE 연결을 공유합니다.

| 이벤트 타입    | 데이터 타입         | 처리                                |
| -------------- | ------------------- | ----------------------------------- |
| `radar-update` | `RadarBirdResponse` | `radarStore` 업데이트               |
| `cctv-alert`   | `CctvLogResponse`   | `cctvStore` + `alertStore` 업데이트 |

연결 오류 시 지수 백오프(1s → 2s → 4s)로 최대 3회 자동 재연결합니다.

---

## 시작하기

### 사전 요구 사항

- Node.js 20 이상
- npm 또는 yarn

### 환경 변수 설정

```bash
cp .env.example .env
```

`.env` 파일을 열고 환경에 맞게 수정합니다.

```env
VITE_API_BASE_URL=http://localhost:8080      # 백엔드 API 서버 주소
VITE_WEBRTC_BASE_URL=http://localhost:8889   # WebRTC 스트리밍 서버 주소
```

### 의존성 설치

```bash
npm install
```

### 개발 서버 실행

```bash
npm run dev
```

브라우저에서 `http://localhost:5173` 으로 접속합니다.

---

## 빌드 및 배포

### 프로덕션 빌드

```bash
npm run build
```

빌드 결과물은 `dist/` 폴더에 생성됩니다.

### 빌드 결과물 미리보기

```bash
npm run preview
```

### Docker를 이용한 배포

```bash
# 이미지 빌드
docker build -t scarecrow-frontend .

# 컨테이너 실행
docker run -p 80:80 scarecrow-frontend
```

Nginx가 `/api/*` 요청을 백엔드(`http://backend:8080`)로 프록시합니다.

---

## 개발 도구

```bash
# 린트 검사
npm run lint
```

- **ESLint**: TypeScript 인식 린팅 규칙 적용
- **Prettier**: 코드 포맷 자동 정렬 (Tailwind 클래스 정렬 포함)
- Prettier 설정: 들여쓰기 2칸, 세미콜론 사용, 작은 따옴표, 최대 줄 길이 80자
