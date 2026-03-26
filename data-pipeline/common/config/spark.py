"""Spark 설정"""

import os
from dataclasses import dataclass

from common.config.base import load_environment_once

load_environment_once()


@dataclass(frozen=True)
class SparkConfig:
    MASTER: str = os.getenv("SPARK_MASTER", "local[*]")
    DRIVER_MEMORY: str = os.getenv("SPARK_DRIVER_MEMORY", "2g")
    EXECUTOR_MEMORY: str = os.getenv("SPARK_EXECUTOR_MEMORY", "2g")
    CORES_MAX: str = os.getenv("SPARK_CORES_MAX", "1")
    EXECUTOR_CORES: str = os.getenv("SPARK_EXECUTOR_CORES", "1")

    CHECKPOINT_RADAR_PATH: str = os.getenv("CHECKPOINT_RADAR_PATH", "./checkpoints/radar")
    CHECKPOINT_VIDEO_PATH: str = os.getenv("CHECKPOINT_VIDEO_PATH", "./checkpoints/video")

    # 직접 Scala 코드를 작성하지 않아도 Spark 패키지 호환성 위해 binary version이 필요하다.
    SCALA_VERSION: str = os.getenv("SCALA_VERSION", "2.13")
    SPARK_VERSION: str = os.getenv("SPARK_VERSION", "4.0.2")
    KAFKA_CONNECTOR_VERSION: str = os.getenv("KAFKA_CONNECTOR_VERSION", "4.0.2")
    EXTRA_PACKAGES: str = os.getenv("SPARK_EXTRA_PACKAGES", "")
    MAX_CORES: str = os.getenv("SPARK_MAX_CORES", "1")
    BATCH_MAX_CORES: str = os.getenv("SPARK_BATCH_MAX_CORES", "2")

    @property
    def packages(self) -> list[str]:
        package_list = [
            f"org.apache.spark:spark-sql-kafka-0-10_{self.SCALA_VERSION}:{self.KAFKA_CONNECTOR_VERSION}",
        ]
        if self.EXTRA_PACKAGES:
            package_list.extend(p.strip() for p in self.EXTRA_PACKAGES.split(",") if p.strip())
        return package_list


spark_config = SparkConfig()
