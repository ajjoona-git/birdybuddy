import json
import logging
import os
from datetime import datetime, timezone

import cv2
import numpy as np
from confluent_kafka import Producer
from minio import Minio
from minio.error import S3Error

logger = logging.getLogger(__name__)

# ── MinIO ──────────────────────────────────────────────────────────────────────
_MINIO_ENDPOINT = os.environ["MINIO_ENDPOINT"].removeprefix("http://").removeprefix("https://")
_MINIO_ACCESS_KEY = os.environ["MINIO_ACCESS_KEY"]
_MINIO_SECRET_KEY = os.environ["MINIO_SECRET_KEY"]
_MINIO_BUCKET = os.environ.get("MINIO_BUCKET", "birdybuddy")
_MINIO_SECURE = os.environ.get("MINIO_ENDPOINT", "").startswith("https://")

_minio_client = Minio(
    _MINIO_ENDPOINT,
    access_key=_MINIO_ACCESS_KEY,
    secret_key=_MINIO_SECRET_KEY,
    secure=_MINIO_SECURE,
)

# ── Kafka ──────────────────────────────────────────────────────────────────────
_KAFKA_BOOTSTRAP_SERVERS = os.environ["KAFKA_BOOTSTRAP_SERVERS"]
_KAFKA_TOPIC = os.environ.get("KAFKA_DETECTION_TOPIC", "bird.detection")

_producer = Producer({"bootstrap.servers": _KAFKA_BOOTSTRAP_SERVERS})


def _ensure_bucket():
    """버킷이 없으면 생성한다. 최초 실행 시 한 번만 실질적으로 동작한다."""
    if not _minio_client.bucket_exists(_MINIO_BUCKET):
        _minio_client.make_bucket(_MINIO_BUCKET)
        logger.info(f"MinIO 버킷 생성: {_MINIO_BUCKET}")


def _build_s3_path(cam_id: int, ts: datetime) -> tuple[str, str]:
    """
    returns (object_name, s3_path)
    object_name: 20260313/cam1_123021.jpg
    s3_path:     s3://snapshots/20260313/cam1_123021.jpg
    """
    date_str = ts.strftime("%Y%m%d")
    time_str = ts.strftime("%H%M%S")
    object_name = f"{date_str}/cam{cam_id}_{time_str}.jpg"
    s3_path = f"s3://{_MINIO_BUCKET}/{object_name}"
    return object_name, s3_path


def _encode_jpeg(frame: np.ndarray) -> bytes:
    """원본 프레임을 JPEG bytes로 인코딩한다. MinIO 업로드 직전에 호출한다."""
    success, buf = cv2.imencode(".jpg", frame, [cv2.IMWRITE_JPEG_QUALITY, 90])
    if not success:
        raise RuntimeError("JPEG 인코딩 실패")
    return buf.tobytes()


def _upload_to_minio(object_name: str, image_bytes: bytes) -> None:
    import io

    _ensure_bucket()
    _minio_client.put_object(
        bucket_name=_MINIO_BUCKET,
        object_name=object_name,
        data=io.BytesIO(image_bytes),
        length=len(image_bytes),
        content_type="image/jpeg",
    )
    logger.info(f"MinIO 업로드 완료: {_MINIO_BUCKET}/{object_name}")


def _publish_to_kafka(payload: dict) -> None:
    """payload를 JSON 직렬화하여 Kafka 토픽에 발행한다."""
    def _on_delivery(err, msg):
        """발행 결과 콜백. 성공/실패 여부를 로그로 기록한다."""
        if err:
            logger.error(f"Kafka 발행 실패: {err}")
        else:
            logger.info(f"Kafka 발행 완료: topic={msg.topic()}, offset={msg.offset()}")

    _producer.produce(
        topic=_KAFKA_TOPIC,
        value=json.dumps(payload, ensure_ascii=False).encode("utf-8"),
        callback=_on_delivery,
    )
    _producer.flush()


async def handle_detection(cam_id: int, frame: np.ndarray, detections: list[dict]) -> None:
    """
    비동기 호출되지만 내부는 동기 처리.
    MinIO 업로드 완료 후 Kafka 발행 순서를 보장한다.
    """
    ts = datetime.now(tz=timezone.utc).astimezone()
    timestamp_iso = ts.strftime("%Y-%m-%dT%H:%M:%S")

    object_name, s3_path = _build_s3_path(cam_id, ts)

    try:
        image_bytes = _encode_jpeg(frame)
    except RuntimeError as e:
        logger.error(f"이미지 인코딩 실패: {e}")
        return

    # 1. MinIO 업로드
    try:
        _upload_to_minio(object_name, image_bytes)
    except S3Error as e:
        logger.error(f"MinIO 업로드 실패: {e}")
        return

    # 2. Kafka 발행 (업로드 성공 후에만 실행)
    payload = {
        "cam_id": cam_id,
        "timestamp": timestamp_iso,
        "s3_path": s3_path,
        "detections": detections,
    }

    try:
        _publish_to_kafka(payload)
    except Exception as e:
        logger.error(f"Kafka 발행 실패: {e}")
