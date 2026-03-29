# 허수아비 - 포팅 메뉴얼

> 데이터 기반 조류 충돌(Bird-Strike) 예방 시스템 빌드 및 배포 가이드

---

## 목차

1. [시스템 요구사항](#1-시스템-요구사항)
2. [프로젝트 구조](#2-프로젝트-구조)
3. [환경 변수 설정](#3-환경-변수-설정)
4. [로컬 개발 환경 실행](#4-로컬-개발-환경-실행)
5. [프로덕션 배포 (EC2 2-Node 구성)](#5-프로덕션-배포-ec2-2-node-구성)
6. [각 서비스 개별 빌드](#6-각-서비스-개별-빌드)
7. [서비스별 포트 정리](#7-서비스별-포트-정리)
8. [트러블슈팅](#8-트러블슈팅)

---

## 1. 시스템 요구사항

| 항목 | 버전 |
|---|---|
| Docker | 24.0 이상 |
| Docker Compose | v2.20 이상 |
| Java (로컬 빌드 시) | JDK 21 |
| Node.js (로컬 빌드 시) | 20.x |
| Python (로컬 실행 시) | 3.11 |

---

## 2. 프로젝트 구조

```
S14P21A206/
├── frontend/              # React + TypeScript (Nginx 서빙)
├── backend/               # Spring Boot API (Kafka 구독, REST, SSE)
├── ai/                    # FastAPI + YOLO — 실시간 조류 탐지 (TFLite)
├── mock-cctv/             # 가상 CCTV 엣지 센서 — RTSP 스트림 시뮬레이터
├── mock-radar/            # 가상 레이더 엣지 센서 — CSV 기반 Kafka 발행
├── data-pipeline/         # PySpark 배치/스트림 잡 — 집계·히트맵·아카이빙
├── infra/
│   ├── ec2-app/           # EC2 #1 배포 구성 (Frontend, Backend, PostgreSQL, MinIO)
│   └── ec2-data/          # EC2 #2 배포 구성 (Kafka, HDFS, Spark, AI, Mock, Media Proxy)
├── docker-compose.local.yml  # 로컬 전체 통합 실행
└── docs/
```

---

## 3. 환경 변수 설정

각 서비스 디렉토리에 `.env.example` 파일을 복사하여 `.env`를 생성하고 값을 채워줍니다.

```bash
# 프로젝트 루트에서 일괄 복사
cp backend/.env.example      backend/.env
cp frontend/.env.example     frontend/.env
cp ai/.env.example           ai/.env
cp data-pipeline/.env.example data-pipeline/.env
cp mock-cctv/.env.example    mock-cctv/.env
cp mock-radar/.env.example   mock-radar/.env
cp infra/ec2-app/.env.example  infra/ec2-app/.env
cp infra/ec2-data/.env.example infra/ec2-data/.env
```

### 3-1. `backend/.env`

```env
# PostgreSQL
POSTGRES_HOST=postgres
POSTGRES_PORT=5432
POSTGRES_DB=birdybuddy
POSTGRES_USER=<DB 사용자명>
POSTGRES_PASSWORD=<DB 비밀번호>

# MinIO (S3)
MINIO_ENDPOINT=http://minio:9000
MINIO_PUBLIC_ENDPOINT=<외부 접근 URL, 예: http://<EC2-APP-IP>:9000>
MINIO_ACCESS_KEY=<MinIO 액세스 키>
MINIO_SECRET_KEY=<MinIO 시크릿 키>
MINIO_BUCKET=birdybuddy

# Kafka
KAFKA_BOOTSTRAP_SERVERS=kafka:9092          # 로컬/ec2-data 내부
# KAFKA_BOOTSTRAP_SERVERS=<EC2_DATA_IP>:9094  # ec2-app에서 ec2-data 접근 시

KAFKA_DETECTION_TOPIC=bird.detection
KAFKA_RADAR_TRANSFORMED_TOPIC=radar.transformed

# 기상청 API
KMA_API_HUB_AUTH_KEY=<기상청 API 인증키>
KMA_AIRPORT_ICAO_CODE=RKTP
KMA_AIRPORT_STATION_CODE=<공항 관측소 코드>

TZ=Asia/Seoul
```

### 3-2. `frontend/.env`

```env
VITE_API_BASE_URL=http://localhost:8080       # 로컬
# VITE_API_BASE_URL=https://<도메인>          # 프로덕션
VITE_WEBRTC_BASE_URL=http://localhost:8889    # 로컬
# VITE_WEBRTC_BASE_URL=http://<EC2_DATA_IP>:8889  # 프로덕션
```

### 3-3. `ai/.env`

```env
MEDIA_PROXY_URL=rtsp://media-proxy:8554
CAM_ID=<카메라 ID, 예: cam1>

KAFKA_BOOTSTRAP_SERVERS=kafka:9092
KAFKA_DETECTION_TOPIC=bird.detection
KAFKA_GROUP_ID=ai-worker

MINIO_ENDPOINT=http://minio:9000
MINIO_ACCESS_KEY=<MinIO 액세스 키>
MINIO_SECRET_KEY=<MinIO 시크릿 키>
MINIO_BUCKET=birdybuddy

MODEL_PATH=weights/best.tflite
CONFIDENCE_THRESHOLD=0.5
TZ=Asia/Seoul
```

### 3-4. `data-pipeline/.env`

```env
KAFKA_BOOTSTRAP_SERVERS=kafka:9092
KAFKA_RADAR_TOPIC=radar.events
KAFKA_RADAR_TRANSFORMED_TOPIC=radar.transformed
KAFKA_DETECTION_TOPIC=bird.detection

HDFS_NAMENODE_URL=hdfs://namenode:9000
HDFS_RADAR_PATH=/data/radar
HDFS_VIDEO_PATH=/data/video

SPARK_MASTER=spark://spark-master:7077
SPARK_DRIVER_MEMORY=1g
SPARK_EXECUTOR_MEMORY=1g

POSTGRES_HOST=<PostgreSQL 호스트>
POSTGRES_PORT=5432
POSTGRES_DB=birdybuddy
POSTGRES_USER=<DB 사용자명>
POSTGRES_PASSWORD=<DB 비밀번호>

RADAR_BASE_LATITUDE=36.7038    # 서산공항 위도
RADAR_BASE_LONGITUDE=126.4879  # 서산공항 경도
TZ=Asia/Seoul
```

### 3-5. `mock-cctv/.env`

```env
MEDIA_PROXY_URL=rtsp://media-proxy:8554
AIRPORT_ID=<공항 ID>
CCTV_FPS=10
TZ=Asia/Seoul
```

### 3-6. `mock-radar/.env`

```env
KAFKA_BOOTSTRAP_SERVERS=kafka:9092
KAFKA_RADAR_TOPIC=radar.events
AIRPORT_ID=1
RADAR_CSV_PATH=/app/radar.csv
RADAR_SPEED=1.0
TZ=Asia/Seoul
```

### 3-7. `infra/ec2-app/.env`

```env
POSTGRES_USER=<DB 사용자명>
POSTGRES_PASSWORD=<DB 비밀번호>
POSTGRES_DB=birdybuddy

MINIO_ROOT_USER=<MinIO 루트 사용자>
MINIO_ROOT_PASSWORD=<MinIO 루트 비밀번호>

# GitLab Container Registry
REGISTRY_URL=registry.gitlab.com/<group>/<project>
```

### 3-8. `infra/ec2-data/.env`

```env
# EC2 #2(데이터 노드)의 퍼블릭 IP (Kafka EXTERNAL 리스너용)
EC2_DATA_IP=<EC2 Data 노드 퍼블릭 IP>

# GitLab Container Registry
REGISTRY_URL=registry.gitlab.com/<group>/<project>
```

---

## 4. 로컬 개발 환경 실행

전체 서비스를 한 번에 로컬에서 실행합니다.

```bash
# 프로젝트 루트에서
docker compose -f docker-compose.local.yml up -d --build
```

### 서비스 상태 확인

```bash
docker compose -f docker-compose.local.yml ps
```

### 로그 확인

```bash
# 전체 로그
docker compose -f docker-compose.local.yml logs -f

# 특정 서비스 로그
docker compose -f docker-compose.local.yml logs -f backend
docker compose -f docker-compose.local.yml logs -f ai
```

### 중지 및 데이터 삭제

```bash
# 컨테이너만 중지 (데이터 볼륨 유지)
docker compose -f docker-compose.local.yml down

# 컨테이너 + 데이터 볼륨 모두 삭제
docker compose -f docker-compose.local.yml down -v
```

---

## 5. 프로덕션 배포 (EC2 2-Node 구성)

프로덕션은 **EC2 App 노드**와 **EC2 Data 노드** 두 서버로 분리 운영합니다.

```
EC2 App (ec2-app)          EC2 Data (ec2-data)
─────────────────          ──────────────────
Frontend (Nginx)           Kafka (KRaft)
Backend (Spring Boot)      HDFS (NameNode + DataNode)
PostgreSQL                 Spark (Master + Worker)
MinIO                      AI Worker (YOLO)
                           Mock CCTV / Radar
                           Media Proxy (MediaMTX)
                           Data Pipeline (Spark Jobs)
```

### 5-1. 이미지 빌드 및 GitLab Registry 푸시

GitLab CI/CD를 통해 자동 빌드·푸시되지만, 수동으로 진행할 경우:

```bash
# GitLab Registry 로그인
docker login registry.gitlab.com

REGISTRY=registry.gitlab.com/<group>/<project>

# Backend
docker build -t $REGISTRY:backend ./backend
docker push $REGISTRY:backend

# Frontend
docker build -t $REGISTRY:frontend ./frontend
docker push $REGISTRY:frontend

# AI
docker build -t $REGISTRY:ai ./ai
docker push $REGISTRY:ai

# Mock CCTV
docker build -t $REGISTRY:mock-cctv ./mock-cctv
docker push $REGISTRY:mock-cctv

# Mock Radar
docker build -t $REGISTRY:mock-radar ./mock-radar
docker push $REGISTRY:mock-radar

# Data Pipeline
docker build -t $REGISTRY:data-pipeline ./data-pipeline
docker push $REGISTRY:data-pipeline
```

### 5-2. EC2 Data 노드 배포

```bash
# EC2 Data 서버 SSH 접속 후
cd /home/ubuntu/birdybuddy/infra/ec2-data

# 환경 변수 파일 준비 (최초 1회)
cp .env.example .env
vi .env   # EC2_DATA_IP, REGISTRY_URL 입력

# Registry 로그인
docker login registry.gitlab.com

# 컨테이너 실행
docker compose up -d
```

### 5-3. EC2 App 노드 배포

```bash
# EC2 App 서버 SSH 접속 후
cd /home/ubuntu/birdybuddy/infra/ec2-app

# 환경 변수 파일 준비 (최초 1회)
cp .env.example .env
vi .env   # DB 정보, MinIO 정보, REGISTRY_URL 입력

# backend/.env, frontend/.env 도 설정 필요
# backend/.env의 KAFKA_BOOTSTRAP_SERVERS는 <EC2_DATA_IP>:9094 로 설정

# Registry 로그인
docker login registry.gitlab.com

# 컨테이너 실행
docker compose up -d
```

### 5-4. HDFS 초기화 (최초 1회)

EC2 Data 노드에서 namenode 가 처음 실행된 후:

```bash
# HDFS 초기화 스크립트 실행
cd /home/ubuntu/birdybuddy/infra/ec2-data
bash init-hdfs.sh
```

---

## 6. 각 서비스 개별 빌드

### 6-1. Backend (Spring Boot)

```bash
cd backend

# Gradle 빌드 (JAR 생성)
./gradlew bootJar

# 실행 (JAR 직접)
java -jar build/libs/*.jar

# Docker 빌드
docker build -t birdybuddy-backend .
```

- 빌드 도구: Gradle 8.12
- JDK: 21
- 산출물: `build/libs/` 아래 JAR 파일

### 6-2. Frontend (React + TypeScript)

```bash
cd frontend

# 의존성 설치
npm ci

# 개발 서버 실행
npm run dev

# 프로덕션 빌드
npm run build
# → dist/ 디렉토리에 정적 파일 생성

# Docker 빌드 (Nginx 포함)
docker build -t birdybuddy-frontend .
```

- Node.js: 20.x
- 번들러: Vite
- 빌드 산출물: `dist/`

### 6-3. AI Worker (FastAPI + YOLO)

```bash
cd ai

# 가상 환경 생성 (권장)
python -m venv .venv
source .venv/bin/activate

# 의존성 설치
pip install -r requirements.txt

# 실행
python main.py

# Docker 빌드
docker build -t birdybuddy-ai .
```

- Python: 3.11
- YOLO 모델: `weights/best.tflite` (TFLite 포맷)
- 모델 파일은 Git에 포함됨

### 6-4. Data Pipeline (PySpark)

```bash
cd data-pipeline

# 의존성 설치
pip install -r requirements.txt

# 스트리밍 잡 실행 (예시)
python -m jobs.cctv_ingest
python -m radar.streaming.coordinate_transformer
python -m radar.streaming.hdfs_archiver

# Docker 빌드
docker build -t birdybuddy-data-pipeline .
```

### 6-5. Mock CCTV / Radar

```bash
# Mock CCTV
cd mock-cctv
docker build -t birdybuddy-mock-cctv .

# Mock Radar
cd mock-radar
docker build -t birdybuddy-mock-radar .
# 실행 시 CSV 파일 경로 지정 필요
# docker run ... python mock_radar.py /app/radar.csv
```

---

## 7. 서비스별 포트 정리

### 로컬 개발

| 서비스 | 포트 | 설명 |
|---|---|---|
| Frontend | 3000 | React 앱 (Nginx) |
| Backend | 8080 | Spring Boot REST API |
| PostgreSQL | 5430 | DB (호스트 노출) |
| MinIO API | 9000 | S3 호환 오브젝트 스토리지 |
| MinIO Console | 9001 | 웹 콘솔 |
| Kafka | 9094 | 외부 접근 (localhost) |
| Media Proxy HLS | 8888 | HLS 스트리밍 |
| Media Proxy WebRTC | 8889 | WebRTC 스트리밍 |
| Media Proxy RTSP | 8554 | RTSP 스트리밍 |

### EC2 Data 노드

| 서비스 | 포트 | 설명 |
|---|---|---|
| Kafka External | 9094 | EC2 App 노드 → Data 노드 접근 |
| Kafka UI | 9090 | Kafka 웹 모니터링 |
| HDFS NameNode UI | 9870 | Hadoop NameNode 웹 UI |
| HDFS DataNode UI | 9864 | Hadoop DataNode 웹 UI |
| Spark Master UI | 8080 | Spark Master 웹 UI |
| Media Proxy HLS | 8888 | HLS 스트리밍 |

### EC2 App 노드

| 서비스 | 포트 | 설명 |
|---|---|---|
| Frontend (HTTP) | 80 | Nginx |
| Frontend (HTTPS) | 443 | Nginx (SSL) |
| PostgreSQL | 5430 | DB |
| MinIO API | 9000 | S3 API |
| MinIO Console | 9001 | 웹 콘솔 |

---

## 8. 트러블슈팅

### Kafka 연결 실패

Backend가 `<EC2_DATA_IP>:9094`로 Kafka에 연결 시 실패하는 경우:
- EC2 Data 노드의 보안 그룹에서 `9094` 포트 인바운드 허용 확인
- `infra/ec2-data/.env`의 `EC2_DATA_IP`가 Data 노드 퍼블릭 IP와 일치하는지 확인

### Backend 시작 실패 (DB 연결)

- PostgreSQL `healthcheck` 통과 후 Backend가 기동되므로, PostgreSQL 로그를 먼저 확인
- `backend/.env`의 `POSTGRES_USER`, `POSTGRES_PASSWORD`가 `infra/ec2-app/.env`의 값과 일치하는지 확인

### AI Worker — 모델 파일 없음

- `ai/weights/best.tflite` 파일이 존재하는지 확인
- 파일이 없으면 팀 내 공유 경로 또는 LFS에서 다운로드

### HDFS NameNode Safe Mode

NameNode 재시작 후 Safe Mode 진입으로 쓰기 불가 시:

```bash
docker exec birdybuddy-namenode hdfs dfsadmin -safemode leave
```

### MinIO 버킷 미생성

Backend 또는 AI Worker가 버킷을 찾지 못할 경우, MinIO 콘솔(`http://<host>:9001`)에 접속하여 `birdybuddy` 버킷을 수동 생성합니다.
