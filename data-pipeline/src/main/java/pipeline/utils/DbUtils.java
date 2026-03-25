package pipeline.utils;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;

import java.util.Properties;

public class DbUtils {

    public static String getJdbcUrl() {
        String host = System.getenv("POSTGRES_HOST");
        String port = getEnv("POSTGRES_PORT", "5432");
        String db   = System.getenv("POSTGRES_DB");
        return String.format("jdbc:postgresql://%s:%s/%s", host, port, db);
    }

    public static Properties getJdbcProps() {
        Properties props = new Properties();
        props.setProperty("user",     System.getenv("POSTGRES_USER"));
        props.setProperty("password", System.getenv("POSTGRES_PASSWORD"));
        props.setProperty("driver",   "org.postgresql.Driver");
        return props;
    }

    /** 테이블을 TRUNCATE 후 덮어씁니다 (스키마/인덱스 유지). */
    public static void overwriteTable(Dataset<Row> df, String table) {
        df.write()
            .mode(SaveMode.Overwrite)
            .option("truncate", "true")
            .jdbc(getJdbcUrl(), table, getJdbcProps());
    }

    public static void appendTable(Dataset<Row> df, String table) {
        df.write()
            .mode(SaveMode.Append)
            .jdbc(getJdbcUrl(), table, getJdbcProps());
    }

    private static String getEnv(String key, String defaultValue) {
        String val = System.getenv(key);
        return val != null ? val : defaultValue;
    }
}
