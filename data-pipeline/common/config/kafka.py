"""Kafka 설정"""

import os
from dataclasses import dataclass

from common.config.base import load_environment_once

load_environment_once()

# TODO : Kafka 담당자의 추가 설정 필요. (예: 보안, 파티션, 레플리카 등)
@dataclass(frozen=True)
class KafkaConfig:
    BOOTSTRAP_SERVERS: str = os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9094")
    RADAR_TOPIC: str = os.getenv("KAFKA_RADAR_TOPIC", "radar.events")
    RADAR_TRANSFORMED_TOPIC: str = os.getenv("KAFKA_RADAR_TRANSFORMED_TOPIC", "radar.transformed")
    # Keep consuming the legacy CCTV topic while the sender/backend still publish bird-detection.
    VIDEO_TOPIC: str = os.getenv(
        "KAFKA_DETECTION_TOPIC",
        os.getenv("KAFKA_VIDEO_TOPIC", "video.events"),
    )


kafka_config = KafkaConfig()
