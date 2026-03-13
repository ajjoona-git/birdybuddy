"""
long_term_radar_heatmap 집계 잡

위경도를 100×100 그리드로 나누고, 고도 필터(1000 / 3000 / 5000m 이내)를 적용하여
period별(DAY/MONTH/YEAR) 셀 탐지 건수를 집계합니다.

period 기준:
  DAY   : 오늘 기준 최근 1일
  MONTH : 오늘 기준 최근 30일
  YEAR  : 오늘 기준 최근 1년
"""
import os
import logging
from datetime import datetime, timedelta

from pyspark.sql import SparkSession, DataFrame
from pyspark.sql import functions as F
from pyspark.sql.types import IntegerType

from utils.db import overwrite_table, append_table
from utils.schemas import RADAR_SCHEMA

logger = logging.getLogger(__name__)

_HDFS_RADAR = os.getenv("HDFS_NAMENODE_URL", "hdfs://namenode:9000") + \
              os.getenv("HDFS_RADAR_PATH", "/data/radar")

GRID_SIZE        = 100
ALTITUDE_FILTERS = [1000, 3000, 5000]


def _compute(
    df: DataFrame,
    agg_start: datetime,
    agg_end: datetime,
    period_type: str,
    altitude_filter: int,
) -> DataFrame | None:

    filtered = df.filter(
        (F.col("ts")       >= F.lit(agg_start))  &
        (F.col("ts")       <  F.lit(agg_end))    &
        (F.col("altitude") <= altitude_filter)   &
        F.col("latitude").isNotNull()             &
        F.col("longitude").isNotNull()
    )

    bounds = filtered.agg(
        F.min("latitude") .alias("min_lat"), F.max("latitude") .alias("max_lat"),
        F.min("longitude").alias("min_lon"), F.max("longitude").alias("max_lon"),
    ).collect()

    b = bounds[0]
    if b["min_lat"] is None or b["min_lat"] == b["max_lat"] or b["min_lon"] == b["max_lon"]:
        logger.warning("period=%s altitude<=%d: 데이터 없음 또는 범위 0, 스킵",
                       period_type, altitude_filter)
        return None

    min_lat, max_lat = b["min_lat"], b["max_lat"]
    min_lon, max_lon = b["min_lon"], b["max_lon"]
    lat_step = (max_lat - min_lat) / GRID_SIZE
    lon_step = (max_lon - min_lon) / GRID_SIZE

    return (
        filtered
        .withColumn("grid_x",
            F.least(
                F.floor((F.col("longitude") - min_lon) / lon_step).cast(IntegerType()),
                F.lit(GRID_SIZE - 1)
            ))
        .withColumn("grid_y",
            F.least(
                F.floor((F.col("latitude") - min_lat) / lat_step).cast(IntegerType()),
                F.lit(GRID_SIZE - 1)
            ))
        .groupBy("grid_x", "grid_y")
        .agg(F.count("*").alias("bird_count"))
        .withColumn("min_lat_c", F.lit(min_lat) + F.col("grid_y")       * lat_step)
        .withColumn("max_lat_c", F.lit(min_lat) + (F.col("grid_y") + 1) * lat_step)
        .withColumn("min_lon_c", F.lit(min_lon) + F.col("grid_x")       * lon_step)
        .withColumn("max_lon_c", F.lit(min_lon) + (F.col("grid_x") + 1) * lon_step)
        .select(
            F.lit(period_type)              .alias("period_type"),
            F.lit(agg_start)                .alias("agg_start"),
            F.lit(agg_end)                  .alias("agg_end"),
            F.lit(altitude_filter)          .alias("altitude_filter"),
            F.col("grid_x"),
            F.col("grid_y"),
            ((F.col("min_lat_c") + F.col("max_lat_c")) / 2).alias("center_lat"),
            ((F.col("min_lon_c") + F.col("max_lon_c")) / 2).alias("center_lon"),
            F.col("min_lat_c")              .alias("min_lat"),
            F.col("min_lon_c")              .alias("min_lon"),
            F.col("max_lat_c")              .alias("max_lat"),
            F.col("max_lon_c")              .alias("max_lon"),
            F.col("bird_count"),
        )
    )


def run(spark: SparkSession) -> None:
    now = datetime.now()

    periods = [
        ("DAY",   now - timedelta(days=1),   now),
        ("MONTH", now - timedelta(days=30),  now),
        ("YEAR",  now - timedelta(days=365), now),
    ]

    radar_df = spark.read.csv(_HDFS_RADAR, header=True, schema=RADAR_SCHEMA) \
        .withColumn("ts", F.to_timestamp("timestamp"))

    # 3 periods × 3 altitude filters = 9 조합
    first = True
    for period_type, agg_start, agg_end in periods:
        for alt_filter in ALTITUDE_FILTERS:
            result = _compute(radar_df, agg_start, agg_end, period_type, alt_filter)
            if result is None:
                continue
            if first:
                overwrite_table(result, "long_term_radar_heatmap")
                first = False
            else:
                append_table(result, "long_term_radar_heatmap")

    logger.info("long_term_radar_heatmap 완료")
