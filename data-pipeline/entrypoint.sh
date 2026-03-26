#!/bin/bash
set -e

SUBMIT="/opt/spark/bin/spark-submit \
  --master ${SPARK_MASTER:-spark://spark-master:7077} \
  --driver-memory ${SPARK_DRIVER_MEMORY:-1g} \
  --executor-memory ${SPARK_EXECUTOR_MEMORY:-1g} \
  --jars /opt/spark/jars/postgresql-42.7.3.jar \
  --class pipeline.Main \
  /app/data-pipeline.jar"

# 환경 변수를 cron에 전달하기 위해 파일로 저장
printenv | grep -E "^(POSTGRES|HDFS|SPARK|CHART|TZ)" > /etc/pipeline_env

# 즉시 1회 실행
eval $SUBMIT

# 매일 새벽 2시 실행 (cron)
echo "0 2 * * * . /etc/pipeline_env; $SUBMIT >> /proc/1/fd/1 2>&1" | crontab -

# cron 포그라운드 실행 (컨테이너 유지)
cron -f
