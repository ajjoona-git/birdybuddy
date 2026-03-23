# common 모듈

#TODO : 작업 전달/공유용이니 수정사항이 생기면 그냥 삭제하셔도 됩니다.

data-pipeline 전체에서 공유하는 설정, 스키마, 헬퍼 함수.

## 구조

```
common/
├── __init__.py
├── config/
│   ├── __init__.py
│   ├── kafka.py
│   ├── hdfs.py
│   ├── spark.py
│   ├── postgres.py
│   └── radar.py
├── schemas.py
├── spark_session.py
└── README.md
```

## 사용법

```python
from common import kafka_config, spark_config, RADAR_RAW_SCHEMA
```

---

## config/

### kafka.py

| 속성 | 환경변수 | 기본값 |
|------|---------|--------|
| `BOOTSTRAP_SERVERS` | `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9094` |
| `RADAR_TOPIC` | `KAFKA_RADAR_TOPIC` | `radar.events` |
| `RADAR_TRANSFORMED_TOPIC` | `KAFKA_RADAR_TRANSFORMED_TOPIC` | `radar.transformed` |
| `DETECTION_TOPIC` | `KAFKA_DETECTION_TOPIC` | `bird.detection` |

### hdfs.py

| 속성 | 환경변수 | 기본값 |
|------|---------|--------|
| `NAMENODE_URL` | `HDFS_NAMENODE_URL` | `hdfs://localhost:9000` |
| `RADAR_PATH` | `HDFS_RADAR_PATH` | `/data/radar` |
| `VIDEO_PATH` | `HDFS_VIDEO_PATH` | `/data/video` |

### spark.py

| 속성 | 환경변수 | 기본값 |
|------|---------|--------|
| `MASTER` | `SPARK_MASTER` | `local[*]` |
| `DRIVER_MEMORY` | `SPARK_DRIVER_MEMORY` | `2g` |
| `EXECUTOR_MEMORY` | `SPARK_EXECUTOR_MEMORY` | `2g` |
| `CHECKPOINT_RADAR_PATH` | `CHECKPOINT_RADAR_PATH` | `./checkpoints/radar` |
| `CHECKPOINT_VIDEO_PATH` | `CHECKPOINT_VIDEO_PATH` | `./checkpoints/video` |
| `SCALA_VERSION` | `SCALA_VERSION` | `2.13` |
| `SPARK_VERSION` | `SPARK_VERSION` | `4.0.2` |
| `KAFKA_CONNECTOR_VERSION` | `KAFKA_CONNECTOR_VERSION` | `4.0.2` |
| `EXTRA_PACKAGES` | `SPARK_EXTRA_PACKAGES` | `` |

### postgres.py

| 속성 | 환경변수 | 기본값 |
|------|---------|--------|
| `HOST` | `POSTGRES_HOST` | `localhost` |
| `PORT` | `POSTGRES_PORT` | `5432` |
| `DB` | `POSTGRES_DB` | `birdstrike` |
| `USER` | `POSTGRES_USER` | `postgres` |
| `PASSWORD` | `POSTGRES_PASSWORD` | `` |

### radar.py

| 상수 | 환경변수 | 기본값 |
|------|---------|--------|
| `RADAR_BASE_LATITUDE` | `RADAR_BASE_LATITUDE` | `37.498` |
| `RADAR_BASE_LONGITUDE` | `RADAR_BASE_LONGITUDE` | `127.027` |

---

## schemas.py

### RADAR_RAW_SCHEMA (radar.events)

| 필드 | 타입 | Nullable |
|------|------|----------|
| `sensor_id` | Integer | No |
| `track_id` | Integer | Yes |
| `timestamp` | String | No |
| `azimuth` | Double | No |
| `elevation` | Double | Yes |
| `range` | Double | No |
| `velocity` | Double | Yes |
| `heading` | Double | Yes |
| `altitude` | Double | Yes |
| `snr` | Double | Yes |
| `latitude` | Double | Yes |
| `longitude` | Double | Yes |
| `target_speed_direction` | Integer | Yes |
| `target_class` | Integer | Yes |
| `target_threat` | Integer | Yes |
| `alert_time` | Double | Yes |

### RADAR_TRANSFORMED_SCHEMA (radar.transformed)

| 필드 | 타입 | Nullable |
|------|------|----------|
| `sensor_id` | Integer | No |
| `track_id` | Integer | Yes |
| `x` | Double | No |
| `y` | Double | No |
| `altitude` | Double | Yes |

**좌표 변환:**
```
x = range × cos(elevation) × sin(azimuth)
y = range × cos(elevation) × cos(azimuth)
```

---

## .env 예시

```bash
KAFKA_BOOTSTRAP_SERVERS=<your-kafka-bootstrap-server>
KAFKA_RADAR_TOPIC=radar.events
KAFKA_RADAR_TRANSFORMED_TOPIC=radar.transformed
KAFKA_DETECTION_TOPIC=bird.detection
HDFS_NAMENODE_URL=<your-hdfs-url>
HDFS_RADAR_PATH=/data/radar
HDFS_VIDEO_PATH=/data/video
SPARK_MASTER=<your-spark-master-url>
SPARK_DRIVER_MEMORY=2g
SPARK_EXECUTOR_MEMORY=2g
CHECKPOINT_RADAR_PATH=./checkpoints/radar
CHECKPOINT_VIDEO_PATH=./checkpoints/video
SCALA_VERSION=2.13
SPARK_VERSION=4.0.2
KAFKA_CONNECTOR_VERSION=4.0.2
SPARK_EXTRA_PACKAGES=
POSTGRES_HOST=<your-postgres-host>
POSTGRES_PORT=5432
POSTGRES_DB=<your-db-name>
POSTGRES_USER=<your-db-user>
POSTGRES_PASSWORD=<set-in-local-env-only>
RADAR_BASE_LATITUDE=37.498 # 멀캠
RADAR_BASE_LONGITUDE=127.027 # 멀캠
```
