"""
Spark 세션 생성 헬퍼 모듈

SparkSession은 Spark 작업의 진입점(보통 싱글턴)
DataFrame 생성, SQL 쿼리 실행, 다양한 데이터 소스와 상호 작용 가능

실행방식
:   cd data_pipeline
python -m common.spark_session
"""

from typing import Any

from pyspark.sql import SparkSession

from common.config.base import load_environment_once
from common.config import spark_config

load_environment_once()


def _normalize_spark_option_key(option_key: str) -> str:
    """
    kwargs로 전달된 옵션 키를 Spark config 키 형태로 변환한다.

    예:
        spark__hadoop__fs__s3a__access__key -> spark.hadoop.fs.s3a.access.key
    """
    return option_key.replace("__", ".")


def _build_spark_session(
    app_name: str,
    master: str | None = None,
    checkpoint_path: str | None = None,
    shuffle_partitions: int | None = None,
    log_level: str | None = None,
    extra_configs: dict[str, Any] | None = None,
    **spark_options: Any,
) -> SparkSession:
    """공통 SparkSession 생성 로직."""
    builder = SparkSession.builder.appName(app_name)

    master_url = master or spark_config.MASTER
    if master_url:
        builder = builder.master(master_url)

    package_list = [pkg.strip() for pkg in spark_config.packages if pkg and pkg.strip()]
    if package_list:
        builder = builder.config("spark.jars.packages", ",".join(package_list))

    builder = (
        builder
        .config("spark.driver.memory", spark_config.DRIVER_MEMORY)
        .config("spark.executor.memory", spark_config.EXECUTOR_MEMORY)
    )

    if checkpoint_path:
        builder = builder.config("spark.sql.streaming.checkpointLocation", checkpoint_path)

    resolved_shuffle_partitions = shuffle_partitions
    if resolved_shuffle_partitions is None:
        resolved_shuffle_partitions = getattr(spark_config, "SHUFFLE_PARTITIONS", None)
    if resolved_shuffle_partitions is not None:
        builder = builder.config("spark.sql.shuffle.partitions", str(resolved_shuffle_partitions))

    normalized_configs: dict[str, Any] = {}
    for key, value in spark_options.items():
        normalized_configs[_normalize_spark_option_key(key)] = value

    if extra_configs:
        # 명시적 dict 설정을 마지막에 반영해 kwargs 변환값보다 우선한다.
        normalized_configs.update(extra_configs)

    for key, value in normalized_configs.items():
        builder = builder.config(key, str(value))

    spark = builder.getOrCreate()

    resolved_log_level = log_level or getattr(spark_config, "LOG_LEVEL", "WARN")
    spark.sparkContext.setLogLevel(resolved_log_level)

    return spark


def create_spark_session(
    app_name: str,
    master: str | None = None,
    shuffle_partitions: int | None = None,
    log_level: str | None = None,
    extra_configs: dict[str, Any] | None = None,
    **spark_options: Any,
) -> SparkSession:
    """
    Spark 세션을 생성합니다.

    Args:
        app_name: 애플리케이션 이름 (Spark UI에 표시됨)
        master: Spark 마스터 URL (None일 경우 config 설정값 사용)
        shuffle_partitions: spark.sql.shuffle.partitions 값 (None이면 config/default 사용)
        log_level: SparkContext 로그 레벨 (예: WARN, INFO, DEBUG)
        extra_configs: Spark 옵션 dict. 복잡한 키/값 전달용 (예: spark.hadoop.fs.s3a.access.key)
        **spark_options: 추가 Spark 옵션. 키의 '__'는 '.'으로 변환됨

    Returns:
        SparkSession 인스턴스
    """
    return _build_spark_session(
        app_name=app_name,
        master=master,
        shuffle_partitions=shuffle_partitions,
        log_level=log_level,
        extra_configs=extra_configs,
        **spark_options,
    )


def get_streaming_spark_session(
    app_name: str,
    checkpoint_path: str,
    master: str | None = None,
    shuffle_partitions: int | None = None,
    log_level: str | None = None,
    extra_configs: dict[str, Any] | None = None,
    **spark_options: Any,
) -> SparkSession:
    """
    Spark Structured Streaming용 세션을 생성합니다.

    Args:
        app_name: 애플리케이션 이름
        checkpoint_path: 스트리밍 체크포인트 경로
        master: Spark 마스터 URL
        shuffle_partitions: spark.sql.shuffle.partitions 값 (None이면 config/default 사용)
        log_level: SparkContext 로그 레벨 (예: WARN, INFO, DEBUG)
        extra_configs: Spark 옵션 dict. 복잡한 키/값 전달용 (예: spark.hadoop.fs.s3a.access.key)
        **spark_options: 추가 Spark 옵션. 키의 '__'는 '.'으로 변환됨

    Returns:
        SparkSession 인스턴스
    """
    merged_configs = {"spark.cores.max": spark_config.STREAMING_MAX_CORES}
    if extra_configs:
        merged_configs.update(extra_configs)
    return _build_spark_session(
        app_name=app_name,
        master=master,
        checkpoint_path=checkpoint_path,
        shuffle_partitions=shuffle_partitions,
        log_level=log_level,
        extra_configs=merged_configs,
        **spark_options,
    )


if __name__ == "__main__":
    spark = create_spark_session("TestApp", master="local[*]")
    print(f"Spark Version: {spark.version}")
    print(f"Scala Version: {spark_config.SCALA_VERSION}")
    print(f"Packages: {spark_config.packages}")

    try:
        df = spark.createDataFrame([(1, "test"), (2, "data")], ["id", "val"])
        df.show()
        print("Spark Session 생성 성공!")
    finally:
        spark.stop()