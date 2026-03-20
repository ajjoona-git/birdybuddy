# Radar Streaming Module

레이더 데이터 실시간 스트리밍 처리 모듈입니다.

## 모듈 구성

| 모듈 | 설명 | Input | Output |
|------|------|-------|--------|
| `coordinate_transformer` | 구면좌표 → 2D 평면좌표 변환 | `radar.raw` (Kafka) | `radar.transformed` (Kafka) |
| `hdfs_archiver` | 원시 데이터 HDFS 적재 | `radar.raw` (Kafka) | HDFS Parquet |

## 환경 설정

### 1. 환경 변수 설정

```bash
cd data-pipeline
cp .env.example .env
```

`.env` 파일을 환경에 맞게 수정합니다:

### 2. 의존성 설치

```bash
pip install -r requirements.txt
```

## 실행 방법

**반드시 `data-pipeline` 디렉토리에서 실행해야 합니다.**

```bash
cd data-pipeline
```

### Coordinate Transformer 실행

```bash
python -m radar.streaming.coordinate_transformer
```

### HDFS Archiver 실행

```bash
python -m radar.streaming.hdfs_archiver
```

## 테스트 시나리오

### 1. Coordinate Transformer 테스트

| Given | When | Then |
|-------|------|------|
| Kafka 브로커와 Spark 스트리밍 환경이 구성되어 있음 | `python -m radar.streaming.coordinate_transformer` 실행 | `radar.raw` 토픽 메시지를 읽어 좌표 변환 후 `radar.transformed` 토픽으로 발행되어야 함 |

**검증 방법:**

```bash
# 1. radar.raw 토픽에 테스트 데이터 produce
kafka-console-producer.sh --broker-list localhost:9094 --topic radar.raw
# 입력 예시:
# {"sensor_id":"RADAR-001","track_id":"T001","azimuth":45.0,"elevation":10.0,"range":1000.0,"altitude":500.0,"timestamp":"2024-01-01T12:00:00"}

# 2. radar.transformed 토픽에서 변환된 데이터 확인
kafka-console-consumer.sh --bootstrap-server localhost:9094 --topic radar.transformed --from-beginning
# 예상 출력: {"sensor_id":"RADAR-001","track_id":"T001","x":696.36,"y":696.36,"altitude":500.0}
```

**좌표 변환 공식:**
```
x = range * cos(elevation) * sin(azimuth)
y = range * cos(elevation) * cos(azimuth)
```

### 2. HDFS Archiver 테스트

| Given | When | Then |
|-------|------|------|
| Kafka 브로커와 HDFS, Spark 스트리밍 환경이 구성되어 있음 | `python -m radar.streaming.hdfs_archiver` 실행 | `radar.raw` 토픽 메시지를 읽어 HDFS `radar/raw` 경로에 Parquet 형식으로 적재되어야 함 |

**검증 방법:**

```bash
# 1. radar.raw 토픽에 테스트 데이터 produce
kafka-console-producer.sh --broker-list localhost:9094 --topic radar.raw
# 입력 예시:
# {"sensor_id":"RADAR-001","track_id":"T001","azimuth":45.0,"elevation":10.0,"range":1000.0,"altitude":500.0,"timestamp":"2024-01-01T12:00:00"}

# 2. HDFS에서 Parquet 파일 확인
hdfs dfs -ls /data/radar/raw/year=2024/month=1/day=1/hour=12/

# 3. Parquet 데이터 내용 확인 (pyspark 사용)
pyspark
>>> df = spark.read.parquet("hdfs://namenode:9000/data/radar/raw")
>>> df.show()
```

### 3. Watermark 지연 처리 테스트

| Given | When | Then |
|-------|------|------|
| 지연 데이터가 포함된 레이더 이벤트가 유입됨 | coordinate transformer가 스트림을 처리함 | 최대 2분 지연 데이터까지 watermark 범위 내에서 처리되어야 함 |

**검증 방법:**

```bash
# 1. 현재 시간보다 1분 전 timestamp를 가진 데이터 produce
# (2분 이내이므로 정상 처리됨)
{"sensor_id":"RADAR-001","track_id":"T001","azimuth":45.0,"elevation":10.0,"range":1000.0,"altitude":500.0,"timestamp":"<1분 전 시간>"}

# 2. 현재 시간보다 3분 전 timestamp를 가진 데이터 produce
# (2분 초과이므로 drop됨)
{"sensor_id":"RADAR-001","track_id":"T002","azimuth":45.0,"elevation":10.0,"range":1000.0,"altitude":500.0,"timestamp":"<3분 전 시간>"}

# 3. radar.transformed 토픽에서 T001만 출력되는지 확인
kafka-console-consumer.sh --bootstrap-server localhost:9094 --topic radar.transformed --from-beginning
```

### 4. Checkpoint 기반 재시작 테스트

| Given | When | Then |
|-------|------|------|
| 스트리밍 작업 실행 중 장애 또는 재시작 상황이 발생함 | checkpoint 기반으로 작업 재실행 | 기존 checkpoint를 활용해 중복 처리/유실을 최소화하며 재시작되어야 함 |

**검증 방법:**

```bash
# 1. coordinate_transformer 실행
python -m radar.streaming.coordinate_transformer

# 2. 테스트 데이터 produce (track_id: T001 ~ T005)
# 3. Ctrl+C로 작업 중단

# 4. checkpoint 디렉토리 확인
ls ./checkpoints/radar/coordinate_transformer/

# 5. 작업 재시작
python -m radar.streaming.coordinate_transformer

# 6. 추가 데이터 produce (track_id: T006 ~ T010)

# 7. radar.transformed 토픽에서 중복 없이 모든 데이터 확인
kafka-console-consumer.sh --bootstrap-server localhost:9094 --topic radar.transformed --from-beginning
# T001 ~ T010 모두 정확히 1번씩만 출력되어야 함
```

## 설정값

### Coordinate Transformer

| 설정 | 값 | 설명 |
|------|-----|------|
| Trigger Interval | 1 second | 마이크로 배치 처리 주기 |
| Watermark Delay | 2 minutes | 지연 데이터 허용 시간 |
| Consumer Group | spark-radar-transformer | Kafka Consumer Group ID |

### HDFS Archiver

| 설정 | 값 | 설명 |
|------|-----|------|
| Trigger Interval | 10 seconds | 마이크로 배치 처리 주기 |
| Watermark Delay | 10 seconds | 지연 데이터 허용 시간 |
| Consumer Group | spark-radar-raw-archiver | Kafka Consumer Group ID |
| Partition | year/month/day/hour | HDFS 파티션 구조 |

## 트러블슈팅

### ModuleNotFoundError: No module named 'radar'

**원인:** 프로젝트 루트가 아닌 `data-pipeline` 디렉토리에서 실행해야 합니다.

**해결:**
```bash
cd data-pipeline
python -m radar.streaming.coordinate_transformer
```

### Kafka 연결 실패

**원인:** Kafka 브로커 주소가 잘못되었거나 브로커가 실행 중이 아닙니다.

**해결:**
1. `.env` 파일의 `KAFKA_BOOTSTRAP_SERVERS` 확인
2. Kafka 브로커 실행 상태 확인: `docker ps | grep kafka`

### HDFS 연결 실패

**원인:** HDFS NameNode 주소가 잘못되었거나 HDFS가 실행 중이 아닙니다.

**해결:**
1. `.env` 파일의 `HDFS_NAMENODE_URL` 확인
2. HDFS 실행 상태 확인: `hdfs dfsadmin -report`
