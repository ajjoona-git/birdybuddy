# Data Pipeline

`data-pipeline` 디렉토리는 BirdyBuddy의 배치 집계와 스트리밍 적재를 담당합니다. 실시간으로 들어오는 CCTV/레이더 이벤트를 저장하고, 장기 분석 화면에서 사용하는 통계 테이블을 생성합니다.

## 역할

- Kafka 이벤트를 받아 HDFS와 PostgreSQL에 적재합니다.
- 레이더 원시 이벤트를 좌표 변환하여 후속 서비스가 쓰기 쉬운 형태로 가공합니다.
- CCTV 최근 24시간 요약 데이터를 주기적으로 생성합니다.
- 장기 분석용 추세 차트와 레이더 히트맵 데이터를 배치로 생성합니다.

## 큰 흐름

### 1. 스트리밍 적재

- `jobs/cctv_ingest.py`
  - Kafka `bird.detection`을 읽습니다.
  - HDFS `/data/video`에 적재합니다.
  - PostgreSQL `cctv_frame_ingest`, `cctv_detection`에 기록합니다.

- `radar/streaming/coordinate_transformer.py`
  - Kafka `radar.events`를 읽습니다.
  - 구면 좌표를 2D 평면 좌표로 변환합니다.
  - Kafka `radar.transformed`로 재발행합니다.

- `radar/streaming/hdfs_archiver.py`
  - Kafka `radar.events`를 읽습니다.
  - HDFS `/data/radar`에 적재합니다.

### 2. 단기 집계

- `jobs/cctv_short_agg.py`
  - 최근 24시간 기준으로 카메라별 탐지 요약을 계산합니다.
  - 결과를 `cctv_short_agg` 테이블에 반영합니다.

### 3. 장기 배치

- `jobs/trends.py`
  - 레이더/CCTV 데이터를 연, 월, 일, 시간 단위 차트용 테이블로 집계합니다.
  - 대상 테이블: `line_chart_year`, `line_chart_month`, `line_chart_day`, `line_chart_hour`

- `jobs/radar_heatmap.py`
  - 레이더 위치 데이터를 100x100 grid로 나눠 히트맵 집계를 생성합니다.
  - 고도 필터는 `1000`, `3000`, `5000`m 기준을 사용합니다.
  - 대상 테이블: `long_term_radar_heatmap`

- `jobs/cctv_angle.py`
  - CCTV 각도 관련 장기 분석 데이터를 생성합니다.

## 스케줄링

`main.py`는 파이프라인 스케줄러 역할을 합니다.

- 시작 시 장기 배치 1회 실행
- 시작 시 단기 집계 1회 실행
- 매일 `02:00` 장기 배치 실행
- 매 `CCTV_SHORT_AGG_INTERVAL_MINUTES`분마다 단기 집계 실행

## 디렉토리 구조

```text
data-pipeline/
├─ common/               # 공통 설정, 스키마, Spark 세션 유틸
├─ jobs/                 # 배치/적재 작업
├─ radar/streaming/      # 레이더 스트리밍 작업
├─ tests/                # 파이프라인 테스트
├─ utils/                # DB, 스키마 보조 유틸
├─ checkpoints/          # 스트리밍 체크포인트
├─ main.py               # 스케줄러 진입점
├─ requirements.txt      # Python 의존성
└─ Dockerfile
```

## 주요 파일

- `main.py`: 배치 스케줄러
- `jobs/cctv_ingest.py`: CCTV 탐지 이벤트 적재
- `jobs/cctv_short_agg.py`: 단기 CCTV 요약 집계
- `jobs/radar_heatmap.py`: 레이더 히트맵 집계
- `jobs/trends.py`: 시계열 차트 집계
- `radar/streaming/coordinate_transformer.py`: 레이더 좌표 변환
- `radar/streaming/hdfs_archiver.py`: 레이더 HDFS 적재
- `common/`: 공통 환경설정, schema, Spark session 정의

## 환경 변수

| 이름 | 설명 | 비고 |
| --- | --- | --- |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka 연결 정보 | 스트리밍 작업 공통 사용 |
| `KAFKA_RADAR_TOPIC` | 레이더 원시 이벤트 토픽 | 입력 토픽 |
| `KAFKA_RADAR_TRANSFORMED_TOPIC` | 좌표 변환 레이더 토픽 | 출력 토픽 |
| `KAFKA_DETECTION_TOPIC` | CCTV 탐지 이벤트 토픽 | 입력 토픽 |
| `HDFS_NAMENODE_URL` | HDFS NameNode 주소 | HDFS 적재 작업에서 사용 |
| `HDFS_RADAR_PATH` | 레이더 저장 경로 | 환경별 스토리지 경로 |
| `HDFS_VIDEO_PATH` | CCTV 저장 경로 | 환경별 스토리지 경로 |
| `SPARK_MASTER` | Spark master 주소 | 클러스터 구성에 따라 달라짐 |
| `SPARK_DRIVER_MEMORY` | Spark driver memory | 실행 환경별 튜닝 대상 |
| `SPARK_EXECUTOR_MEMORY` | Spark executor memory | 실행 환경별 튜닝 대상 |
| `CHECKPOINT_RADAR_PATH` | 레이더 체크포인트 경로 | 스트리밍 복구용 |
| `CHECKPOINT_VIDEO_PATH` | CCTV 체크포인트 경로 | 스트리밍 복구용 |
| `POSTGRES_HOST` | PostgreSQL host | DB 연결 정보 |
| `POSTGRES_PORT` | PostgreSQL port | DB 연결 정보 |
| `POSTGRES_DB` | PostgreSQL DB 이름 | DB 연결 정보 |
| `POSTGRES_USER` | PostgreSQL 사용자 | 민감 정보 |
| `POSTGRES_PASSWORD` | PostgreSQL 비밀번호 | 민감 정보 |
| `CCTV_SHORT_AGG_INTERVAL_MINUTES` | 단기 집계 주기 | 스케줄링 설정 |
| `RADAR_BASE_LATITUDE` | 레이더 기준 위도 | 좌표 변환 기준값 |
| `RADAR_BASE_LONGITUDE` | 레이더 기준 경도 | 좌표 변환 기준값 |
| `TZ` | 타임존 | 공통 런타임 설정 |

실제 값은 `.env` 또는 `.env.example`에서 관리합니다.

## 실행 방법

### Python 스케줄러 실행

```bash
cd data-pipeline
pip install -r requirements.txt
python main.py
```

### CCTV 스트리밍 적재 실행

```bash
cd data-pipeline
python -m jobs.cctv_ingest
```

### 레이더 좌표 변환 실행

```bash
cd data-pipeline
python -m radar.streaming.coordinate_transformer
```

### 레이더 HDFS 적재 실행

```bash
cd data-pipeline
python -m radar.streaming.hdfs_archiver
```

### Docker 실행

Docker 컨테이너는 기본적으로 `entrypoint.sh`를 통해 cron 기반 장기 배치를 수행합니다.

```bash
docker build -t birdybuddy-data-pipeline ./data-pipeline
docker run --env-file ./data-pipeline/.env birdybuddy-data-pipeline
```

## 참고 문서

- `common/README.md`: 공통 설정과 schema
- `radar/README.md`: 레이더 스트리밍 모듈 상세

## 문서화 포인트

- 이 디렉토리는 단일 작업이 아니라 "스트리밍 적재 + 단기 집계 + 장기 배치"를 함께 담고 있습니다.
- 실시간 UI에서 쓰는 데이터와 장기 분석 데이터가 모두 여기서 가공됩니다.
- Kafka, HDFS, PostgreSQL, Spark가 모두 연결되는 허브 역할의 디렉토리입니다.
