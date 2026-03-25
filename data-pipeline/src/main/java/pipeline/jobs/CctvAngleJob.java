package pipeline.jobs;

import pipeline.utils.DbUtils;
import pipeline.utils.Schemas;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.spark.sql.functions.*;

/**
 * angle_insight 집계 잡 (최근 7일 기준)
 *
 * HDFS에서 CCTV JSON 데이터를 읽어 cam_id별로 집계합니다.
 * 좌표계: 좌상단 (0,0) ~ 우하단 (1,1), 중심 (0.5, 0.5)
 *
 *   cctv_id      : 카메라 ID
 *   ingest_count : 7일 내 감지된 새(class_id=0) 수
 *   total_count  : 7일 내 전체 감지 객체 수 (클래스 무관)
 *   x_center     : 새 바운딩박스 x 중심 평균 - 0.5  (-0.5 ~ 0.5, 오른쪽 양수)
 *   y_center     : 새 바운딩박스 y 중심 평균 - 0.5  (-0.5 ~ 0.5, 아래쪽 양수)
 */
public class CctvAngleJob {

    private static final Logger log = LoggerFactory.getLogger(CctvAngleJob.class);

    private static final int BIRD_CLASS_ID = 0;

    private final SparkSession spark;
    private final String       hdfsVideo;

    public CctvAngleJob(SparkSession spark) {
        this.spark     = spark;
        String namenode = getEnv("HDFS_NAMENODE_URL", "hdfs://namenode:9000");
        this.hdfsVideo  = namenode + getEnv("HDFS_VIDEO_PATH", "/data/video");
    }

    public void run() {
        // JSON 읽기 → detections 배열 explode → 7일 필터
        Dataset<Row> df = spark.read()
            .schema(Schemas.cctv())
            .json(hdfsVideo)
            .withColumn("detection", explode(col("detections")))
            .withColumn("ts", to_timestamp(col("timestamp"), "yyyy-MM-dd'T'HH:mm:ss"))
            .filter(col("ts").geq(date_sub(current_date(), 7)));

        Dataset<Row> result = df
            .groupBy(col("cam_id"))
            .agg(
                count("*")
                    .as("total_count"),
                count(when(col("detection.class_id").equalTo(BIRD_CLASS_ID), 1))
                    .as("ingest_count"),
                avg(when(col("detection.class_id").equalTo(BIRD_CLASS_ID), col("detection.x_center")))
                    .minus(0.5).as("x_center"),
                avg(when(col("detection.class_id").equalTo(BIRD_CLASS_ID), col("detection.y_center")))
                    .minus(0.5).as("y_center")
            )
            .select(
                col("cam_id").as("camera_id"),
                col("ingest_count"),
                col("total_count"),
                col("x_center").as("offset_x"),
                col("y_center").as("offset_y")
            );

        DbUtils.overwriteTable(result, "angle_insight");
        log.info("angle_insight 완료");
    }

    private static String getEnv(String key, String defaultValue) {
        String val = System.getenv(key);
        return val != null ? val : defaultValue;
    }
}
