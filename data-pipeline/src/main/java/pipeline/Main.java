package pipeline;

import pipeline.jobs.CctvAngleJob;
import pipeline.jobs.RadarHeatmapJob;
import pipeline.jobs.TrendsJob;
import pipeline.utils.SparkSessionFactory;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 배치 진입점 — 모든 잡을 순서대로 실행하고 종료합니다.
 * 스케줄링은 컨테이너의 entrypoint.sh + cron 으로 처리합니다.
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("======= 배치 시작 =======");
        SparkSession spark = SparkSessionFactory.create();
        try {
            new TrendsJob(spark).run();
            new RadarHeatmapJob(spark).run();
            new CctvAngleJob(spark).run();
            log.info("======= 배치 완료 =======");
        } catch (Exception e) {
            log.error("배치 실패", e);
            System.exit(1);
        } finally {
            spark.stop();
        }
    }
}
