from __future__ import annotations

import logging
import os
from datetime import datetime, timedelta

from common import postgres_config

logger = logging.getLogger(__name__)

_WINDOW_HOURS = int(os.getenv("CCTV_SHORT_AGG_WINDOW_HOURS", "24"))

_SUMMARY_SQL = """
insert into cctv_short_agg (
    camera_id,
    agg_start,
    agg_end,
    ingest_count,
    total_count,
    created_at
)
select
    camera.camera_id,
    %s as agg_start,
    %s as agg_end,
    count(distinct ingest.ingest_id)::int as ingest_count,
    count(detection.detection_id)::int as total_count,
    current_timestamp as created_at
from camera
left join cctv_frame_ingest ingest
    on ingest.camera_id = camera.camera_id
   and ingest.ingested_at >= %s
   and ingest.ingested_at < %s
left join cctv_detection detection
    on detection.ingest_id = ingest.ingest_id
where coalesce(camera.is_active, true) = true
group by camera.camera_id
order by camera.camera_id
"""
def compute_window(reference_time: datetime) -> tuple[datetime, datetime]:
    agg_end = reference_time.replace(microsecond=0)
    agg_start = agg_end - timedelta(hours=_WINDOW_HOURS)
    return agg_start, agg_end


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


def refresh_summary(reference_time: datetime | None = None) -> int:
    agg_start, agg_end = compute_window(reference_time or datetime.now())

    with _open_pg_connection() as conn:
        with conn.cursor() as cursor:
            cursor.execute("truncate table cctv_short_agg")
            cursor.execute(_SUMMARY_SQL, (agg_start, agg_end, agg_start, agg_end))
            row_count = cursor.rowcount
        conn.commit()

    logger.info(
        "Refreshed CCTV short aggregate: rows=%s, window=%s..%s",
        row_count,
        agg_start.isoformat(),
        agg_end.isoformat(),
    )
    return row_count


def main() -> None:
    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s [%(levelname)s] %(name)s - %(message)s",
    )
    refresh_summary()


if __name__ == "__main__":
    main()
