# ── Stage 1: Gradle 빌드 ──────────────────────────────────────────
FROM gradle:8.10-jdk21 AS builder
WORKDIR /build
COPY build.gradle settings.gradle ./
COPY src ./src
RUN gradle jar --no-daemon

# ── Stage 2: Spark 런타임 ─────────────────────────────────────────
FROM apache/spark:4.1.1
USER root

# cron 설치
RUN apt-get update && \
    apt-get install -y cron wget && \
    rm -rf /var/lib/apt/lists/*

# PostgreSQL JDBC 드라이버 → Spark 클래스패스에 추가
RUN wget -q -O /opt/spark/jars/postgresql-42.7.3.jar \
    https://jdbc.postgresql.org/download/postgresql-42.7.3.jar

# 빌드 결과물 복사
COPY --from=builder /build/build/libs/data-pipeline-1.0.0.jar /app/data-pipeline.jar
COPY entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

ENV TZ=Asia/Seoul

CMD ["/app/entrypoint.sh"]
