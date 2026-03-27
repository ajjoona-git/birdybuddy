package pipeline.utils;

import org.apache.spark.sql.SparkSession;

public class SparkSessionFactory {

    public static SparkSession create() {
        return SparkSession.builder()
            .appName("birdybuddy-batch")
            .config("spark.driver.memory",   getEnv("SPARK_DRIVER_MEMORY",   "1g"))
            .config("spark.executor.memory", getEnv("SPARK_EXECUTOR_MEMORY", "1g"))
            .config("spark.cores.max",       getEnv("SPARK_CORES_MAX",       "1"))
            .getOrCreate();
    }

    private static String getEnv(String key, String defaultValue) {
        String val = System.getenv(key);
        return val != null ? val : defaultValue;
    }
}
