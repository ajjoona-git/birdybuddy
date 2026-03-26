-- ============================================
-- 허수아비 Bird-Strike 예방 시스템 - PostgreSQL 초기 스키마
-- ERD.sql 기반 + Spark Batch 적재용 테이블 추가
-- ============================================

-- ============================================
-- 1. 마스터 테이블
-- ============================================

CREATE TABLE IF NOT EXISTS airport (
    airport_id    SERIAL PRIMARY KEY,
    name          VARCHAR(255),
    iata_code     VARCHAR(10),
    icao_code     VARCHAR(10),
    lat           DECIMAL(10, 6),
    lon           DECIMAL(10, 6)
);

-- 서산공항 초기 데이터
INSERT INTO airport (name, iata_code, icao_code, lat, lon)
VALUES ('서산공항', 'HMY', 'RKTP', 36.7040, 126.4860)
ON CONFLICT DO NOTHING;

-- ============================================
-- 2. 단기(실시간) 테이블
-- ============================================

CREATE TABLE IF NOT EXISTS radar_sensor (
    radar_id      SERIAL,
    key           VARCHAR(255) NOT NULL,
    airport_id    INT REFERENCES airport(airport_id),
    map_x         DECIMAL(10, 2),
    map_y         DECIMAL(10, 2),
    height        INT,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (radar_id, key)
);

CREATE TABLE IF NOT EXISTS camera (
    camera_id     SERIAL PRIMARY KEY,
    airport_id    INT REFERENCES airport(airport_id),
    name          VARCHAR(100),
    stream_url    VARCHAR(255),
    lat           DECIMAL(10, 6),
    lon           DECIMAL(10, 6),
    map_x         DECIMAL(10, 2),
    map_y         DECIMAL(10, 2),
    heading_deg   INT,
    fov_deg       INT,
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 서산공항 카메라 초기 데이터
INSERT INTO camera (airport_id, name, stream_url, lat, lon, map_x, map_y, heading_deg, fov_deg, is_active)
VALUES
    (1, 'CCTV-01', 'rtsp://media-proxy:8554/airport-1/camera-1', 36.7045, 126.4855, 0.12, 0.34, 45,  60, TRUE),
    (1, 'CCTV-02', 'rtsp://media-proxy:8554/airport-1/camera-2', 36.7038, 126.4862, 0.45, 0.28, 120, 60, TRUE),
    (1, 'CCTV-03', 'rtsp://media-proxy:8554/airport-1/camera-3', 36.7042, 126.4870, 0.78, 0.52, 210, 60, TRUE),
    (1, 'CCTV-04', 'rtsp://media-proxy:8554/airport-1/camera-4', 36.7035, 126.4848, 0.30, 0.71, 330, 60, TRUE)
ON CONFLICT DO NOTHING;

-- ============================================
-- 3. CCTV 영상 탐지 테이블
-- ============================================

CREATE TABLE IF NOT EXISTS cctv_frame_ingest (
    ingest_id      SERIAL PRIMARY KEY,
    camera_id      INT REFERENCES camera(camera_id),
    ingested_at    TIMESTAMP,
    s3_path        VARCHAR(255),      -- MinIO/HDFS 경로
    frame_width    INT,
    frame_height   INT,
    model_version  VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS cctv_detection (
    detection_id   SERIAL PRIMARY KEY,
    ingest_id      INT REFERENCES cctv_frame_ingest(ingest_id),
    object_class   VARCHAR(50) DEFAULT 'bird',
    confidence     DECIMAL(5, 2),
    bbox_x         INT,
    bbox_y         INT,
    bbox_w         INT,
    bbox_h         INT
);

CREATE TABLE IF NOT EXISTS cctv_short_agg (
    camera_id      INT PRIMARY KEY REFERENCES camera(camera_id),
    agg_start      TIMESTAMP NOT NULL,
    agg_end        TIMESTAMP NOT NULL,
    ingest_count   INT NOT NULL DEFAULT 0,
    total_count    INT NOT NULL DEFAULT 0,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 4. 장기(배치) 분석 테이블 - Spark Batch 적재 대상
-- ============================================

-- 레이더 히트맵 집계 (Spark Batch → PostgreSQL)
CREATE TABLE IF NOT EXISTS long_term_radar_heatmap (
    id              SERIAL PRIMARY KEY,
    period_type     VARCHAR(10) NOT NULL,  -- DAY / MONTH / YEAR (API 쿼리용)
    agg_start       TIMESTAMP NOT NULL,
    agg_end         TIMESTAMP NOT NULL,
    altitude_filter INT,               -- 고도 필터 기준값(미터): 1000 / 3000 / 5000
    grid_x          INT NOT NULL,      -- 가로 grid index (0~99)
    grid_y          INT NOT NULL,      -- 세로 grid index (0~99)
    center_lat      DECIMAL(10, 6),
    center_lon      DECIMAL(10, 6),
    min_lat         DECIMAL(10, 6),
    min_lon         DECIMAL(10, 6),
    max_lat         DECIMAL(10, 6),
    max_lon         DECIMAL(10, 6),
    bird_count      INT DEFAULT 0,     -- 해당 셀 내 탐지 개체 수
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 장기 추이 차트 (Spark Batch → PostgreSQL) : API 7-1(RADAR), 7-2(CCTV)
CREATE TABLE IF NOT EXISTS line_chart_year (
    id          SERIAL PRIMARY KEY,
    year        INT NOT NULL,
    bird_count  INT NOT NULL DEFAULT 0,
    sensor_type VARCHAR(10) NOT NULL   -- RADAR / CCTV
);

CREATE TABLE IF NOT EXISTS line_chart_month (
    id          SERIAL PRIMARY KEY,
    year        INT NOT NULL,
    month       INT NOT NULL,
    bird_count  INT NOT NULL DEFAULT 0,
    sensor_type VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS line_chart_day (
    id          SERIAL PRIMARY KEY,
    year        INT NOT NULL,
    month       INT NOT NULL,
    day         INT NOT NULL,
    bird_count  INT NOT NULL DEFAULT 0,
    sensor_type VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS line_chart_hour (
    id          SERIAL PRIMARY KEY,
    year        INT NOT NULL,
    month       INT NOT NULL,
    day         INT NOT NULL,
    hour        INT NOT NULL,
    bird_count  INT NOT NULL DEFAULT 0,
    sensor_type VARCHAR(10) NOT NULL
);

-- CCTV 앵글 분석 (Spark Batch → PostgreSQL) : API 9
CREATE TABLE IF NOT EXISTS angle_insight (
    id           SERIAL PRIMARY KEY,
    camera_id    INT REFERENCES camera(camera_id),
    total_frames INT NOT NULL DEFAULT 0,  -- 수집된 총 프레임 수
    bird_count   INT NOT NULL DEFAULT 0,  -- 감지된 총 조류 객체 수
    offset_x     FLOAT,                   -- 앵글 중심 대비 x 오프셋 (%)
    offset_y     FLOAT,                   -- 앵글 중심 대비 y 오프셋 (%)
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 장기 리포트 (일별 이벤트 레벨별 집계)
CREATE TABLE IF NOT EXISTS longterm_report (
    agg_date        DATE NOT NULL,
    level           INT NOT NULL,      -- L1=1, L2=2, L3=3
    airport_id      INT NOT NULL REFERENCES airport(airport_id),
    event_count     INT,
    avg_risk_score  DECIMAL(5, 2),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (agg_date, level, airport_id)
);

-- ============================================
-- 5. Spark Streaming/Batch 통계 적재 테이블
-- ============================================

-- 레이더 시간별 통계 (Spark Streaming 1시간 윈도우 → PostgreSQL)
CREATE TABLE IF NOT EXISTS radar_hourly_stats (
    id               SERIAL PRIMARY KEY,
    report_date      DATE NOT NULL,
    hour             INT NOT NULL CHECK (hour >= 0 AND hour <= 23),
    detection_count  INT NOT NULL DEFAULT 0,
    avg_altitude     DECIMAL(10, 2),
    avg_velocity     DECIMAL(10, 2),
    max_altitude     DECIMAL(10, 2),
    min_distance     DECIMAL(10, 2),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (report_date, hour)
);

-- 레이더 일별 요약 (Spark Batch 일별 집계 → PostgreSQL)
CREATE TABLE IF NOT EXISTS radar_daily_summary (
    id               SERIAL PRIMARY KEY,
    report_date      DATE NOT NULL UNIQUE,
    total_count      INT NOT NULL DEFAULT 0,
    avg_altitude     DECIMAL(10, 2),
    avg_velocity     DECIMAL(10, 2),
    max_altitude     DECIMAL(10, 2),
    low_alt_count    INT DEFAULT 0,    -- 저고도(0~100m) 탐지 수
    mid_alt_count    INT DEFAULT 0,    -- 중고도(100~300m) 탐지 수
    high_alt_count   INT DEFAULT 0,    -- 고고도(300m+) 탐지 수
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 영상 이벤트 통계 (Spark Batch 일별 집계 → PostgreSQL)
CREATE TABLE IF NOT EXISTS video_daily_stats (
    id               SERIAL PRIMARY KEY,
    report_date      DATE NOT NULL,
    camera_id        INT REFERENCES camera(camera_id),
    detection_count  INT NOT NULL DEFAULT 0,
    avg_confidence   DECIMAL(5, 4),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (report_date, camera_id)
);

-- ============================================
-- 6. 인덱스
-- ============================================

CREATE INDEX IF NOT EXISTS idx_radar_hourly_date ON radar_hourly_stats(report_date);
CREATE INDEX IF NOT EXISTS idx_radar_daily_date ON radar_daily_summary(report_date);
CREATE INDEX IF NOT EXISTS idx_video_daily_date ON video_daily_stats(report_date);
CREATE INDEX IF NOT EXISTS idx_heatmap_time    ON long_term_radar_heatmap(agg_start, agg_end);
CREATE INDEX IF NOT EXISTS idx_heatmap_grid    ON long_term_radar_heatmap(grid_x, grid_y);
CREATE INDEX IF NOT EXISTS idx_heatmap_period  ON long_term_radar_heatmap(period_type, altitude_filter);
CREATE INDEX IF NOT EXISTS idx_line_year       ON line_chart_year(sensor_type);
CREATE INDEX IF NOT EXISTS idx_line_month      ON line_chart_month(sensor_type, year, month);
CREATE INDEX IF NOT EXISTS idx_line_day        ON line_chart_day(sensor_type, year, month, day);
CREATE INDEX IF NOT EXISTS idx_line_hour       ON line_chart_hour(sensor_type, year, month, day, hour);
CREATE INDEX IF NOT EXISTS idx_angle_camera    ON angle_insight(camera_id);
CREATE INDEX IF NOT EXISTS idx_longterm_report_date ON longterm_report(agg_date);
CREATE INDEX IF NOT EXISTS idx_cctv_short_agg_end ON cctv_short_agg(agg_end);
