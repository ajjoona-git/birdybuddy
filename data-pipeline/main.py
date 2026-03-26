"""
Batch scheduler for long-term analytics and short-term CCTV summaries.
"""

import logging
import os
import time
from datetime import datetime

import schedule
from dotenv import load_dotenv
from pyspark.sql import SparkSession

from jobs import cctv_angle, cctv_short_agg, radar_heatmap, trends

load_dotenv()

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s - %(message)s",
)
logger = logging.getLogger(__name__)

_SHORT_AGG_INTERVAL_MINUTES = max(1, int(os.getenv("CCTV_SHORT_AGG_INTERVAL_MINUTES", "1")))


def _create_spark() -> SparkSession:
    return (
        SparkSession.builder
        .appName("birdybuddy-data-pipeline")
        .master(os.getenv("SPARK_MASTER", "spark://spark-master:7077"))
        .config("spark.driver.memory", os.getenv("SPARK_DRIVER_MEMORY", "1g"))
        .config("spark.executor.memory", os.getenv("SPARK_EXECUTOR_MEMORY", "1g"))
        .config("spark.cores.max", os.getenv("SPARK_BATCH_MAX_CORES", "2"))
        .config("spark.jars", "/app/jars/postgresql-42.7.3.jar")
        .getOrCreate()
    )


def run_long_term() -> None:
    logger.info("======= Long-term batch start: %s =======", datetime.now())
    spark = _create_spark()
    try:
        trends.run(spark)
        radar_heatmap.run(spark)
        cctv_angle.run(spark)
        logger.info("======= Long-term batch complete =======")
    except Exception:
        logger.exception("Long-term batch failed")
    finally:
        spark.stop()


def run_short_term() -> None:
    logger.info("======= CCTV short aggregate start: %s =======", datetime.now())
    try:
        cctv_short_agg.refresh_summary()
        logger.info("======= CCTV short aggregate complete =======")
    except Exception:
        logger.exception("CCTV short aggregate failed")


run_long_term()
run_short_term()

schedule.every().day.at("02:00").do(run_long_term)
schedule.every(_SHORT_AGG_INTERVAL_MINUTES).minutes.do(run_short_term)

while True:
    schedule.run_pending()
    time.sleep(1)
