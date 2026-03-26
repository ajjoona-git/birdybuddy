"""
data-pipeline 공통 스키마 모듈
Kafka 메시지 및 DataFrame 스키마 정의
"""

from pyspark.sql.types import (
    StructType,
    StructField,
    IntegerType,
    DoubleType,
    StringType,
    ArrayType,
)


# ============================================================
# 레이더 원시 데이터 스키마 (Kafka radar.events)
# mock_radar.py 발행 메시지와 동일한 필드명 유지
# ============================================================
RADAR_RAW_SCHEMA = StructType([
    StructField("sensor_id", IntegerType(), False),
    StructField("track_id", IntegerType(), True),
    StructField("timestamp", StringType(), False),           # ISO 8601 문자열
    StructField("azimuth", DoubleType(), False),             # 방위각 (도, 0~360)
    StructField("elevation", DoubleType(), True),            # 피치각 (도)
    StructField("range", DoubleType(), False),               # 거리 (m)
    StructField("velocity", DoubleType(), True),             # 속도 (m/s)
    StructField("heading", DoubleType(), True),              # 진행 방향 (도)
    StructField("altitude", DoubleType(), True),             # 고도 (m)
    StructField("snr", DoubleType(), True),                  # 신호대잡음비
    StructField("latitude", DoubleType(), True),             # 위도
    StructField("longitude", DoubleType(), True),            # 경도
    StructField("target_speed_direction", IntegerType(), True),  # 0: 멀어짐, 1: 접근
    StructField("target_class", IntegerType(), True),        # 목표 분류 코드
    StructField("target_threat", IntegerType(), True),       # 위협도 코드
    StructField("alert_time", DoubleType(), True),           # 경보 시간/잔여 시간 (초)
])


# ============================================================
# 레이더 변환 데이터 스키마 (Kafka radar.transformed)
# 구면좌표 → 2D 평면좌표 변환 결과
# raw 필드명과의 일관성을 위해 공통 컬럼명 유지
# ============================================================
RADAR_TRANSFORMED_SCHEMA = StructType([
    StructField("sensor_id", IntegerType(), False),
    StructField("track_id", IntegerType(), True),
    StructField("timestamp", StringType(), False),           # ISO 8601 문자열
    StructField("x", DoubleType(), False),                   # 2D X 좌표 (m)
    StructField("y", DoubleType(), False),                   # 2D Y 좌표 (m)
    StructField("altitude", DoubleType(), True),             # 고도 (m)
])


# ============================================================
# CCTV 이벤트 스키마 (Kafka bird.detection)
# YOLO 서버가 조류 이벤트 발생 시 발행하는 메시지 구조
# ============================================================
VIDEO_EVENT_SCHEMA = StructType([
    StructField("cam_id", IntegerType(), False),
    StructField("timestamp", StringType(), False),           # ISO 8601 문자열
    StructField("s3_path", StringType(), True),              # MinIO 경로
    StructField("detections", ArrayType(StructType([
        StructField("class_id", IntegerType(), True),        # 0 = bird
        StructField("x_center", DoubleType(), True),         # 정규화 좌표 (0~1)
        StructField("y_center", DoubleType(), True),
        StructField("width", DoubleType(), True),
        StructField("height", DoubleType(), True),
    ])), True),
])
