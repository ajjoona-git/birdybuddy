"""
data-pipeline 공통 모듈

사용 예시:
    from common import kafka_config, spark_config
    from common.schemas import RADAR_RAW_SCHEMA
"""

from common.config import (
    kafka_config,
    hdfs_config,
    postgres_config,
    spark_config,
    KafkaConfig,
    HDFSConfig,
    PostgresConfig,
    SparkConfig,
    RADAR_BASE_LATITUDE,
    RADAR_BASE_LONGITUDE,
)
from common.spark_session import create_spark_session, get_streaming_spark_session
from common.schemas import (
    RADAR_RAW_SCHEMA,
    RADAR_TRANSFORMED_SCHEMA,
    VIDEO_EVENT_SCHEMA,
)

__all__ = [
    # Config instances
    "kafka_config",
    "hdfs_config",
    "postgres_config",
    "spark_config",
    # Config classes
    "KafkaConfig",
    "HDFSConfig",
    "PostgresConfig",
    "SparkConfig",
    # Radar base coordinates
    "RADAR_BASE_LATITUDE",
    "RADAR_BASE_LONGITUDE",
    # Spark session helpers
    "create_spark_session",
    "get_streaming_spark_session",
    # Schemas
    "RADAR_RAW_SCHEMA",
    "RADAR_TRANSFORMED_SCHEMA",
    "VIDEO_EVENT_SCHEMA",
]
