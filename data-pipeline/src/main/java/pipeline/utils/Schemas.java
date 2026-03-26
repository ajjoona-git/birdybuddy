package pipeline.utils;

import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

public class Schemas {

    public static StructType radar() {
        return DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("sensor_id",              DataTypes.StringType, true),
            DataTypes.createStructField("track_id",               DataTypes.StringType, true),
            DataTypes.createStructField("azimuth",                DataTypes.DoubleType, true),
            DataTypes.createStructField("elevation",              DataTypes.DoubleType, true),
            DataTypes.createStructField("range",                  DataTypes.DoubleType, true),
            DataTypes.createStructField("velocity",               DataTypes.DoubleType, true),
            DataTypes.createStructField("heading",                DataTypes.DoubleType, true),
            DataTypes.createStructField("altitude",               DataTypes.DoubleType, true),
            DataTypes.createStructField("snr",                    DataTypes.DoubleType, true),
            DataTypes.createStructField("latitude",               DataTypes.DoubleType, true),
            DataTypes.createStructField("longitude",              DataTypes.DoubleType, true),
            DataTypes.createStructField("target_speed_direction", DataTypes.StringType, true),
            DataTypes.createStructField("target_class",           DataTypes.StringType, true),
            DataTypes.createStructField("target_threat",          DataTypes.StringType, true),
            DataTypes.createStructField("alert_time",             DataTypes.StringType, true),
            DataTypes.createStructField("timestamp",              DataTypes.StringType, true),
        });
    }

    /** cctv_ingest.py 가 HDFS에 저장하는 플랫 CSV 스키마 */
    public static StructType cctvFlat() {
        return DataTypes.createStructType(new org.apache.spark.sql.types.StructField[]{
            DataTypes.createStructField("cam_id",    DataTypes.IntegerType, true),
            DataTypes.createStructField("timestamp", DataTypes.StringType,  true),
            DataTypes.createStructField("class_id",  DataTypes.IntegerType, true),
            DataTypes.createStructField("x_center",  DataTypes.DoubleType,  true),
            DataTypes.createStructField("y_center",  DataTypes.DoubleType,  true),
            DataTypes.createStructField("width",     DataTypes.DoubleType,  true),
            DataTypes.createStructField("height",    DataTypes.DoubleType,  true),
        });
    }
}
