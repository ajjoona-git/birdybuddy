# Infra - 허수아비 (Scarecrow)

공항 조류 충돌 방지 모니터링 시스템의 인프라 구성입니다. 애플리케이션 서버(EC2 #1)와 데이터 처리 서버(EC2 #2)로 분리되어 운영됩니다.

---

## 폴더 구조

```
infra/
├── ec2-app/                      # EC2 #1 - 애플리케이션 서버
│   ├── docker-compose.yml        # 앱 서비스 오케스트레이션
│   ├── .env.example              # 환경 변수 템플릿
│   ├── nginx/
│   │   └── nginx.conf            # 리버스 프록시 및 라우팅 설정
│   └── postgresql/
│       ├── init.sql              # DB 스키마 초기화
│       └── mock_data.sql         # 테스트용 목업 데이터
│
└── ec2-data/                     # EC2 #2 - 데이터 처리 서버
    ├── docker-compose.yml        # 데이터 파이프라인 서비스 오케스트레이션
    ├── .env.example              # 환경 변수 템플릿
    ├── init-hdfs.sh              # HDFS 디렉토리 초기화 스크립트
    └── run_radar_augment.sh      # 레이더 데이터 증강 및 HDFS 적재 스크립트
```

---

## 서비스 토폴로지

```
                          Internet
                             │
                         443/80 (HTTPS)
                             │
┌────────────────────────────▼────────────────────────────┐
│                   EC2 #1 (app-net)                      │
│                                                         │
│  ┌──────────┐   /api/*        ┌──────────┐             │
│  │          │──────────────▶  │ Backend  │             │
│  │  Nginx   │   /birdybuddy/* │(Spring   │◀─┐          │
│  │ (80/443) │──────────────▶  │ Boot)    │  │          │
│  │          │   /*.m3u8|.ts   └──────────┘  │          │
│  │          │──────────────────────────────────────────────▶ EC2 #2 MediaMTX :8888
│  │          │   /             ┌──────────┐  │          │
│  │          │──────────────▶  │ React SPA│  │          │
│  └──────────┘                 └──────────┘  │          │
│                                             │          │
│  ┌──────────────┐   ┌────────────────┐     │          │
│  │  PostgreSQL  │◀──│  MinIO (S3)    │     │          │
│  │    :5430     │   │  :9000/:9001   │─────┘          │
│  └──────────────┘   └────────────────┘                │
└─────────────────────────────────────────────────────────┘
              │ Kafka :9094 (external)
              ▼
┌─────────────────────────────────────────────────────────┐
│                   EC2 #2 (data-net)                     │
│                                                         │
│  ┌───────────┐   ┌──────────┐   ┌──────────────────┐  │
│  │ Mock Radar│──▶│          │──▶│ Spark Stream      │  │
│  └───────────┘   │  Kafka   │   │ (Radar Transform) │  │
│                  │ :9092/   │   └──────────────────┘  │
│  ┌───────────┐   │  9094    │   ┌──────────────────┐  │
│  │ AI Worker │──▶│          │──▶│ Spark Stream      │  │
│  │  (YOLO)   │   └──────────┘   │ (CCTV Ingest)    │  │
│  └──────────-┘        │         └──────────────────┘  │
│       ▲               │         ┌──────────────────┐  │
│  ┌────┴──────┐        └────────▶│ Spark Batch Job   │  │
│  │ Mock CCTV │                  └──────────────────┘  │
│  └─────┬─────┘   ┌──────────┐   ┌──────────────┐     │
│        │  RTSP   │ MediaMTX │   │ Hadoop HDFS  │     │
│        └────────▶│  :8888   │   │ Name+DataNode│     │
│                  └──────────┘   └──────────────┘     │
└─────────────────────────────────────────────────────────┘
```

---

## EC2 #1 - 애플리케이션 서버 (`ec2-app`)

### 서비스 구성

| 서비스 | 이미지 | 포트 | 역할 |
|--------|--------|------|------|
| `postgres` | `postgres:15-alpine` | `5430:5432` | 관계형 DB |
| `minio` | `minio/minio:2024-10-02` | `9000`, `9001` | S3 오브젝트 스토리지 |
| `backend` | GitLab Registry | `8080` | Spring Boot API |
| `frontend` | GitLab Registry | `80`, `443` | React + Nginx |

### Nginx 라우팅

| 경로 | 목적지 | 비고 |
|------|--------|------|
| `/api/short/sse` | `backend:8080` | SSE, 버퍼링 없음, 24시간 타임아웃 |
| `/api/*` | `backend:8080` | REST API 프록시 |
| `/birdybuddy/*` | `minio:9000` | 오브젝트 스토리지 프록시 |
| `/*.m3u8`, `/*.ts` | `EC2_DATA_HOST:8888` | HLS 스트리밍 (MediaMTX) |
| `/video/*` | 정적 파일 | 번들 영상 에셋 |
| `/*` | React SPA | SPA fallback (`index.html`) |

HTTP(80) 접속 시 HTTPS(443)로 자동 리다이렉트합니다. SSL 인증서는 Let's Encrypt를 사용합니다.

### 환경 변수 (`ec2-app/.env.example`)

```env
POSTGRES_USER=
POSTGRES_PASSWORD=
POSTGRES_DB=birdybuddy
MINIO_ROOT_USER=
MINIO_ROOT_PASSWORD=
REGISTRY_URL=          # GitLab Container Registry 주소
```

---

## EC2 #2 - 데이터 처리 서버 (`ec2-data`)

### 서비스 구성

| 서비스 | 이미지 | 포트 | 역할 |
|--------|--------|------|------|
| `kafka` | `apache/kafka:4.2.0` | `9094` (external) | 메시지 브로커 (KRaft) |
| `kafka-ui` | `provectuslabs/kafka-ui` | `9090` | Kafka 모니터링 UI |
| `namenode` | `apache/hadoop:3.4.1` | `9870` | HDFS NameNode |
| `datanode` | `apache/hadoop:3.4.1` | `9864` | HDFS DataNode |
| `spark-master` | `apache/spark:4.0.2` | `8080` | Spark Master |
| `spark-worker` | `apache/spark:4.0.2` | `8081` | Spark Worker (3GB) |
| `mediamtx` | `bluenviron/mediamtx:1.16.3` | `8888` | RTSP → HLS 변환 |
| `ai` | GitLab Registry | - | YOLO 조류 탐지 (2GB) |
| `mock-cctv` | GitLab Registry | - | RTSP 영상 시뮬레이터 |
| `mock-radar` | GitLab Registry | - | 레이더 좌표 시뮬레이터 |
| `spark-batch` | GitLab Registry | - | 장기 통계 배치 잡 |
| `spark-stream-cctv` | GitLab Registry | - | CCTV 탐지 스트림 잡 |
| `spark-radar-archiver` | GitLab Registry | - | 레이더 데이터 HDFS 적재 |
| `spark-radar-stream` | GitLab Registry | - | 레이더 좌표 변환 스트림 잡 |

### Kafka 토픽

| 토픽 | 생산자 | 소비자 |
|------|--------|--------|
| `bird.detection` | AI Worker (YOLO) | Spark CCTV Ingest, Backend |
| `radar.transformed` | Spark Radar Stream | Backend |

Kafka는 Zookeeper 없이 **KRaft 모드**로 동작합니다. EC2 #1의 Backend는 `EC2_DATA_IP:9094`(external listener)로 연결합니다.

### 환경 변수 (`ec2-data/.env.example`)

```env
EC2_DATA_IP=           # EC2 #2의 퍼블릭 IP (Kafka external listener용)
REGISTRY_URL=          # GitLab Container Registry 주소
```

---

## 데이터 파이프라인

### 실시간 파이프라인

```
Mock Radar ──▶ Kafka ──▶ Spark Radar Stream (좌표 변환)
                   │               └──▶ Kafka (radar.transformed)
                   │                          └──▶ Backend SSE ──▶ 프론트엔드
                   │
Mock CCTV ──▶ MediaMTX (HLS) ──▶ AI Worker (YOLO 탐지)
                                       └──▶ Kafka (bird.detection)
                                                  └──▶ Spark CCTV Ingest ──▶ PostgreSQL
                                                  └──▶ Backend SSE ──▶ 프론트엔드
```

### 배치 파이프라인

```
Mock Radar ──▶ Spark Radar Archiver ──▶ HDFS (/data/radar)
                                               │
                                        Spark Batch Job
                                               │
                                        PostgreSQL
                                        (heatmap, line_chart_*)
```

---

## DB 스키마 주요 테이블

| 테이블 | 설명 |
|--------|------|
| `airport` | 공항 메타데이터 (IATA, ICAO, 좌표) |
| `camera` | 카메라 설정 (스트림 URL, FOV, heading) |
| `cctv_frame_ingest` | CCTV 프레임 수집 메타데이터 |
| `cctv_detection` | YOLO 탐지 결과 (bbox, confidence) |
| `cctv_short_agg` | 시간별 CCTV 집계 |
| `long_term_radar_heatmap` | 레이더 히트맵 집계 (100×100 그리드, 고도 3단계) |
| `line_chart_year/month/day/hour` | 시계열 탐지 통계 (CCTV/RADAR 구분) |
| `angle_insight` | 카메라 각도 분석 인사이트 |

---

## 시작하기

### EC2 #1 실행

```bash
cd infra/ec2-app
cp .env.example .env  # 환경 변수 입력
docker compose up -d
```

PostgreSQL 초기화(`init.sql`) → MinIO → Backend → Frontend/Nginx 순으로 기동합니다.

### EC2 #2 실행

```bash
cd infra/ec2-data
cp .env.example .env  # EC2_DATA_IP, REGISTRY_URL 입력
docker compose up -d

# HDFS 디렉토리 초기화 (NameNode 기동 후)
bash init-hdfs.sh

# 레이더 목업 데이터 HDFS 적재 (Spark 기동 후)
bash run_radar_augment.sh hdfs
```

### 서비스 종료

```bash
docker compose down       # 볼륨 유지
docker compose down -v    # 볼륨 포함 삭제
```

---

## 포트 요약

| EC2 | 서비스 | 외부 포트 | 용도 |
|-----|--------|-----------|------|
| #1 | Nginx | 80, 443 | HTTP/HTTPS |
| #1 | PostgreSQL | 5430 | DB (내부용) |
| #1 | MinIO S3 | 9000 | 스토리지 API |
| #1 | MinIO Console | 9001 | 관리 UI |
| #2 | Kafka | 9094 | EC2 간 통신 |
| #2 | Kafka UI | 9090 | 모니터링 |
| #2 | HDFS NameNode UI | 9870 | 관리 UI |
| #2 | Spark Master UI | 8080 | 관리 UI |
| #2 | MediaMTX HLS | 8888 | 영상 스트리밍 |

---

## 영속성 (Docker Volumes)

| 볼륨 | 서비스 | 내용 |
|------|--------|------|
| `postgres_data` | PostgreSQL | DB 데이터 |
| `minio_data` | MinIO | 오브젝트 스토리지 |
| `kafka_data` | Kafka | 메시지 로그 |
| `hdfs_name` | NameNode | HDFS 메타데이터 |
| `hdfs_data` | DataNode | HDFS 데이터 블록 |
