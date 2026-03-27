"""
레이더 HDFS Archiver

Kafka radar.raw 토픽에서 실시간 레이더 원시 데이터를 읽어
HDFS에 Parquet 형식으로 저장합니다.rquet 형식으로 저장합니다.

Consumer Group: spark-radar-raw-archiver

실행방법:
    cd data-pipeline
    python -m radar.streaming.hdfs_archiver
"""

import os
import sys

from pyspark.sql import SparkSession
from pyspark.sql.functions import (
    col,
    from_json,
    to_timestamp,
    year,
    month,
    dayofmonth,
    hour,
)

# common 모듈 import를 위한 경로 추가
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))

from common.config import kafka_config, hdfs_config, spark_config
from common.spark_session import get_streaming_spark_session
from common.schemas import RADAR_TRANSFORMED_SCHEMA

# 스트리밍 설정
TRIGGER_INTERVAL = "10 seconds"
WATERMARK_DELAY = "10 seconds"
CHECKPOINT_SUBDIR = "hdfs_archiver"


def create_spark_session() -> SparkSession:
    """HDFS Archiver용 Spark 세션 생성"""
    checkpoint_path = os.path.join(
        spark_config.CHECKPOINT_RADAR_PATH,
        CHECKPOINT_SUBDIR
    )
    return get_streaming_spark_session(
        app_name="birdybuddy-radar-archiver",
        checkpoint_path=checkpoint_path,
    )


def run_archiver(spark: SparkSession):
    """
    Kafka에서 레이더 데이터를 읽어 HDFS에 Parquet으로 저장하는 스트리밍 작업 실행
    """
    # Kafka 소스에서 스트림 읽기
    kafka_df = (
        spark.readStream
        .format("kafka")
        .option("kafka.bootstrap.servers", kafka_config.BOOTSTRAP_SERVERS)
        .option("subscribe", kafka_config.RADAR_TRANSFORMED_HDFS_TOPIC)
        .option("kafka.group.id", kafka_config.GROUP_RADAR_TRANSFORMED_ARCHIVER)
        .option("startingOffsets", "latest")
        .option("failOnDataLoss", "false")
        .load()
    )

    # JSON 파싱 및 스키마 적용
    parsed_df = (
        kafka_df
        .selectExpr("CAST(value AS STRING) as json_str")
        .select(from_json(col("json_str"), RADAR_TRANSFORMED_SCHEMA).alias("data"))
        .select("data.*")
        .withColumnRenamed("x", "latitude")
        .withColumnRenamed("y", "longitude")
    )

    # timestamp 컬럼 변환 및 파티션 컬럼 추가
    transformed_df = (
        parsed_df
        .withColumn("event_time", to_timestamp(col("timestamp")))
        .withColumn("year", year(col("event_time")))
        .withColumn("month", month(col("event_time")))
        .withColumn("day", dayofmonth(col("event_time")))
        .withColumn("hour", hour(col("event_time")))
        .withWatermark("event_time", WATERMARK_DELAY)
    )

    # HDFS 출력 경로
    output_path = f"{hdfs_config.NAMENODE_URL}{hdfs_config.RADAR_PATH}/raw"

    # 체크포인트 경로
    checkpoint_path = os.path.join(
        spark_config.CHECKPOINT_RADAR_PATH,
        CHECKPOINT_SUBDIR
    )

    # HDFS에 Parquet으로 스트리밍 쓰기
    query = (
        transformed_df.writeStream
        .format("parquet")
        .option("path", output_path)
        .option("checkpointLocation", checkpoint_path)
        .partitionBy("year", "month", "day", "hour")
        .trigger(processingTime=TRIGGER_INTERVAL)
        .outputMode("append")
        .start()
    )

    print("RadarHDFSArchiver 시작")
    print(f"  - Kafka: {kafka_config.BOOTSTRAP_SERVERS}/{kafka_config.RADAR_TRANSFORMED_HDFS_TOPIC}")
    print(f"  - HDFS: {output_path}")
    print(f"  - Checkpoint: {checkpoint_path}")
    print(f"  - Trigger: {TRIGGER_INTERVAL}")

    # 스트림 종료까지 대기
    query.awaitTermination()


def main():
    """메인 엔트리포인트"""
    spark = create_spark_session()
    try:
        run_archiver(spark)
    except KeyboardInterrupt:
        print("사용자 중단 (Ctrl+C)")
    finally:
        spark.stop()


if __name__ == "__main__":
    main()
