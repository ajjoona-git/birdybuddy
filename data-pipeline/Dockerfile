# ── Stage 1: Gradle 빌드 ──────────────────────────────────────────
FROM gradle:8.10-jdk21 AS builder
WORKDIR /build
COPY build.gradle settings.gradle ./
COPY src ./src
RUN gradle jar --no-daemon

# ── Stage 2: Spark 런타임 (Java 배치 + Python 스트리밍 모두 지원) ──
FROM apache/spark:4.0.2-java21
USER root

RUN apt-get update && \
    apt-get install -y cron wget && \
    rm -rf /var/lib/apt/lists/*

# PostgreSQL JDBC 드라이버 → Spark 클래스패스에 추가
RUN wget -q -O /opt/spark/jars/postgresql-42.7.3.jar \
    https://jdbc.postgresql.org/download/postgresql-42.7.3.jar

# Python 패키지 설치 (팀원 spark-stream 컨테이너용)
COPY requirements.txt /app/requirements.txt
RUN pip install --no-cache-dir -r /app/requirements.txt

# Java JAR 복사
COPY --from=builder /build/build/libs/data-pipeline-1.0.0.jar /app/data-pipeline.jar

# Python 소스 복사 (spark-stream 컨테이너에서 python -m jobs.xxx 실행용)
COPY . /app/

COPY entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

ENV TZ=Asia/Seoul PYTHONPATH=/app

CMD ["/app/entrypoint.sh"]
