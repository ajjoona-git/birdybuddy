"""레이더 센서 설정"""

import os

from common.config.base import load_environment_once

load_environment_once()


# 레이더 센서 기준점 좌표
# TODO 멀티캠퍼스 위경도로 default값 설정해놓음. 추후 삭제 필요.
RADAR_BASE_LATITUDE = float(os.getenv("RADAR_BASE_LATITUDE", "37.498"))
RADAR_BASE_LONGITUDE = float(os.getenv("RADAR_BASE_LONGITUDE", "127.027"))
