import importlib
import os
import sys
import types
import unittest
from datetime import datetime


def _install_test_stubs() -> None:
    project_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    if project_root not in sys.path:
        sys.path.insert(0, project_root)

    fake_common = types.ModuleType("common")
    fake_common.postgres_config = types.SimpleNamespace(
        HOST="localhost",
        PORT=5432,
        DB="birdybuddy",
        USER="postgres",
        PASSWORD="secret",
        validate_required=lambda: None,
    )
    sys.modules["common"] = fake_common


_install_test_stubs()
cctv_short_agg = importlib.import_module("jobs.cctv_short_agg")


class CctvShortAggTests(unittest.TestCase):
    def test_compute_window_builds_rolling_24_hour_range(self):
        reference_time = datetime(2026, 3, 20, 14, 5, 6, 789000)

        agg_start, agg_end = cctv_short_agg.compute_window(reference_time)

        self.assertEqual(agg_end, datetime(2026, 3, 20, 14, 5, 6))
        self.assertEqual(agg_start, datetime(2026, 3, 19, 14, 5, 6))


if __name__ == "__main__":
    unittest.main()
