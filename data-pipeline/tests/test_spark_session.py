import unittest
import importlib
import os
import sys
import types
from unittest.mock import patch


def _install_test_stubs() -> None:
    """테스트 환경에서 필요한 외부 모듈 스텁을 등록한다."""
    project_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

    if "common" not in sys.modules:
        fake_common = types.ModuleType("common")
        fake_common.__path__ = [os.path.join(project_root, "common")]
        sys.modules["common"] = fake_common

    if "pyspark.sql" not in sys.modules:
        fake_pyspark = types.ModuleType("pyspark")
        fake_pyspark_sql = types.ModuleType("pyspark.sql")

        class PlaceholderSparkSession:
            builder = None

        fake_pyspark_sql.SparkSession = PlaceholderSparkSession
        fake_pyspark.sql = fake_pyspark_sql
        sys.modules.setdefault("pyspark", fake_pyspark)
        sys.modules["pyspark.sql"] = fake_pyspark_sql

    try:
        import dotenv  # noqa: F401
    except ModuleNotFoundError:
        fake_dotenv = types.ModuleType("dotenv")

        def _load_dotenv(*args, **kwargs):
            return None

        fake_dotenv.load_dotenv = _load_dotenv
        sys.modules["dotenv"] = fake_dotenv


_install_test_stubs()
spark_session = importlib.import_module("common.spark_session")


class FakeSparkContext:
    def __init__(self):
        self.level = None

    def setLogLevel(self, level):
        self.level = level


class FakeSpark:
    def __init__(self, configs):
        self.configs = configs
        self.sparkContext = FakeSparkContext()


class FakeBuilder:
    def __init__(self):
        self.app_name = None
        self.master_url = None
        self.configs = {}

    def appName(self, app_name):
        self.app_name = app_name
        return self

    def master(self, master_url):
        self.master_url = master_url
        return self

    def config(self, key, value):
        self.configs[key] = value
        return self

    def getOrCreate(self):
        return FakeSpark(configs=dict(self.configs))


class FakeSparkSessionModule:
    def __init__(self):
        self.last_builder = None

    @property
    def builder(self):
        self.last_builder = FakeBuilder()
        return self.last_builder


class StubSparkConfig:
    MASTER = "local[*]"
    DRIVER_MEMORY = "2g"
    EXECUTOR_MEMORY = "2g"
    SHUFFLE_PARTITIONS = 16
    LOG_LEVEL = "WARN"

    def __init__(self, packages):
        self.packages = packages


class SparkSessionHelperTests(unittest.TestCase):
    def test_kwargs_and_extra_configs_precedence(self):
        fake_spark_session = FakeSparkSessionModule()
        stub_config = StubSparkConfig(packages=["org.example:pkg_2.13:1.0.0"])

        with patch.object(spark_session, "SparkSession", fake_spark_session), patch.object(
            spark_session, "spark_config", stub_config
        ):
            spark = spark_session.create_spark_session(
                app_name="unit-test",
                spark__sql__adaptive__enabled=True,
                extra_configs={
                    "spark.sql.adaptive.enabled": "false",
                    "spark.hadoop.fs.s3a.access.key": "dummy-key",
                },
            )

        self.assertEqual(spark.configs["spark.sql.adaptive.enabled"], "false")
        self.assertEqual(spark.configs["spark.hadoop.fs.s3a.access.key"], "dummy-key")

    def test_skip_empty_spark_jars_packages(self):
        fake_spark_session = FakeSparkSessionModule()
        stub_config = StubSparkConfig(packages=["", "   "])

        with patch.object(spark_session, "SparkSession", fake_spark_session), patch.object(
            spark_session, "spark_config", stub_config
        ):
            spark = spark_session.create_spark_session(app_name="unit-test")

        self.assertNotIn("spark.jars.packages", spark.configs)

    def test_streaming_checkpoint_shuffle_and_log_level(self):
        fake_spark_session = FakeSparkSessionModule()
        stub_config = StubSparkConfig(packages=["org.example:pkg_2.13:1.0.0"])

        with patch.object(spark_session, "SparkSession", fake_spark_session), patch.object(
            spark_session, "spark_config", stub_config
        ):
            spark = spark_session.get_streaming_spark_session(
                app_name="stream-test",
                checkpoint_path="/tmp/checkpoint",
                shuffle_partitions=8,
                log_level="INFO",
            )

        self.assertEqual(spark.configs["spark.sql.streaming.checkpointLocation"], "/tmp/checkpoint")
        self.assertEqual(spark.configs["spark.sql.shuffle.partitions"], "8")
        self.assertEqual(spark.sparkContext.level, "INFO")


if __name__ == "__main__":
    unittest.main()
