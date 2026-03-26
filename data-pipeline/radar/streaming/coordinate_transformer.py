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

import json
import os
import sys

from pyspark.sql import SparkSession
from pyspark.sql.functions import col, from_json, sin, cos, radians, to_timestamp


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

    # Kafka producer (foreachBatch에서 배치 메시지 발행용)
    from confluent_kafka import Producer as KafkaProducer
    _producer = KafkaProducer({"bootstrap.servers": kafka_config.BOOTSTRAP_SERVERS})
    _topic = kafka_config.RADAR_TRANSFORMED_TOPIC
    _hdfs_topic = kafka_config.RADAR_TRANSFORMED_HDFS_TOPIC

    def _write_batch(batch_df, batch_id):
        """micro-batch 내 전체 track을 배열 1건으로 묶어서 Kafka에 produce (백엔드용)
        + 개별 메시지+timestamp로 HDFS 토픽에 produce (HDFS 아카이빙용)
        """
        rows = batch_df.select("sensor_id", "track_id", "timestamp", "x", "y", "altitude").collect()
        if not rows:
            return

        sensor_id = rows[0]["sensor_id"]
        tracks = [
            {
                "track_id": r["track_id"],
                "x": r["x"],
                "y": r["y"],
                "altitude": r["altitude"],
            }
            for r in rows
        ]
        # 백엔드용 배치 메시지
        message = json.dumps({"sensor_id": sensor_id, "tracks": tracks})
        _producer.produce(_topic, value=message.encode("utf-8"))

        # HDFS 아카이빙용 개별 메시지 (timestamp 포함)
        for r in rows:
            hdfs_message = json.dumps({
                "sensor_id": r["sensor_id"],
                "track_id": r["track_id"],
                "timestamp": str(r["timestamp"]),
                "x": r["x"],
                "y": r["y"],
                "altitude": r["altitude"],
            })
            _producer.produce(_hdfs_topic, value=hdfs_message.encode("utf-8"))

        _producer.flush()

    # 체크포인트 경로
    checkpoint_path = os.path.join(
        spark_config.CHECKPOINT_RADAR_PATH,
        CHECKPOINT_SUBDIR
    )

    # foreachBatch로 배치 단위 Kafka 발행
    query = (
        transformed_df.writeStream
        .foreachBatch(_write_batch)
        .option("checkpointLocation", checkpoint_path)
        .trigger(processingTime=TRIGGER_INTERVAL)
        .start()
    )

    print("RadarCoordinateTransformer 시작")
    print(f"  - Input: {kafka_config.BOOTSTRAP_SERVERS}/{kafka_config.RADAR_TOPIC}")
    print(f"  - Output: {kafka_config.BOOTSTRAP_SERVERS}/{kafka_config.RADAR_TRANSFORMED_TOPIC}")
    print(f"  - Checkpoint: {checkpoint_path}")
    print(f"  - Trigger: {TRIGGER_INTERVAL}")
    print(f"  - Watermark: {WATERMARK_DELAY}")
    print("  - 변환: 구면좌표(azimuth, elevation, range) → 2D(x, y)")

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
