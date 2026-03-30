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
8. [외부 서비스 정보](#8-외부-서비스-정보)
9. [DB 덤프 및 초기 데이터](#9-db-덤프-및-초기-데이터)
10. [시연 시나리오](#10-시연-시나리오)
11. [트러블슈팅](#11-트러블슈팅)

---

## 1. 시스템 요구사항

### 공통 (Docker 기반 배포 권장)

| 항목 | 버전 |
|---|---|
| Docker | 24.0 이상 |
| Docker Compose | v2.20 이상 |

### 로컬 직접 빌드/실행 시

| 서비스 | 런타임 | 버전 | 빌드 도구 |
|---|---|---|---|
| Backend | JDK | 21 (Eclipse Temurin 권장) | Gradle 8.12 |
| Frontend | Node.js | 20.x (LTS) | Vite (npm 내장) |
| AI Worker | Python | 3.11 | pip |
| Data Pipeline | Python | 3.11 | pip |
| Mock CCTV | Python | 3.11 | pip |
| Mock Radar | Python | 3.11 | pip |

### 인프라 컴포넌트 (Docker 이미지 기준)

| 컴포넌트 | Docker 이미지 | 버전 |
|---|---|---|
| PostgreSQL | `postgres:15-alpine` | 15 |
| MinIO | `minio/minio` | RELEASE.2024-10-02T17-50-41Z |
| Kafka (KRaft) | `apache/kafka` | 4.2.0 |
| HDFS NameNode/DataNode | `apache/hadoop` | 3 |
| Spark Master/Worker | `bitnami/spark` | 3 |
| Nginx | `nginx:alpine` | latest-alpine |
| MediaMTX | `bluenviron/mediamtx` | latest |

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
│   ├── ec2-app/           # EC2 App 노드 배포 구성 (Frontend, Backend, PostgreSQL, MinIO)
│   │   ├── docker-compose.yml
│   │   ├── .env.example
│   │   ├── nginx/
│   │   └── postgresql/    # init.sql, mock_data.sql
│   └── ec2-data/          # EC2 Data 노드 배포 구성 (Kafka, HDFS, Spark, AI, Mock, Media Proxy)
│       ├── docker-compose.yml
│       ├── .env.example
│       └── init-hdfs.sh
├── docker-compose.local.yml  # 로컬 전체 통합 실행
└── exec/
    └── porting-manual.md  # 이 문서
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

# 기상청 API Hub
KMA_API_HUB_BASE_URL=https://apihub.kma.go.kr
KMA_API_HUB_AUTH_KEY=<기상청 API 인증키>        # 8. 외부 서비스 정보 참고
KMA_AIRPORT_ICAO_CODE=RKTP                      # 서산공항 ICAO 코드
KMA_AIRPORT_STATION_CODE=<공항 관측소 코드>      # 서산공항: 129
KMA_AMOS_LOOKBACK_MINUTES=10
KMA_METAR_NUM_OF_ROWS=1
KMA_CACHE_TTL_MINUTES=60
KMA_CONNECT_TIMEOUT_MILLIS=5000
KMA_READ_TIMEOUT_MILLIS=12000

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

> **기동 순서: EC2 Data 노드 먼저 → EC2 App 노드 순으로 기동해야 합니다.**
> Backend가 Kafka(Data 노드)에 연결을 시도하기 때문입니다.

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

- **빌드 도구**: Gradle 8.12
- **JDK**: 21 (Eclipse Temurin 권장)
- **프레임워크**: Spring Boot 3.4.3
- **주요 의존성**: Spring Web, Spring Data JPA, Spring Kafka, MinIO SDK 8.5.17, Lombok, PostgreSQL Driver
- **산출물**: `build/libs/` 아래 JAR 파일

```bash
cd backend

# Gradle 빌드 (JAR 생성)
./gradlew bootJar

# 실행 (JAR 직접)
java -jar build/libs/*.jar

# Docker 빌드
docker build -t birdybuddy-backend .
```

**DB 연결 설정 파일**: `backend/src/main/resources/application.yml`
- `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` 환경 변수로 주입
- JPA DDL: `validate` 모드 (스키마는 `infra/ec2-app/postgresql/init.sql`로 사전 생성)

### 6-2. Frontend (React + TypeScript)

- **런타임**: Node.js 20.x (LTS)
- **번들러**: Vite
- **프레임워크**: React 18 + TypeScript
- **빌드 산출물**: `dist/` (Nginx로 서빙)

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

**환경 변수 주입**: 빌드 시 `frontend/.env` (또는 `frontend/.env.production`) 의 `VITE_*` 변수가 번들에 포함됩니다.

### 6-3. AI Worker (FastAPI + YOLO)

- **런타임**: Python 3.11
- **주요 라이브러리**: `opencv-python-headless==4.9.0.80`, `tflite-runtime==2.14.0`, `minio==7.2.7`, `confluent-kafka==2.6.1`, `numpy==1.26.4`
- **YOLO 모델**: `ai/weights/best.tflite` (TFLite 포맷, Git 저장소에 포함)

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

### 6-4. Data Pipeline (PySpark)

- **런타임**: Python 3.11
- **주요 라이브러리**: `pyspark==4.0.2`, `confluent-kafka==2.6.1`, `psycopg[binary]==3.2.10`, `python-dotenv==1.0.0`, `schedule==1.2.2`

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
| Media Proxy WebRTC | 8889 | WebRTC 스트리밍 |
| Media Proxy RTSP | 8554 | RTSP 스트리밍 |

### EC2 App 노드

| 서비스 | 포트 | 설명 |
|---|---|---|
| Frontend (HTTP) | 80 | Nginx |
| Frontend (HTTPS) | 443 | Nginx (SSL) |
| Backend | 8080 | Spring Boot REST API |
| PostgreSQL | 5430 | DB |
| MinIO API | 9000 | S3 API |
| MinIO Console | 9001 | 웹 콘솔 |

---

## 8. 외부 서비스 정보

### 8-1. 기상청 API Hub (Korea Meteorological Administration)

프로젝트에서 사용하는 유일한 외부 API입니다. 공항 기상 정보(METAR, AMOS)를 조회합니다.

| 항목 | 내용 |
|---|---|
| 서비스명 | 기상청 API Hub |
| 용도 | 공항 기상 정보 조회 (METAR, 지상 관측) — 프론트엔드 대시보드 표시용 |
| 가입 URL | https://apihub.kma.go.kr |
| 인증 방식 | API Key (쿼리 파라미터 `authKey`) |
| 사용 API | - `/api/typ01/url/nwp_inf.php` (METAR) <br> - `/api/typ01/url/amos_inf.php` (AMOS 지상관측) |

**API Key 발급 절차:**
1. https://apihub.kma.go.kr 에서 회원가입
2. 로그인 후 "API 신청" → 원하는 API 선택 후 활용 신청
3. 승인 후 마이페이지에서 인증키 확인
4. `backend/.env`의 `KMA_API_HUB_AUTH_KEY`에 발급받은 인증키 입력

**서산공항 관련 코드:**

| 항목 | 값 |
|---|---|
| ICAO 코드 | `RKTP` |
| 관측소 코드 (AMOS) | `129` |

> 기상 데이터는 MVP에서 화면 표시 전용이며 AI 모델 입력으로는 사용하지 않습니다.

---

## 9. DB 덤프 및 초기 데이터

### 9-1. 스키마 초기화

PostgreSQL 컨테이너 기동 시 `infra/ec2-app/postgresql/init.sql`이 자동 실행되어 테이블이 생성됩니다.

```bash
# 수동 실행이 필요한 경우
docker exec -i birdybuddy-postgres psql -U <POSTGRES_USER> -d birdybuddy < infra/ec2-app/postgresql/init.sql
```

### 9-2. 목업 데이터 주입

장기 분석 대시보드 시연을 위한 목업 데이터는 `infra/ec2-app/postgresql/mock_data.sql`에 포함되어 있습니다.

```bash
# PostgreSQL 컨테이너 실행 후
docker exec -i birdybuddy-postgres psql -U <POSTGRES_USER> -d birdybuddy < infra/ec2-app/postgresql/mock_data.sql
```

**포함 데이터:**

| 테이블 | 내용 |
|---|---|
| `line_chart_year` | 연도별 조류 탐지 건수 (2023~2026, RADAR/CCTV) |
| `line_chart_month` | 월별 탐지 건수 (최근 12개월) |
| `line_chart_day` | 일별 탐지 건수 (최근 30일, 랜덤 생성) |
| `line_chart_hour` | 시간대별 탐지 건수 (최근 48시간, 새벽·저녁 활동 패턴) |
| `long_term_radar_heatmap` | 레이더 히트맵 집계 (DAY/MONTH/YEAR × 고도 3단계) |
| `angle_insight` | 카메라별 조류 탐지 오프셋 분석 (카메라 1~4) |

> 목업 데이터는 스키마 생성(`init.sql`) 이후에 주입해야 합니다.

---

## 10. 시연 시나리오

### 전제 조건

- 모든 서비스 정상 기동 완료
- Mock CCTV, Mock Radar 컨테이너 실행 중 (실시간 데이터 발행)
- DB에 목업 데이터 주입 완료 (`mock_data.sql`)

---

### 시나리오 1 — 실시간 모니터링 대시보드

**목적**: 조류 탐지 이벤트가 실시간으로 지도에 표시되고 알림이 발생함을 확인

1. 브라우저에서 서비스 메인 URL 접속 (`http://<EC2_APP_IP>` 또는 `http://localhost:3000`)
2. **메인 대시보드** 화면 확인
   - 공항 지도(Map) 영역에 레이더 탐지 포인트가 실시간으로 표시됨
   - 좌측 또는 상단 패널에 탐지 레벨(L1 탐지 / L2 주의 / L3 경보) 카드 확인
3. **조류 탐지 이벤트 카드** 확인
   - Mock CCTV에서 탐지 이벤트 발행 시 이벤트 카드 자동 생성
   - 카드에는 크롭된 증거 이미지(MinIO URL), 탐지 레벨, 발생 시각 표시
4. **레이더 포인트** 확인
   - Mock Radar가 Kafka로 발행한 데이터가 지도 위 점으로 표시됨
   - 고도에 따라 포인트 색상이 다르게 표시됨 (저고도: 파랑 → 고고도: 빨강)
5. **CCTV 스트림 선택**
   - 지도 위 카메라 아이콘 클릭
   - 우측 또는 팝업에 WebRTC 라이브 영상 스트림 재생 확인
   - 스트림 종료 시 영상 중단 확인 (온디맨드 방식)

---

### 시나리오 2 — 장기 분석 대시보드

**목적**: 누적 데이터 기반의 트렌드 차트와 히트맵이 정상 렌더링됨을 확인

1. 메인 화면에서 **장기 분석(Long-term Analysis)** 메뉴 또는 탭 클릭
2. **트렌드 라인 차트** 확인
   - 연/월/일/시간 단위 탭 전환하여 각 집계 데이터 차트 확인
   - RADAR와 CCTV 계열을 토글하여 개별 확인 가능
3. **레이더 히트맵** 확인
   - 기간 필터(일/월/연) 변경 후 히트맵 분포 변화 확인
   - 고도 필터(1000m / 3000m / 5000m) 변경 후 히트맵 색상 밀도 변화 확인
4. **카메라 앵글 인사이트** 확인
   - 카메라별 탐지 비율 및 오프셋 방향 시각화 확인

---

### 시나리오 3 — 기상 정보 표시

**목적**: 기상청 API를 통한 공항 기상 정보가 표시됨을 확인

1. 대시보드 상단 또는 사이드바의 **기상 정보** 위젯 확인
2. 현재 서산공항(RKTP) 기상 데이터(풍향, 풍속, 시정, 온도 등) 표시 확인
3. API 키가 유효하지 않을 경우 "데이터 없음" 상태가 시각적으로 표시되는지 확인

---

## 11. 트러블슈팅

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

### 기상청 API 응답 없음 (타임아웃)

- `KMA_API_HUB_AUTH_KEY` 값이 올바른지 확인
- API Hub 서비스 상태 확인: https://apihub.kma.go.kr
- `KMA_READ_TIMEOUT_MILLIS` 값을 늘려서 재시도 (기본값: 12000ms)
