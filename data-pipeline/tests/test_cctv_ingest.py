import importlib
import os
import sys
import types
import unittest


def _install_test_stubs() -> None:
    project_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    if project_root not in sys.path:
        sys.path.insert(0, project_root)

    fake_common = types.ModuleType("common")
    fake_common.VIDEO_EVENT_SCHEMA = object()
    fake_common.get_streaming_spark_session = lambda *args, **kwargs: None
    fake_common.hdfs_config = types.SimpleNamespace(NAMENODE_URL="hdfs://namenode:9000", VIDEO_PATH="/data/video")
    fake_common.kafka_config = types.SimpleNamespace(
        BOOTSTRAP_SERVERS="localhost:9092",
        DETECTION_TOPIC="bird.detection",
    )
    fake_common.postgres_config = types.SimpleNamespace(
        HOST="localhost",
        PORT=5432,
        DB="birdybuddy",
        USER="postgres",
        PASSWORD="secret",
        validate_required=lambda: None,
    )
    fake_common.spark_config = types.SimpleNamespace(CHECKPOINT_VIDEO_PATH="/tmp/checkpoints/video")
    sys.modules["common"] = fake_common

    fake_pyspark = types.ModuleType("pyspark")
    fake_pyspark_sql = types.ModuleType("pyspark.sql")
    fake_functions = types.ModuleType("pyspark.sql.functions")

    class PlaceholderDataFrame:
        pass

    class PlaceholderSparkSession:
        pass

    fake_pyspark_sql.DataFrame = PlaceholderDataFrame
    fake_pyspark_sql.SparkSession = PlaceholderSparkSession
    fake_pyspark_sql.functions = fake_functions
    fake_pyspark.sql = fake_pyspark_sql

    sys.modules["pyspark"] = fake_pyspark
    sys.modules["pyspark.sql"] = fake_pyspark_sql
    sys.modules["pyspark.sql.functions"] = fake_functions


_install_test_stubs()
cctv_ingest = importlib.import_module("jobs.cctv_ingest")


class DetectionRow:
    def __init__(self, payload):
        self.payload = payload

    def asDict(self, recursive=False):
        return dict(self.payload)


class CctvIngestHelperTests(unittest.TestCase):
    def test_parse_event_timestamp_supports_offset_and_z(self):
        self.assertEqual(
            cctv_ingest.parse_event_timestamp("2026-03-20T11:22:33"),
            cctv_ingest.parse_event_timestamp("2026-03-20T11:22:33+09:00"),
        )
        self.assertEqual(
            cctv_ingest.parse_event_timestamp("2026-03-20T02:22:33Z"),
            cctv_ingest.parse_event_timestamp("2026-03-20T02:22:33+00:00"),
        )

    def test_is_valid_bird_detection_filters_non_bird_and_missing_values(self):
        self.assertTrue(
            cctv_ingest.is_valid_bird_detection(
                {"class_id": 0, "x_center": 0.5, "y_center": 0.4, "width": 0.2, "height": 0.1}
            )
        )
        self.assertFalse(
            cctv_ingest.is_valid_bird_detection(
                {"class_id": 1, "x_center": 0.5, "y_center": 0.4, "width": 0.2, "height": 0.1}
            )
        )
        self.assertFalse(
            cctv_ingest.is_valid_bird_detection(
                {"class_id": 0, "x_center": 0.5, "y_center": None, "width": 0.2, "height": 0.1}
            )
        )

    def test_to_bbox_uses_1280x720_and_clamps_bounds(self):
        bbox = cctv_ingest.to_bbox(
            {"class_id": 0, "x_center": 0.5, "y_center": 0.4, "width": 0.2, "height": 0.1}
        )
        self.assertEqual(bbox, (512, 252, 256, 72))

        clamped = cctv_ingest.to_bbox(
            {"class_id": 0, "x_center": 0.1, "y_center": 0.2, "width": 1.5, "height": 1.3}
        )
        self.assertEqual(clamped, (0, 0, 1280, 720))

    def test_normalize_detection_accepts_row_like_objects(self):
        payload = {"class_id": 0, "x_center": 0.5, "y_center": 0.4, "width": 0.2, "height": 0.1}
        normalized = cctv_ingest._normalize_detection(DetectionRow(payload))
        self.assertEqual(normalized, payload)


if __name__ == "__main__":
    unittest.main()
