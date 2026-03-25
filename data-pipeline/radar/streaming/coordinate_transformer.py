"""
레이더 좌표 변환 스트리밍

Kafka radar.raw 토픽에서 실시간 레이더 데이터를 읽어
구면 좌표계(방위각, 피치각, 거리)를 2D 평면 좌표(x, y)로 변환 후
Kafka radar.transformed 토픽으로 produce합니다.

Consumer Group: spark-radar-transformer

변환 공식:
    x = range * cos(elevation) * sin(azimuth)
    y = range * cos(elevation) * cos(azimuth)

실행방법:
    cd data-pipeline
    python -m radar.streaming.coordinate_transformer


의사결정:
watermark는 2분으로 설정하여 최대 2분 지연된 데이터까지 허용합니다.
checkpointing은 Kafka 스트림의 상태를 안정적으로 관리하기 위해 사용하며, 장애 발생 시 재처리를 방지합니다.
trigger는 1초로 설정하여 실시간성을 유지하면서도 시스템 부하를 관리합니다.

"""

import os
import sys

from pyspark.sql import SparkSession
from pyspark.sql.functions import col, from_json, to_json, struct, sin, cos, radians, to_timestamp


# common 모듈 import를 위한 경로 추가
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))

from common.config import kafka_config, spark_config
from common.spark_session import get_streaming_spark_session
from common.schemas import RADAR_RAW_SCHEMA

# 스트리밍 설정
TRIGGER_INTERVAL = "1 second"
WATERMARK_DELAY = "2 minutes"
CHECKPOINT_SUBDIR = "coordinate_transformer"


def create_spark_session() -> SparkSession:
    """좌표 변환용 Spark 세션 생성"""
    checkpoint_path = os.path.join(
        spark_config.CHECKPOINT_RADAR_PATH,
        CHECKPOINT_SUBDIR
    )
    return get_streaming_spark_session(
        app_name="RadarCoordinateTransformer",
        checkpoint_path=checkpoint_path,
    )


def run_coordinate_transformer(spark: SparkSession):
    """
    Kafka에서 레이더 데이터를 읽어 구면좌표 → 2D 평면좌표 변환 후 Kafka로 produce
    """
    # Kafka 소스에서 스트림 읽기
    kafka_df = (
        spark.readStream
        .format("kafka")
        .option("kafka.bootstrap.servers", kafka_config.BOOTSTRAP_SERVERS)
        .option("subscribe", kafka_config.RADAR_TOPIC)
        .option("kafka.group.id", kafka_config.GROUP_RADAR_TRANSFORMER)
        .option("startingOffsets", "latest") # 최신 데이터부터 읽음.
        .option("failOnDataLoss", "false") # Kafka 토픽에 데이터가 없거나 손실된 경우에도 스트림이 실패하지 않도록 설정
        .load()
    )

    # JSON 파싱 및 스키마 적용
    parsed_df = (
        kafka_df
        .selectExpr("CAST(value AS STRING) as json_str")
        .select(from_json(col("json_str"), RADAR_RAW_SCHEMA).alias("data"))
        .select("data.*") # 내부 필드 펼침.
    )

    # timestamp 문자열을 TimestampType으로 변환 후 Watermark 적용
    # 2분 지연 데이터까지 허용
    watermarked_df = (
        parsed_df
        .withColumn("event_time", to_timestamp(col("timestamp")))
        .withWatermark("event_time", WATERMARK_DELAY)
    )

    # 구면 좌표계 → 2D 평면 좌표계 변환
    # x = range * cos(elevation) * sin(azimuth)
    # y = range * cos(elevation) * cos(azimuth)
    transformed_df = (
        watermarked_df
        .withColumn("azimuth_rad", radians(col("azimuth")))
        .withColumn("elevation_rad", radians(col("elevation")))
        .withColumn(
            "x",
            col("range") * cos(col("elevation_rad")) * sin(col("azimuth_rad"))
        )
        .withColumn(
            "y",
            col("range") * cos(col("elevation_rad")) * cos(col("azimuth_rad"))
        )
        .drop("azimuth_rad", "elevation_rad", "event_time")
    )

    # Kafka로 produce할 JSON 생성 (RADAR_TRANSFORMED_SCHEMA 기준)
    output_df = (
        transformed_df
        .select(
            col("track_id").cast("string").alias("key"),
            to_json(struct(
                col("sensor_id"),
                col("track_id"),
                col("x"),
                col("y"),
                col("altitude"),
            )).alias("value")
        )
    )

    # 체크포인트 경로
    checkpoint_path = os.path.join(
        spark_config.CHECKPOINT_RADAR_PATH,
        CHECKPOINT_SUBDIR
    )

    # Kafka로 스트리밍 쓰기
    query = (
        output_df.writeStream
        .format("kafka")
        .option("kafka.bootstrap.servers", kafka_config.BOOTSTRAP_SERVERS)
        .option("topic", kafka_config.RADAR_TRANSFORMED_TOPIC)
        .option("checkpointLocation", checkpoint_path)
        .trigger(processingTime=TRIGGER_INTERVAL)
        .outputMode("append")
        .start()
    )

    print(f"RadarCoordinateTransformer 시작")
    print(f"  - Input: {kafka_config.BOOTSTRAP_SERVERS}/{kafka_config.RADAR_TOPIC}")
    print(f"  - Output: {kafka_config.BOOTSTRAP_SERVERS}/{kafka_config.RADAR_TRANSFORMED_TOPIC}")
    print(f"  - Checkpoint: {checkpoint_path}")
    print(f"  - Trigger: {TRIGGER_INTERVAL}")
    print(f"  - Watermark: {WATERMARK_DELAY}")
    print(f"  - 변환: 구면좌표(azimuth, elevation, range) → 2D(x, y)")

    # 스트림 종료까지 대기
    query.awaitTermination()


def main():
    """메인 엔트리포인트"""
    spark = create_spark_session()
    try:
        run_coordinate_transformer(spark)
    except KeyboardInterrupt:
        print("사용자 중단 (Ctrl+C)")
    finally:
        spark.stop()


if __name__ == "__main__":
    main()
