package pipeline.jobs;

import pipeline.utils.DbUtils;
import pipeline.utils.Schemas;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.apache.spark.sql.functions.*;

/**
 * long_term_radar_heatmap 집계 잡
 *
 * 위경도를 100×100 그리드로 나누고, 고도 필터(1000 / 3000 / 5000m 이내)를 적용하여
 * period별(DAY/MONTH/YEAR) 셀 탐지 건수를 집계합니다.
 *
 * period 기준:
 *   DAY   : 최근 1일
 *   MONTH : 최근 30일
 *   YEAR  : 최근 1년
 */
public class RadarHeatmapJob {

    private static final Logger log = LoggerFactory.getLogger(RadarHeatmapJob.class);

    private static final int         GRID_SIZE        = 100;
    private static final List<Integer> ALTITUDE_FILTERS = List.of(1000, 3000, 5000);

    private final SparkSession spark;
    private final String       hdfsRadar;

    private final double minLat;
    private final double maxLat;
    private final double minLon;
    private final double maxLon;

    public RadarHeatmapJob(SparkSession spark) {
        this.spark    = spark;
        String namenode = getEnv("HDFS_NAMENODE_URL", "hdfs://namenode:9000");
        this.hdfsRadar  = namenode + getEnv("HDFS_RADAR_PATH", "/data/radar");
        this.minLat = Double.parseDouble(getEnv("RADAR_LAT_MIN", "36.60"));
        this.maxLat = Double.parseDouble(getEnv("RADAR_LAT_MAX", "36.80"));
        this.minLon = Double.parseDouble(getEnv("RADAR_LON_MIN", "126.38"));
        this.maxLon = Double.parseDouble(getEnv("RADAR_LON_MAX", "126.58"));
    }

    record Period(String type, Timestamp start, Timestamp end) {}

    public void run() {
        LocalDateTime now = LocalDateTime.now();

        List<Period> periods = List.of(
            new Period("DAY",   Timestamp.valueOf(now.minusDays(1)),   Timestamp.valueOf(now)),
            new Period("MONTH", Timestamp.valueOf(now.minusDays(30)),  Timestamp.valueOf(now)),
            new Period("YEAR",  Timestamp.valueOf(now.minusDays(365)), Timestamp.valueOf(now))
        );

        Dataset<Row> radarDf = spark.read()
            .option("header", "true")
            .schema(Schemas.radar())
            .csv(hdfsRadar)
            .withColumn("ts", to_timestamp(col("timestamp")));

        boolean first = true;
        for (Period period : periods) {
            for (int altFilter : ALTITUDE_FILTERS) {
                Dataset<Row> result = compute(radarDf, period, altFilter);
                if (result == null) continue;

                if (first) {
                    DbUtils.overwriteTable(result, "long_term_radar_heatmap");
                    first = false;
                } else {
                    DbUtils.appendTable(result, "long_term_radar_heatmap");
                }
            }
        }
        log.info("long_term_radar_heatmap 완료");
    }

    private Dataset<Row> compute(Dataset<Row> df, Period period, int altFilter) {
        Dataset<Row> filtered = df.filter(
            col("ts").geq(lit(period.start()))
            .and(col("ts").lt(lit(period.end())))
            .and(col("altitude").leq(altFilter))
            .and(col("latitude").isNotNull())
            .and(col("longitude").isNotNull())
            .and(col("latitude").geq(minLat))
            .and(col("latitude").lt(maxLat))
            .and(col("longitude").geq(minLon))
            .and(col("longitude").lt(maxLon))
        );

        // 데이터 존재 여부 확인
        if (filtered.isEmpty()) {
            log.warn("period={} altitude<={}: 데이터 없음, 스킵", period.type(), altFilter);
            return null;
        }

        // 고정 범위 기반 그리드 계산 (환경변수 RADAR_LAT/LON_MIN/MAX)
        double latStep = (maxLat - minLat) / GRID_SIZE;
        double lonStep = (maxLon - minLon) / GRID_SIZE;

        return filtered
            .withColumn("grid_x",
                least(
                    floor(col("longitude").minus(minLon).divide(lonStep)).cast(DataTypes.IntegerType),
                    lit(GRID_SIZE - 1)
                ))
            .withColumn("grid_y",
                least(
                    floor(col("latitude").minus(minLat).divide(latStep)).cast(DataTypes.IntegerType),
                    lit(GRID_SIZE - 1)
                ))
            .groupBy("grid_x", "grid_y")
            .agg(count("*").as("bird_count"))
            .withColumn("min_lat_c", lit(minLat).plus(col("grid_y").multiply(latStep)))
            .withColumn("max_lat_c", lit(minLat).plus(col("grid_y").plus(1).multiply(latStep)))
            .withColumn("min_lon_c", lit(minLon).plus(col("grid_x").multiply(lonStep)))
            .withColumn("max_lon_c", lit(minLon).plus(col("grid_x").plus(1).multiply(lonStep)))
            .select(
                lit(period.type())  .as("period_type"),
                lit(period.start()) .as("agg_start"),
                lit(period.end())   .as("agg_end"),
                lit(altFilter)      .as("altitude_filter"),
                col("grid_x"),
                col("grid_y"),
                col("min_lat_c").plus(col("max_lat_c")).divide(2).as("center_lat"),
                col("min_lon_c").plus(col("max_lon_c")).divide(2).as("center_lon"),
                col("min_lat_c").as("min_lat"),
                col("min_lon_c").as("min_lon"),
                col("max_lat_c").as("max_lat"),
                col("max_lon_c").as("max_lon"),
                col("bird_count")
            );
    }

    private static String getEnv(String key, String defaultValue) {
        String val = System.getenv(key);
        return val != null ? val : defaultValue;
    }
}
