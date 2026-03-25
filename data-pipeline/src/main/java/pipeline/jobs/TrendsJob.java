package pipeline.jobs;

import pipeline.utils.DbUtils;
import pipeline.utils.Schemas;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.apache.spark.sql.functions.*;

/**
 * line_chart_{year|month|day|hour} 집계 잡
 *
 * - YEAR  : 전체 데이터, 연도별 집계
 * - MONTH : 최근 12개월, 월별 집계  (빈 월 → 0)
 * - DAY   : 최근 30일, 일별 집계    (빈 날짜 → 0)
 * - HOUR  : 최근 24시간, 시간별 집계 (빈 시간 → 0)
 *
 * radar / cctv 는 각각 독립 집계 후 sensor_type 컬럼으로 구분하여 저장
 * (API 7-1: RADAR, API 7-2: CCTV 별도 조회)
 */
public class TrendsJob {

    private static final Logger log = LoggerFactory.getLogger(TrendsJob.class);

    private final SparkSession spark;
    private final String hdfsRadar;
    private final String hdfsVideo;

    public TrendsJob(SparkSession spark) {
        this.spark     = spark;
        String namenode = getEnv("HDFS_NAMENODE_URL", "hdfs://namenode:9000");
        this.hdfsRadar  = namenode + getEnv("HDFS_RADAR_PATH", "/data/radar");
        this.hdfsVideo  = namenode + getEnv("HDFS_VIDEO_PATH", "/data/video");
    }

    public void run() {
        LocalDateTime now  = LocalDateTime.now();
        Dataset<Row> radar = readCsv(hdfsRadar, Schemas.radar());
        Dataset<Row> cctv  = readCctvJson(hdfsVideo);

        // ── YEAR ──────────────────────────────────────────────────────────
        DbUtils.overwriteTable(aggYearly(radar, "RADAR", now), "line_chart_year");
        DbUtils.appendTable   (aggYearly(cctv,  "CCTV",  now), "line_chart_year");
        log.info("line_chart_year 완료");

        // ── MONTH ─────────────────────────────────────────────────────────
        DbUtils.overwriteTable(aggMonthly(radar, "RADAR", now), "line_chart_month");
        DbUtils.appendTable   (aggMonthly(cctv,  "CCTV",  now), "line_chart_month");
        log.info("line_chart_month 완료");

        // ── DAY ───────────────────────────────────────────────────────────
        DbUtils.overwriteTable(aggDaily(radar, "RADAR", now), "line_chart_day");
        DbUtils.appendTable   (aggDaily(cctv,  "CCTV",  now), "line_chart_day");
        log.info("line_chart_day 완료");

        // ── HOUR ──────────────────────────────────────────────────────────
        DbUtils.overwriteTable(aggHourly(radar, "RADAR", now), "line_chart_hour");
        DbUtils.appendTable   (aggHourly(cctv,  "CCTV",  now), "line_chart_hour");
        log.info("line_chart_hour 완료");
    }

    // ── 읽기 ─────────────────────────────────────────────────────────────────

    private Dataset<Row> readCsv(String path, StructType schema) {
        return spark.read()
            .option("header", "true")
            .schema(schema)
            .csv(path)
            .withColumn("ts", to_timestamp(col("timestamp")));
    }

    // CCTV JSON: detections 배열 explode 후 새(class_id=0)만 필터링
    private Dataset<Row> readCctvJson(String path) {
        return spark.read()
            .schema(Schemas.cctv())
            .json(path)
            .withColumn("detection", explode(col("detections")))
            .filter(col("detection.class_id").equalTo(0))
            .withColumn("ts", to_timestamp(col("timestamp"), "yyyy-MM-dd'T'HH:mm:ss"));
    }

    // ── 집계 ─────────────────────────────────────────────────────────────────

    private Dataset<Row> aggYearly(Dataset<Row> df, String sensor, LocalDateTime now) {
        Dataset<Row> agg = df
            .groupBy(year(col("ts")).as("year"))
            .agg(count("*").as("bird_count"));

        Row minRow = agg.agg(min("year")).first();
        int startYear = minRow.isNullAt(0) ? now.getYear() : minRow.getInt(0);

        Dataset<Row> spine = yearSpine(startYear, now.getYear());

        return spine.join(agg, spine.col("year").equalTo(agg.col("year")), "left")
            .select(
                spine.col("year"),
                coalesce(agg.col("bird_count"), lit(0)).as("bird_count"),
                lit(sensor).as("sensor_type")
            );
    }

    private Dataset<Row> aggMonthly(Dataset<Row> df, String sensor, LocalDateTime now) {
        Timestamp cutoff = Timestamp.valueOf(now.minusDays(365));

        Dataset<Row> agg = df
            .filter(col("ts").geq(lit(cutoff)))
            .groupBy(year(col("ts")).as("year"), month(col("ts")).as("month"))
            .agg(count("*").as("bird_count"));

        Dataset<Row> spine = monthSpine(now);

        return spine.join(agg,
                spine.col("year").equalTo(agg.col("year"))
                .and(spine.col("month").equalTo(agg.col("month"))), "left")
            .select(
                spine.col("year"),
                spine.col("month"),
                coalesce(agg.col("bird_count"), lit(0)).as("bird_count"),
                lit(sensor).as("sensor_type")
            );
    }

    private Dataset<Row> aggDaily(Dataset<Row> df, String sensor, LocalDateTime now) {
        Timestamp cutoff = Timestamp.valueOf(now.minusDays(30));

        Dataset<Row> agg = df
            .filter(col("ts").geq(lit(cutoff)))
            .groupBy(
                year(col("ts")).as("year"),
                month(col("ts")).as("month"),
                dayofmonth(col("ts")).as("day")
            ).agg(count("*").as("bird_count"));

        Dataset<Row> spine = daySpine(now);

        return spine.join(agg,
                spine.col("year").equalTo(agg.col("year"))
                .and(spine.col("month").equalTo(agg.col("month")))
                .and(spine.col("day").equalTo(agg.col("day"))), "left")
            .select(
                spine.col("year"),
                spine.col("month"),
                spine.col("day"),
                coalesce(agg.col("bird_count"), lit(0)).as("bird_count"),
                lit(sensor).as("sensor_type")
            );
    }

    private Dataset<Row> aggHourly(Dataset<Row> df, String sensor, LocalDateTime now) {
        Timestamp cutoff = Timestamp.valueOf(now.minusHours(24));

        Dataset<Row> agg = df
            .filter(col("ts").geq(lit(cutoff)))
            .groupBy(
                year(col("ts")).as("year"),
                month(col("ts")).as("month"),
                dayofmonth(col("ts")).as("day"),
                hour(col("ts")).as("hour")
            ).agg(count("*").as("bird_count"));

        Dataset<Row> spine = hourSpine(now);

        return spine.join(agg,
                spine.col("year").equalTo(agg.col("year"))
                .and(spine.col("month").equalTo(agg.col("month")))
                .and(spine.col("day").equalTo(agg.col("day")))
                .and(spine.col("hour").equalTo(agg.col("hour"))), "left")
            .select(
                spine.col("year"),
                spine.col("month"),
                spine.col("day"),
                spine.col("hour"),
                coalesce(agg.col("bird_count"), lit(0)).as("bird_count"),
                lit(sensor).as("sensor_type")
            );
    }

    // ── Spine(날짜 뼈대) 생성 ────────────────────────────────────────────────

    private Dataset<Row> yearSpine(int startYear, int endYear) {
        List<Row> rows = new ArrayList<>();
        for (int y = startYear; y <= endYear; y++) {
            rows.add(RowFactory.create(y));
        }
        StructType schema = DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("year", DataTypes.IntegerType, false)
        });
        return spark.createDataFrame(rows, schema);
    }

    private Dataset<Row> monthSpine(LocalDateTime now) {
        List<Row> rows = new ArrayList<>();
        LocalDateTime cursor = now;
        for (int i = 0; i < 12; i++) {
            rows.add(0, RowFactory.create(cursor.getYear(), cursor.getMonthValue()));
            cursor = cursor.minusMonths(1);
        }
        StructType schema = DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("year",  DataTypes.IntegerType, false),
            DataTypes.createStructField("month", DataTypes.IntegerType, false)
        });
        return spark.createDataFrame(rows, schema);
    }

    private Dataset<Row> daySpine(LocalDateTime now) {
        List<Row> rows = new ArrayList<>();
        for (int i = 29; i >= 0; i--) {
            LocalDateTime d = now.minusDays(i);
            rows.add(RowFactory.create(d.getYear(), d.getMonthValue(), d.getDayOfMonth()));
        }
        StructType schema = DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("year",  DataTypes.IntegerType, false),
            DataTypes.createStructField("month", DataTypes.IntegerType, false),
            DataTypes.createStructField("day",   DataTypes.IntegerType, false)
        });
        return spark.createDataFrame(rows, schema);
    }

    private Dataset<Row> hourSpine(LocalDateTime now) {
        List<Row> rows = new ArrayList<>();
        for (int i = 23; i >= 0; i--) {
            LocalDateTime h = now.minusHours(i);
            rows.add(RowFactory.create(h.getYear(), h.getMonthValue(), h.getDayOfMonth(), h.getHour()));
        }
        StructType schema = DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("year",  DataTypes.IntegerType, false),
            DataTypes.createStructField("month", DataTypes.IntegerType, false),
            DataTypes.createStructField("day",   DataTypes.IntegerType, false),
            DataTypes.createStructField("hour",  DataTypes.IntegerType, false)
        });
        return spark.createDataFrame(rows, schema);
    }

    private static String getEnv(String key, String defaultValue) {
        String val = System.getenv(key);
        return val != null ? val : defaultValue;
    }
}
