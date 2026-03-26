"""
레이더 데이터 증강 및 HDFS 적재 스크립트

원본 데이터(약 7일 19시간)를 지정된 기간만큼 증강하여 HDFS에 Parquet으로 저장합니다.
기본값: 2026-03-26 기준 지난 3년치 데이터 생성 (2023-03-26 ~ 2026-03-26)

증강 전략:
1. 시간 분산: 원본 데이터를 지정 기간에 걸쳐 분산 배치
2. 계절 패턴: 철새 이동 시기(봄 3-5월, 가을 9-11월)에 밀도 증가
3. 일주기 패턴: 새벽/저녁 시간대에 조류 활동 증가
4. 노이즈 추가: 위치/속도에 약간의 변동 추가로 데이터 다양성 확보

실행 방법:
    # 기본 실행 (2026-03-26 기준 3년치, HDFS 적재)
    cd data-pipieline
    python -m jobs.radar_augment --hdfs

    # 로컬 테스트
    python -m jobs.radar_augment --local --output ./augmented_radar

    # 커스텀 설정 (종료일, 기간 지정)
    python -m jobs.radar_augment --hdfs --end-date 2026-03-26 --years 3
"""

import argparse
import os
from datetime import datetime, timedelta

from pyspark.sql import SparkSession, DataFrame
from pyspark.sql import functions as F
from pyspark.sql.types import (
    StructType,
    StructField,
    IntegerType,
    DoubleType,
    StringType,
    TimestampType,
)

from common.config.spark import spark_config
from common.config.hdfs import hdfs_config


# 원본 CSV 스키마 (한글 컬럼명)
CSV_SCHEMA = StructType([
    StructField("프레임헤더", DoubleType(), True),
    StructField("트랙ID", DoubleType(), True),
    StructField("항적점수", DoubleType(), True),
    StructField("방위각", DoubleType(), True),
    StructField("피치각", DoubleType(), True),
    StructField("거리", DoubleType(), True),
    StructField("속도", DoubleType(), True),
    StructField("항향", DoubleType(), True),
    StructField("목표속도방향", DoubleType(), True),
    StructField("신호대잡음비", DoubleType(), True),
    StructField("위도", DoubleType(), True),
    StructField("경도", DoubleType(), True),
    StructField("고도", DoubleType(), True),
    StructField("목표분류표지", DoubleType(), True),
    StructField("목표위협도", DoubleType(), True),
    StructField("경보시간", DoubleType(), True),
    StructField("년", DoubleType(), True),
    StructField("월", DoubleType(), True),
    StructField("일", DoubleType(), True),
    StructField("시", DoubleType(), True),
    StructField("분", DoubleType(), True),
    StructField("초", DoubleType(), True),
    StructField("보정시간_초", DoubleType(), True),
    StructField("__source_file", StringType(), True),
])

# HDFS 저장용 스키마 (영문 컬럼명)
OUTPUT_SCHEMA = StructType([
    StructField("sensor_id", IntegerType(), False),
    StructField("track_id", IntegerType(), True),
    StructField("timestamp", TimestampType(), False),
    StructField("azimuth", DoubleType(), False),
    StructField("elevation", DoubleType(), True),
    StructField("range", DoubleType(), False),
    StructField("velocity", DoubleType(), True),
    StructField("heading", DoubleType(), True),
    StructField("altitude", DoubleType(), True),
    StructField("snr", DoubleType(), True),
    StructField("latitude", DoubleType(), True),
    StructField("longitude", DoubleType(), True),
    StructField("target_speed_direction", IntegerType(), True),
    StructField("target_class", IntegerType(), True),
    StructField("target_threat", IntegerType(), True),
    StructField("alert_time", DoubleType(), True),
])


def get_seasonal_weight(month: int) -> float:
    """
    월별 계절 가중치 반환.
    철새 이동 시기(봄 3-5월, 가을 9-11월)에 높은 가중치.
    """
    weights = {
        1: 0.3,   # 겨울 - 낮음
        2: 0.4,   # 겨울 후반
        3: 1.2,   # 봄 철새 이동 시작
        4: 1.5,   # 봄 철새 이동 피크
        5: 1.3,   # 봄 철새 이동 후반
        6: 0.6,   # 여름 - 텃새 위주
        7: 0.5,   # 여름
        8: 0.6,   # 여름 후반
        9: 1.3,   # 가을 철새 이동 시작
        10: 1.5,  # 가을 철새 이동 피크 (원본 데이터 시기)
        11: 1.2,  # 가을 철새 이동 후반
        12: 0.4,  # 겨울 시작
    }
    return weights.get(month, 0.5)


def get_hourly_weight(hour: int) -> float:
    """
    시간대별 활동 가중치 반환.
    새벽(5-7시), 저녁(17-19시)에 조류 활동 증가.
    """
    if 5 <= hour <= 7:
        return 1.3  # 새벽 활동 증가
    elif 17 <= hour <= 19:
        return 1.2  # 저녁 활동 증가
    elif 0 <= hour <= 4 or 22 <= hour <= 23:
        return 0.3  # 야간 감소
    else:
        return 1.0  # 주간 기본


def create_spark_session(app_name: str = "RadarDataAugmentation") -> SparkSession:
    """Spark 세션 생성."""
    builder = (
        SparkSession.builder
        .appName(app_name)
        .master(spark_config.MASTER)
        .config("spark.driver.memory", spark_config.DRIVER_MEMORY)
        .config("spark.executor.memory", spark_config.EXECUTOR_MEMORY)
        .config("spark.cores.max", os.getenv("SPARK_BATCH_MAX_CORES", "2"))
        .config("spark.sql.shuffle.partitions", "200")
        .config("spark.sql.parquet.compression.codec", "snappy")
    )

    for pkg in spark_config.packages:
        builder = builder.config("spark.jars.packages", pkg)

    return builder.getOrCreate()


def load_csv_data(spark: SparkSession, csv_path: str) -> DataFrame:
    """CSV 파일 로드 및 전처리."""
    df = (
        spark.read
        .option("header", "true")
        .option("encoding", "UTF-8")
        .schema(CSV_SCHEMA)
        .csv(csv_path)
    )

    # 컬럼명 변환 및 타입 캐스팅
    df = (
        df
        .withColumn("sensor_id", F.lit(1).cast(IntegerType()))
        .withColumn("track_id", F.col("트랙ID").cast(IntegerType()))
        .withColumn("azimuth", F.col("방위각"))
        .withColumn("elevation", F.col("피치각"))
        .withColumn("range", F.col("거리"))
        .withColumn("velocity", F.col("속도"))
        .withColumn("heading", F.col("항향"))
        .withColumn("altitude", F.col("고도"))
        .withColumn("snr", F.col("신호대잡음비"))
        .withColumn("latitude", F.col("위도"))
        .withColumn("longitude", F.col("경도"))
        .withColumn("target_speed_direction", F.col("목표속도방향").cast(IntegerType()))
        .withColumn("target_class", F.col("목표분류표지").cast(IntegerType()))
        .withColumn("target_threat", F.col("목표위협도").cast(IntegerType()))
        .withColumn("alert_time", F.col("경보시간"))
        # 원본 타임스탬프 생성
        .withColumn(
            "original_timestamp",
            F.to_timestamp(
                F.concat_ws(
                    "-",
                    F.col("년").cast(IntegerType()),
                    F.lpad(F.col("월").cast(IntegerType()), 2, "0"),
                    F.lpad(F.col("일").cast(IntegerType()), 2, "0"),
                    F.lpad(F.col("시").cast(IntegerType()), 2, "0"),
                    F.lpad(F.col("분").cast(IntegerType()), 2, "0"),
                    F.lpad(F.floor(F.col("초")).cast(IntegerType()), 2, "0")
                ),
                "yyyy-MM-dd-HH-mm-ss"
            )
        )
        .withColumn("corrected_sec", F.col("보정시간_초"))
    )

    return df.select(
        "sensor_id", "track_id", "original_timestamp", "corrected_sec",
        "azimuth", "elevation", "range", "velocity", "heading",
        "altitude", "snr", "latitude", "longitude",
        "target_speed_direction", "target_class", "target_threat", "alert_time"
    )


def calculate_time_bounds(df: DataFrame) -> tuple[float, float, float]:
    """데이터의 시간 범위 계산."""
    stats = df.agg(
        F.min("corrected_sec").alias("min_sec"),
        F.max("corrected_sec").alias("max_sec")
    ).collect()[0]

    min_sec = stats["min_sec"]
    max_sec = stats["max_sec"]

    # 원본 데이터 총 시간 (초)
    # 데이터가 여러 날에 걸쳐 있으므로 보정시간_초의 범위로 계산
    # 약 7일 19시간 = 약 682,800초
    original_duration_sec = 7 * 24 * 3600 + 19 * 3600  # 약 682,800초

    return min_sec, max_sec, original_duration_sec


def augment_data(
    df: DataFrame,
    end_date: datetime,
    years: int = 3,
) -> DataFrame:
    """
    데이터를 지정된 연수만큼 증강 (end_date 기준).

    Args:
        df: 원본 DataFrame
        end_date: 종료 날짜 (이 날짜 기준 지난 N년치 생성)
        years: 생성할 연수 (기본: 3년)

    Returns:
        증강된 DataFrame
    """
    # 시작 날짜 계산 (end_date 기준 N년 전)
    start_date = end_date - timedelta(days=365 * years)
    start_timestamp = int(start_date.timestamp())

    # 원본 데이터 시간 범위
    # original_duration_sec = 7 * 24 * 3600 + 19 * 3600  # 약 7일 19시간
    total_duration_sec = 365 * 24 * 3600 * years  # N년

    # 복제 횟수 계산 (47회/년 * N년)
    num_replications = 47 * years

    # 복제할 기간 간격 (초)
    interval_sec = total_duration_sec / num_replications

    augmented_dfs = []

    for i in range(num_replications):
        # 해당 복제본의 시작 시간 오프셋
        offset_sec = i * interval_sec

        # 해당 시점의 실제 날짜로 월 계산 (계절 가중치용)
        replica_date = start_date + timedelta(seconds=offset_sec)
        actual_month = replica_date.month
        seasonal_weight = get_seasonal_weight(actual_month)

        # 노이즈 시드 (복제본마다 다른 노이즈)
        noise_seed = i * 1000

        # 복제본 생성
        replica = (
            df
            .withColumn("replication_id", F.lit(i))
            # 시간 오프셋 적용 - 시작 날짜부터의 상대 시간
            .withColumn(
                "relative_sec",
                F.col("corrected_sec") - F.lit(35842.0)  # 원본 데이터 시작점 보정
            )
            .withColumn(
                "new_sec_offset",
                F.col("relative_sec") + F.lit(offset_sec)
            )
            # 새로운 타임스탬프 계산 (start_date 기준)
            .withColumn(
                "timestamp",
                F.from_unixtime(
                    F.lit(start_timestamp) + F.col("new_sec_offset")
                ).cast(TimestampType())
            )
            # 노이즈 추가 (위치 변동 ±5%, 속도 변동 ±10%)
            .withColumn(
                "azimuth",
                F.col("azimuth") + (F.rand(noise_seed) - 0.5) * 2.0
            )
            .withColumn(
                "elevation",
                F.col("elevation") + (F.rand(noise_seed + 1) - 0.5) * 1.0
            )
            .withColumn(
                "range",
                F.col("range") * (1 + (F.rand(noise_seed + 2) - 0.5) * 0.1)
            )
            .withColumn(
                "velocity",
                F.col("velocity") * (1 + (F.rand(noise_seed + 3) - 0.5) * 0.2)
            )
            .withColumn(
                "altitude",
                F.col("altitude") * (1 + (F.rand(noise_seed + 4) - 0.5) * 0.1)
            )
            # track_id에 오프셋 추가하여 고유성 보장
            .withColumn(
                "track_id",
                F.col("track_id") + F.lit(i * 100000)
            )
        )

        # 계절 가중치에 따른 샘플링 (가중치 > 1이면 중복, < 1이면 드롭)
        if seasonal_weight >= 1.0:
            # 데이터 증가: 일부 레코드 복제
            extra_ratio = seasonal_weight - 1.0
            if extra_ratio > 0:
                extra_sample = replica.sample(False, extra_ratio, seed=noise_seed)
                replica = replica.union(extra_sample)
        else:
            # 데이터 감소: 일부 레코드 드롭
            replica = replica.sample(False, seasonal_weight, seed=noise_seed)

        augmented_dfs.append(replica)

    # 모든 복제본 병합
    result = augmented_dfs[0]
    for df_part in augmented_dfs[1:]:
        result = result.union(df_part)

    # 최종 컬럼 선택
    return result.select(
        "sensor_id", "track_id", "timestamp",
        "azimuth", "elevation", "range", "velocity", "heading",
        "altitude", "snr", "latitude", "longitude",
        "target_speed_direction", "target_class", "target_threat", "alert_time"
    )


def save_to_hdfs(df: DataFrame, base_path: str) -> None:
    """
    HDFS에 Parquet으로 저장 (year/month/day/hour 파티션).
    """
    output_path = f"{base_path}/raw"

    # 파티션 컬럼 추가
    partitioned_df = (
        df
        .withColumn("year", F.year("timestamp"))
        .withColumn("month", F.month("timestamp"))
        .withColumn("day", F.dayofmonth("timestamp"))
        .withColumn("hour", F.hour("timestamp"))
    )

    # Parquet으로 저장
    (
        partitioned_df
        .write
        .mode("overwrite")
        .partitionBy("year", "month", "day", "hour")
        .parquet(output_path)
    )

    print(f"HDFS 저장 완료: {output_path}")


def save_to_local(df: DataFrame, output_path: str) -> None:
    """로컬에 Parquet으로 저장 (테스트용)."""
    partitioned_df = (
        df
        .withColumn("year", F.year("timestamp"))
        .withColumn("month", F.month("timestamp"))
        .withColumn("day", F.dayofmonth("timestamp"))
        .withColumn("hour", F.hour("timestamp"))
    )

    (
        partitioned_df
        .write
        .mode("overwrite")
        .partitionBy("year", "month", "day", "hour")
        .parquet(output_path)
    )

    print(f"로컬 저장 완료: {output_path}")


def run(
    spark: SparkSession,
    csv_path: str,
    end_date: datetime,
    years: int = 3,
    hdfs_output: bool = True,
    local_output_path: str | None = None,
) -> None:
    """
    데이터 증강 파이프라인 실행.

    Args:
        spark: Spark 세션
        csv_path: 원본 CSV 파일 경로
        end_date: 종료 날짜 (이 날짜 기준 지난 N년치 생성)
        years: 생성할 연수 (기본: 3년)
        hdfs_output: HDFS에 저장 여부
        local_output_path: 로컬 저장 경로 (None이면 저장 안 함)
    """
    start_date = end_date - timedelta(days=365 * years)

    print("레이더 데이터 증강 시작...")
    print(f"  원본 파일: {csv_path}")
    print(f"  기간: {start_date.strftime('%Y-%m-%d')} ~ {end_date.strftime('%Y-%m-%d')} ({years}년)")

    # 1. CSV 로드
    print("1. CSV 데이터 로드 중...")
    df = load_csv_data(spark, csv_path)
    original_count = df.count()
    print(f"   원본 레코드 수: {original_count:,}")

    # 2. 데이터 증강
    print(f"2. 데이터 증강 중 ({years}년치)...")
    augmented_df = augment_data(df, end_date=end_date, years=years)
    augmented_df.cache()
    augmented_count = augmented_df.count()
    print(f"   증강 후 레코드 수: {augmented_count:,}")
    print(f"   증강 배율: {augmented_count / original_count:.1f}x")

    # 3. 저장
    if hdfs_output:
        print("3. HDFS에 저장 중...")
        hdfs_path = f"{hdfs_config.NAMENODE_URL}{hdfs_config.RADAR_PATH}"
        save_to_hdfs(augmented_df, hdfs_path)

    if local_output_path:
        print(f"3. 로컬에 저장 중... ({local_output_path})")
        save_to_local(augmented_df, local_output_path)

    # 통계 출력
    print("\n=== 증강 데이터 통계 (월별) ===")
    augmented_df.groupBy(F.month("timestamp").alias("month")).count().orderBy("month").show(12)

    print("\n=== 증강 데이터 통계 (연도별) ===")
    augmented_df.groupBy(F.year("timestamp").alias("year")).count().orderBy("year").show()

    augmented_df.unpersist()
    print("완료!")


def main():
    parser = argparse.ArgumentParser(description="레이더 데이터 증강 (기본: 2026-03-26 기준 3년치)")
    parser.add_argument(
        "--csv",
        default="./mock-radar/radar.csv",
        help="원본 CSV 파일 경로 (기본: ./mock-radar/radar.csv)"
    )
    parser.add_argument(
        "--end-date",
        type=str,
        default="2026-03-26",
        help="종료 날짜 YYYY-MM-DD (기본: 2026-03-26)"
    )
    parser.add_argument(
        "--years",
        type=int,
        default=3,
        help="생성할 연수 (기본: 3)"
    )
    parser.add_argument(
        "--hdfs",
        action="store_true",
        help="HDFS에 저장"
    )
    parser.add_argument(
        "--local",
        action="store_true",
        help="로컬에 저장"
    )
    parser.add_argument(
        "--output",
        default="./augmented_radar",
        help="로컬 저장 경로 (기본: ./augmented_radar)"
    )

    args = parser.parse_args()

    if not args.hdfs and not args.local:
        print("오류: --hdfs 또는 --local 옵션 중 하나를 지정해주세요.")
        return

    # 종료 날짜 파싱
    try:
        end_date = datetime.strptime(args.end_date, "%Y-%m-%d")
    except ValueError:
        print(f"오류: 날짜 형식이 잘못되었습니다. YYYY-MM-DD 형식으로 입력해주세요: {args.end_date}")
        return

    spark = create_spark_session()

    try:
        run(
            spark=spark,
            csv_path=args.csv,
            end_date=end_date,
            years=args.years,
            hdfs_output=args.hdfs,
            local_output_path=args.output if args.local else None,
        )
    finally:
        spark.stop()


if __name__ == "__main__":
    main()
