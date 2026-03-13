import os
from pyspark.sql import DataFrame


def get_jdbc_url() -> str:
    host = os.getenv("POSTGRES_HOST")
    port = os.getenv("POSTGRES_PORT", "5432")
    db   = os.getenv("POSTGRES_DB")
    return f"jdbc:postgresql://{host}:{port}/{db}"


def get_jdbc_props() -> dict:
    return {
        "user":     os.getenv("POSTGRES_USER"),
        "password": os.getenv("POSTGRES_PASSWORD"),
        "driver":   "org.postgresql.Driver",
    }


def overwrite_table(df: DataFrame, table: str) -> None:
    """테이블을 TRUNCATE 후 덮어씁니다 (스키마/인덱스 유지)."""
    df.write \
        .option("truncate", "true") \
        .jdbc(url=get_jdbc_url(), table=table, mode="overwrite", properties=get_jdbc_props())


def append_table(df: DataFrame, table: str) -> None:
    df.write.jdbc(url=get_jdbc_url(), table=table, mode="append", properties=get_jdbc_props())
