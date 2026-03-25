from pyspark.sql.types import (
    StructType, StructField,
    StringType, DoubleType, IntegerType,
)

RADAR_SCHEMA = StructType([
    StructField("sensor_id",              StringType()),
    StructField("track_id",               StringType()),
    StructField("azimuth",                DoubleType()),
    StructField("elevation",              DoubleType()),
    StructField("range",                  DoubleType()),
    StructField("velocity",               DoubleType()),
    StructField("heading",                DoubleType()),
    StructField("altitude",               DoubleType()),
    StructField("snr",                    DoubleType()),
    StructField("latitude",               DoubleType()),
    StructField("longitude",              DoubleType()),
    StructField("target_speed_direction", StringType()),
    StructField("target_class",           StringType()),
    StructField("target_threat",          StringType()),
    StructField("alert_time",             StringType()),
    StructField("timestamp",              StringType()),
])

CCTV_SCHEMA = StructType([
    StructField("cam_id",    IntegerType()),
    StructField("timestamp", StringType()),
    StructField("class_id",  IntegerType()),
    StructField("x_center",  DoubleType()),
    StructField("y_center",  DoubleType()),
    StructField("width",     DoubleType()),
    StructField("height",    DoubleType()),
])
