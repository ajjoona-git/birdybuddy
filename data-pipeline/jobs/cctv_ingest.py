from __future__ import annotations

import logging
import os
from datetime import datetime
from typing import Any

from pyspark.sql import DataFrame, SparkSession
from pyspark.sql import functions as F

from jobs.cctv_short_agg import refresh_summary

from common import (
    VIDEO_EVENT_SCHEMA,
    get_streaming_spark_session,
    hdfs_config,
    kafka_config,
    postgres_config,
    spark_config,
)

logger = logging.getLogger(__name__)

_BIRD_CLASS_ID = int(os.getenv("CCTV_BIRD_CLASS_ID", "0"))
_FRAME_WIDTH = int(os.getenv("CCTV_FRAME_WIDTH", "1280"))
_FRAME_HEIGHT = int(os.getenv("CCTV_FRAME_HEIGHT", "720"))
_MODEL_VERSION = os.getenv("CCTV_MODEL_VERSION", "yolo")
_KAFKA_STARTING_OFFSETS = os.getenv("CCTV_KAFKA_STARTING_OFFSETS", "latest")


def parse_event_timestamp(timestamp: str) -> datetime:
    normalized = timestamp.replace("Z", "+00:00")
    parsed = datetime.fromisoformat(normalized)
    return parsed.replace(tzinfo=None) if parsed.tzinfo is not None else parsed


def is_valid_bird_detection(detection: dict[str, Any]) -> bool:
    return (
        detection is not None
        and detection.get("class_id") == _BIRD_CLASS_ID
        and detection.get("x_center") is not None
        and detection.get("y_center") is not None
        and detection.get("width") is not None
        and detection.get("height") is not None
    )


def to_pixel(normalized: float, axis_size: int) -> int:
    pixel = round(normalized * axis_size)
    return max(0, min(axis_size, pixel))


def to_bbox(detection: dict[str, Any]) -> tuple[int, int, int, int]:
    bbox_x = to_pixel(detection["x_center"] - detection["width"] / 2, _FRAME_WIDTH)
    bbox_y = to_pixel(detection["y_center"] - detection["height"] / 2, _FRAME_HEIGHT)
    bbox_w = to_pixel(detection["width"], _FRAME_WIDTH)
    bbox_h = to_pixel(detection["height"], _FRAME_HEIGHT)
    return bbox_x, bbox_y, bbox_w, bbox_h


def _normalize_detection(detection: Any) -> dict[str, Any]:
    if detection is None:
        return {}
    if hasattr(detection, "asDict"):
        return detection.asDict(recursive=True)
    return dict(detection)


def _iter_events(batch_df: DataFrame):
    rows = batch_df.select("cam_id", "timestamp", "s3_path", "detections").toLocalIterator()
    for row in rows:
        detections = [_normalize_detection(item) for item in (row.detections or [])]
        bird_detections = [item for item in detections if is_valid_bird_detection(item)]
        if not bird_detections:
            continue

        yield {
            "cam_id": row.cam_id,
            "timestamp": row.timestamp,
            "s3_path": row.s3_path,
            "bird_detections": bird_detections,
        }


def _write_hdfs(batch_df: DataFrame) -> None:
    hdfs_target = f"{hdfs_config.NAMENODE_URL}{hdfs_config.VIDEO_PATH}"
    (
        batch_df
        .withColumn("detection", F.explode_outer("detections"))
        .select(
            "cam_id",
            "timestamp",
            F.col("detection.class_id").alias("class_id"),
            F.col("detection.x_center").alias("x_center"),
            F.col("detection.y_center").alias("y_center"),
            F.col("detection.width").alias("width"),
            F.col("detection.height").alias("height"),
        )
        .filter(
            F.col("class_id").isNotNull()
            & F.col("x_center").isNotNull()
            & F.col("y_center").isNotNull()
            & F.col("width").isNotNull()
            & F.col("height").isNotNull()
        )
        .write
        .mode("append")
        .option("header", "true")
        .csv(hdfs_target)
    )


def _open_pg_connection():
    import psycopg

    postgres_config.validate_required()
    return psycopg.connect(
        host=postgres_config.HOST,
        port=postgres_config.PORT,
        dbname=postgres_config.DB,
        user=postgres_config.USER,
        password=postgres_config.PASSWORD,
    )


def _find_existing_ingest_id(cursor, cam_id: int, ingested_at: datetime, s3_path: str):
    cursor.execute(
        """
        select ingest_id
        from cctv_frame_ingest
        where camera_id = %s
          and ingested_at = %s
          and s3_path = %s
        order by ingest_id desc
        limit 1
        """,
        (cam_id, ingested_at, s3_path),
    )
    row = cursor.fetchone()
    return row[0] if row else None


def _has_existing_detections(cursor, ingest_id: int) -> bool:
    cursor.execute(
        """
        select 1
        from cctv_detection
        where ingest_id = %s
        limit 1
        """,
        (ingest_id,),
    )
    return cursor.fetchone() is not None


def _insert_ingest(cursor, cam_id: int, ingested_at: datetime, s3_path: str) -> int:
    cursor.execute(
        """
        insert into cctv_frame_ingest (
            camera_id,
            ingested_at,
            s3_path,
            frame_width,
            frame_height,
            model_version
        )
        values (%s, %s, %s, %s, %s, %s)
        returning ingest_id
        """,
        (cam_id, ingested_at, s3_path, _FRAME_WIDTH, _FRAME_HEIGHT, _MODEL_VERSION),
    )
    return cursor.fetchone()[0]


def _insert_detections(cursor, ingest_id: int, detections: list[dict[str, Any]]) -> None:
    rows = []
    for detection in detections:
        bbox_x, bbox_y, bbox_w, bbox_h = to_bbox(detection)
        rows.append((ingest_id, "bird", None, bbox_x, bbox_y, bbox_w, bbox_h))

    cursor.executemany(
        """
        insert into cctv_detection (
            ingest_id,
            object_class,
            confidence,
            bbox_x,
            bbox_y,
            bbox_w,
            bbox_h
        )
        values (%s, %s, %s, %s, %s, %s, %s)
        """,
        rows,
    )


def _write_postgres(batch_df: DataFrame, batch_id: int) -> None:
    inserted_events = 0
    inserted_detections = 0

    with _open_pg_connection() as conn:
        with conn.cursor() as cursor:
            for event in _iter_events(batch_df):
                ingested_at = parse_event_timestamp(event["timestamp"])
                ingest_id = _find_existing_ingest_id(cursor, event["cam_id"], ingested_at, event["s3_path"])
                if ingest_id is None:
                    ingest_id = _insert_ingest(cursor, event["cam_id"], ingested_at, event["s3_path"])
                    inserted_events += 1

                if _has_existing_detections(cursor, ingest_id):
                    continue

                _insert_detections(cursor, ingest_id, event["bird_detections"])
                inserted_detections += len(event["bird_detections"])

        conn.commit()

    logger.info(
        "Processed CCTV ingest batch: batchId=%s, ingests=%s, detections=%s",
        batch_id,
        inserted_events,
        inserted_detections,
    )


def _refresh_short_agg(batch_id: int) -> None:
    try:
        rows = refresh_summary()
        logger.info("Refreshed CCTV short aggregate after batch: batchId=%s, rows=%s", batch_id, rows)
    except Exception:
        logger.exception("Failed to refresh CCTV short aggregate after batch: batchId=%s", batch_id)


def process_batch(batch_df: DataFrame, batch_id: int) -> None:
    if batch_df.isEmpty():
        return

    batch_df.persist()
    try:
        _write_hdfs(batch_df)
        _write_postgres(batch_df, batch_id)
        _refresh_short_agg(batch_id)
    finally:
        batch_df.unpersist()


def build_stream(spark: SparkSession) -> DataFrame:
    raw_stream = (
        spark.readStream
        .format("kafka")
        .option("kafka.bootstrap.servers", kafka_config.BOOTSTRAP_SERVERS)
        .option("subscribe", kafka_config.VIDEO_TOPIC)
        .option("startingOffsets", _KAFKA_STARTING_OFFSETS)
        .option("failOnDataLoss", "false")
        .load()
    )

    return (
        raw_stream
        .select(F.from_json(F.col("value").cast("string"), VIDEO_EVENT_SCHEMA).alias("event"))
        .select("event.*")
        .filter(
            F.col("cam_id").isNotNull()
            & F.col("timestamp").isNotNull()
            & F.col("s3_path").isNotNull()
            & F.col("detections").isNotNull()
            & (F.size("detections") > 0)
        )
    )


def start(spark: SparkSession):
    stream_df = build_stream(spark)
    return (
        stream_df.writeStream
        .foreachBatch(process_batch)
        .option("checkpointLocation", spark_config.CHECKPOINT_VIDEO_PATH)
        .start()
    )


def main() -> None:
    spark = get_streaming_spark_session(
        app_name="birdybuddy-cctv-ingest",
        checkpoint_path=spark_config.CHECKPOINT_VIDEO_PATH,
    )
    query = start(spark)
    logger.info("Started CCTV ingest stream: topic=%s", kafka_config.VIDEO_TOPIC)
    query.awaitTermination()


if __name__ == "__main__":
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s [%(levelname)s] %(name)s - %(message)s",
    )
    main()
