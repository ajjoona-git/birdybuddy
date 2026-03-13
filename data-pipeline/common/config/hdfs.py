"""HDFS 설정"""

import os
from dataclasses import dataclass

from common.config.base import load_environment_once

load_environment_once()

# TODO : HDFS 담당자의 추가 설정 필요.
@dataclass(frozen=True)
class HDFSConfig:
    NAMENODE_URL: str = os.getenv("HDFS_NAMENODE_URL", "hdfs://localhost:9000")
    RADAR_PATH: str = os.getenv("HDFS_RADAR_PATH", "/data/radar")
    VIDEO_PATH: str = os.getenv("HDFS_VIDEO_PATH", "/data/video")


hdfs_config = HDFSConfig()
