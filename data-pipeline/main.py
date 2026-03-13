"""
data-pipeline 진입점

컨테이너 시작 시 즉시 1회 실행 후, 매일 새벽 2시에 재실행합니다.
"""
import os
import time
import logging
from datetime import datetime

import schedule
from dotenv import load_dotenv
from pyspark.sql import SparkSession

load_dotenv()

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s - %(message)s",
)
logger = logging.getLogger(__name__)

from jobs import trends, radar_heatmap, cctv_angle


def _create_spark() -> SparkSession:
    return (
        SparkSession.builder
        .appName("birdybuddy-data-pipeline")
        .master(os.getenv("SPARK_MASTER", "spark://spark-master:7077"))
        .config("spark.driver.memory",   os.getenv("SPARK_DRIVER_MEMORY",   "1g"))
        .config("spark.executor.memory", os.getenv("SPARK_EXECUTOR_MEMORY", "1g"))
        .config("spark.jars", "/app/jars/postgresql-42.7.3.jar")
        .getOrCreate()
    )


def run_all() -> None:
    logger.info("======= 배치 시작: %s =======", datetime.now())
    spark = _create_spark()
    try:
        trends.run(spark)
        radar_heatmap.run(spark)
        cctv_angle.run(spark)
        logger.info("======= 배치 완료 =======")
    except Exception:
        logger.exception("배치 중 오류 발생")
    finally:
        spark.stop()


# 컨테이너 시작 시 즉시 1회 실행
run_all()

# 매일 새벽 2시 재실행
schedule.every().day.at("02:00").do(run_all)

while True:
    schedule.run_pending()
    time.sleep(60)
