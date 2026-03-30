-- ============================================================
-- 장기 집계 목업 데이터
-- 실행: docker exec -i birdybuddy-postgres psql -U admin -d birdybuddy < mock_data.sql
-- ============================================================

-- 기존 데이터 초기화
TRUNCATE TABLE
    line_chart_year,
    line_chart_month,
    line_chart_day,
    line_chart_hour,
    long_term_radar_heatmap,
    angle_insight
RESTART IDENTITY;

-- ============================================================
-- 1. line_chart_year (2023~2026)
-- ============================================================
INSERT INTO line_chart_year (year, bird_count, sensor_type) VALUES
(2023, 1250, 'RADAR'), (2023,  430, 'CCTV'),
(2024, 1580, 'RADAR'), (2024,  620, 'CCTV'),
(2025, 2100, 'RADAR'), (2025,  890, 'CCTV'),
(2026,  540, 'RADAR'), (2026,  210, 'CCTV');

-- ============================================================
-- 2. line_chart_month (최근 12개월: 2025-04 ~ 2026-03)
-- ============================================================
INSERT INTO line_chart_month (year, month, bird_count, sensor_type) VALUES
-- RADAR (철새 이동 시기 봄/가을에 높음)
(2025,  4, 320, 'RADAR'), (2025,  5, 410, 'RADAR'), (2025,  6, 150, 'RADAR'),
(2025,  7,  90, 'RADAR'), (2025,  8, 110, 'RADAR'), (2025,  9, 380, 'RADAR'),
(2025, 10, 460, 'RADAR'), (2025, 11, 290, 'RADAR'), (2025, 12, 180, 'RADAR'),
(2026,  1, 160, 'RADAR'), (2026,  2, 200, 'RADAR'), (2026,  3, 280, 'RADAR'),
-- CCTV
(2025,  4, 130, 'CCTV'), (2025,  5, 160, 'CCTV'), (2025,  6,  60, 'CCTV'),
(2025,  7,  40, 'CCTV'), (2025,  8,  45, 'CCTV'), (2025,  9, 150, 'CCTV'),
(2025, 10, 180, 'CCTV'), (2025, 11, 115, 'CCTV'), (2025, 12,  70, 'CCTV'),
(2026,  1,  60, 'CCTV'), (2026,  2,  78, 'CCTV'), (2026,  3, 110, 'CCTV');

-- ============================================================
-- 3. line_chart_day (최근 30일: CURRENT_DATE-29 ~ CURRENT_DATE)
-- ============================================================
INSERT INTO line_chart_day (year, month, day, bird_count, sensor_type)
SELECT
    EXTRACT(YEAR  FROM d)::INT,
    EXTRACT(MONTH FROM d)::INT,
    EXTRACT(DAY   FROM d)::INT,
    (30 + (SIN(EXTRACT(DOY FROM d) * 0.3) * 20 + random() * 30))::INT,
    'RADAR'
FROM generate_series(CURRENT_DATE - 29, CURRENT_DATE, '1 day'::interval) d;

INSERT INTO line_chart_day (year, month, day, bird_count, sensor_type)
SELECT
    EXTRACT(YEAR  FROM d)::INT,
    EXTRACT(MONTH FROM d)::INT,
    EXTRACT(DAY   FROM d)::INT,
    (10 + (random() * 20))::INT,
    'CCTV'
FROM generate_series(CURRENT_DATE - 29, CURRENT_DATE, '1 day'::interval) d;

-- ============================================================
-- 4. line_chart_hour (최근 48시간: 어제 0시 ~ 오늘 23시)
--    새벽/저녁에 활동 많은 패턴
-- ============================================================
INSERT INTO line_chart_hour (year, month, day, hour, bird_count, sensor_type)
SELECT
    EXTRACT(YEAR  FROM t)::INT,
    EXTRACT(MONTH FROM t)::INT,
    EXTRACT(DAY   FROM t)::INT,
    EXTRACT(HOUR  FROM t)::INT,
    GREATEST(1, (
        40 * EXP(-((EXTRACT(HOUR FROM t) - 6)^2)::float / 8)
        + 35 * EXP(-((EXTRACT(HOUR FROM t) - 18)^2)::float / 8)
        + random() * 10
    )::INT),
    'RADAR'
FROM generate_series(
    date_trunc('day', NOW()) - INTERVAL '1 day',
    date_trunc('day', NOW()) + INTERVAL '23 hours',
    '1 hour'::interval
) t;

INSERT INTO line_chart_hour (year, month, day, hour, bird_count, sensor_type)
SELECT
    EXTRACT(YEAR  FROM t)::INT,
    EXTRACT(MONTH FROM t)::INT,
    EXTRACT(DAY   FROM t)::INT,
    EXTRACT(HOUR  FROM t)::INT,
    GREATEST(1, (
        15 * EXP(-((EXTRACT(HOUR FROM t) - 6)^2)::float / 8)
        + 12 * EXP(-((EXTRACT(HOUR FROM t) - 18)^2)::float / 8)
        + random() * 5
    )::INT),
    'CCTV'
FROM generate_series(
    date_trunc('day', NOW()) - INTERVAL '1 day',
    date_trunc('day', NOW()) + INTERVAL '23 hours',
    '1 hour'::interval
) t;

-- ============================================================
-- 5. long_term_radar_heatmap
--    도래지 5곳 클러스터 패턴 (현실적 분포)
--    클러스터 위치 (grid 좌표, 원점 50,50 기준):
--      A (32, 38) - 대형 도래지
--      B (66, 62) - 중형 도래지
--      C (44, 72) - 소형 도래지
--      D (71, 33) - 중형 도래지
--      E (28, 58) - 소형 도래지
--    3 periods × 3 altitudes = 9 조합
-- ============================================================
INSERT INTO long_term_radar_heatmap (
    period_type, agg_start, agg_end, altitude_filter,
    grid_x, grid_y,
    center_lat, center_lon,
    min_lat, min_lon, max_lat, max_lon,
    bird_count
)
SELECT
    p.period_type,
    p.agg_start,
    p.agg_end,
    a.alt,
    gx, gy,
    ROUND((-5000 + (gy + 0.5) * 100)::numeric, 2) AS center_lat,
    ROUND((-5000 + (gx + 0.5) * 100)::numeric, 2) AS center_lon,
    ROUND((-5000 +  gy        * 100)::numeric, 2) AS min_lat,
    ROUND((-5000 +  gx        * 100)::numeric, 2) AS min_lon,
    ROUND((-5000 + (gy + 1)   * 100)::numeric, 2) AS max_lat,
    ROUND((-5000 + (gx + 1)   * 100)::numeric, 2) AS max_lon,
    GREATEST(1, (
        (
            -- A: 대형 도래지 (32,38), 반경 넓음
            p.scale * a.alt_factor * 1.0
            * EXP(-((gx-32)^2 + (gy-38)^2)::float / (2 * 7^2))
            +
            -- B: 중형 도래지 (66,62)
            p.scale * a.alt_factor * 0.7
            * EXP(-((gx-66)^2 + (gy-62)^2)::float / (2 * 5^2))
            +
            -- C: 소형 도래지 (44,72)
            p.scale * a.alt_factor * 0.4
            * EXP(-((gx-44)^2 + (gy-72)^2)::float / (2 * 4^2))
            +
            -- D: 중형 도래지 (71,33)
            p.scale * a.alt_factor * 0.6
            * EXP(-((gx-71)^2 + (gy-33)^2)::float / (2 * 6^2))
            +
            -- E: 소형 도래지 (28,58)
            p.scale * a.alt_factor * 0.3
            * EXP(-((gx-28)^2 + (gy-58)^2)::float / (2 * 3^2))
            +
            -- 배경 노이즈
            random() * p.scale * 0.03
        )
    )::INT) AS bird_count
FROM generate_series(0, 99) gx
CROSS JOIN generate_series(0, 99) gy
CROSS JOIN (VALUES
    ('DAY',   NOW() - INTERVAL '1 day',    NOW(), 80),
    ('MONTH', NOW() - INTERVAL '30 days',  NOW(), 200),
    ('YEAR',  NOW() - INTERVAL '365 days', NOW(), 500)
) AS p(period_type, agg_start, agg_end, scale)
CROSS JOIN (VALUES
    (1000, 0.55),
    (3000, 0.80),
    (5000, 1.00)
) AS a(alt, alt_factor)
WHERE (gx - 50)^2 + (gy - 50)^2 <= 50^2;

-- ============================================================
-- 6. angle_insight (카메라 1~4)
-- ============================================================
INSERT INTO angle_insight (camera_id, ingest_count, total_count, offset_x, offset_y) VALUES
(1, 142, 198,  0.12, -0.08),
(2,  87, 134, -0.15,  0.22),
(3, 203, 251,  0.05,  0.18),
(4,  56,  89, -0.09, -0.14);

-- 결과 확인
SELECT 'line_chart_year'         AS tbl, count(*) FROM line_chart_year
UNION ALL SELECT 'line_chart_month',        count(*) FROM line_chart_month
UNION ALL SELECT 'line_chart_day',          count(*) FROM line_chart_day
UNION ALL SELECT 'line_chart_hour',         count(*) FROM line_chart_hour
UNION ALL SELECT 'long_term_radar_heatmap', count(*) FROM long_term_radar_heatmap
UNION ALL SELECT 'angle_insight',           count(*) FROM angle_insight;
