"""
angle_insight 집계 잡

카메라별로 전체 프레임 수, 조류 감지 수, 앵글 중심 오프셋을 집계합니다.

컬럼 설명:
  total_frames : cam_id별 고유 timestamp 수 (처리된 총 프레임 수)
  bird_count   : cam_id별 전체 행 수 (감지된 총 조류 객체 수)
  offset_x     : 평균 x_center 를 화면 중심(0.5) 기준 퍼센트 오프셋 → range -50 ~ 50
  offset_y     : 평균 y_center 를 화면 중심(0.5) 기준 퍼센트 오프셋 → range -50 ~ 50
"""
import os
import logging

from pyspark.sql import SparkSession
from pyspark.sql import functions as F

from utils.db import overwrite_table
from utils.schemas import CCTV_SCHEMA

logger = logging.getLogger(__name__)

_HDFS_VIDEO = os.getenv("HDFS_NAMENODE_URL", "hdfs://namenode:9000") + \
              os.getenv("HDFS_VIDEO_PATH", "/data/video")


def run(spark: SparkSession) -> None:
    df = spark.read.csv(_HDFS_VIDEO, header=True, schema=CCTV_SCHEMA) \
        .filter(F.col("class_id") == F.lit(0))

    result = (
        df.groupBy("cam_id")
        .agg(
            F.countDistinct("timestamp")        .alias("total_frames"),
            F.count("*")                        .alias("bird_count"),
            ((F.avg("x_center") - 0.5) * 100)  .alias("offset_x"),
            ((F.avg("y_center") - 0.5) * 100)  .alias("offset_y"),
        )
        .select(
            F.col("cam_id")      .alias("camera_id"),
            F.col("total_frames"),
            F.col("bird_count"),
            F.col("offset_x"),
            F.col("offset_y"),
        )
    )

    overwrite_table(result, "angle_insight")
    logger.info("angle_insight 완료")
