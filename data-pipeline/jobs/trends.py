"""
line_chart_{year|month|day|hour} 집계 잡

- YEAR  : 전체 데이터, 연도별 집계
- MONTH : 최근 12개월, 월별 집계
- DAY   : 최근 30일, 일별 집계
- HOUR  : 최근 24시간, 시간별 집계
"""
import os
import logging
from datetime import datetime, timedelta

from pyspark.sql import SparkSession, DataFrame
from pyspark.sql import functions as F

from utils.db import overwrite_table
from utils.schemas import RADAR_SCHEMA, CCTV_SCHEMA

logger = logging.getLogger(__name__)

_HDFS_RADAR = os.getenv("HDFS_NAMENODE_URL", "hdfs://namenode:9000") + \
              os.getenv("HDFS_RADAR_PATH", "/data/radar")
_HDFS_VIDEO = os.getenv("HDFS_NAMENODE_URL", "hdfs://namenode:9000") + \
              os.getenv("HDFS_VIDEO_PATH", "/data/video")


def _read_radar(spark: SparkSession) -> DataFrame:
    return spark.read.csv(_HDFS_RADAR, header=True, schema=RADAR_SCHEMA) \
        .withColumn("ts", F.to_timestamp("timestamp"))


def _read_cctv(spark: SparkSession) -> DataFrame:
    return spark.read.csv(_HDFS_VIDEO, header=True, schema=CCTV_SCHEMA) \
        .withColumn("ts", F.to_timestamp("timestamp")) \
        .filter(F.col("class_id") == F.lit(0))


def _yearly(df: DataFrame, sensor: str) -> DataFrame:
    return df.groupBy(F.year("ts").alias("year")) \
        .agg(F.count("*").alias("bird_count")) \
        .withColumn("sensor_type", F.lit(sensor))


def _monthly(df: DataFrame, sensor: str, cutoff: datetime) -> DataFrame:
    return df.filter(F.col("ts") >= F.lit(cutoff)) \
        .groupBy(F.year("ts").alias("year"), F.month("ts").alias("month")) \
        .agg(F.count("*").alias("bird_count")) \
        .withColumn("sensor_type", F.lit(sensor))


def _daily(df: DataFrame, sensor: str, cutoff: datetime) -> DataFrame:
    return df.filter(F.col("ts") >= F.lit(cutoff)) \
        .groupBy(
            F.year("ts").alias("year"),
            F.month("ts").alias("month"),
            F.dayofmonth("ts").alias("day"),
        ).agg(F.count("*").alias("bird_count")) \
        .withColumn("sensor_type", F.lit(sensor))


def _hourly(df: DataFrame, sensor: str, cutoff: datetime) -> DataFrame:
    return df.filter(F.col("ts") >= F.lit(cutoff)) \
        .groupBy(
            F.year("ts").alias("year"),
            F.month("ts").alias("month"),
            F.dayofmonth("ts").alias("day"),
            F.hour("ts").alias("hour"),
        ).agg(F.count("*").alias("bird_count")) \
        .withColumn("sensor_type", F.lit(sensor))


def run(spark: SparkSession) -> None:
    now          = datetime.now()
    cutoff_month = now - timedelta(days=365)
    cutoff_day   = now - timedelta(days=30)
    cutoff_hour  = now - timedelta(hours=24)

    radar = _read_radar(spark)
    cctv  = _read_cctv(spark)

    # ── YEAR ──────────────────────────────────────────────────────────────
    year_df = _yearly(radar, "RADAR").unionByName(_yearly(cctv, "CCTV")) \
        .select("year", "bird_count", "sensor_type")
    overwrite_table(year_df, "line_chart_year")
    logger.info("line_chart_year 완료")

    # ── MONTH ─────────────────────────────────────────────────────────────
    month_df = _monthly(radar, "RADAR", cutoff_month).unionByName(
               _monthly(cctv,  "CCTV",  cutoff_month)) \
        .select("year", "month", "bird_count", "sensor_type")
    overwrite_table(month_df, "line_chart_month")
    logger.info("line_chart_month 완료")

    # ── DAY ───────────────────────────────────────────────────────────────
    day_df = _daily(radar, "RADAR", cutoff_day).unionByName(
             _daily(cctv,  "CCTV",  cutoff_day)) \
        .select("year", "month", "day", "bird_count", "sensor_type")
    overwrite_table(day_df, "line_chart_day")
    logger.info("line_chart_day 완료")

    # ── HOUR ──────────────────────────────────────────────────────────────
    hour_df = _hourly(radar, "RADAR", cutoff_hour).unionByName(
              _hourly(cctv,  "CCTV",  cutoff_hour)) \
        .select("year", "month", "day", "hour", "bird_count", "sensor_type")
    overwrite_table(hour_df, "line_chart_hour")
    logger.info("line_chart_hour 완료")
