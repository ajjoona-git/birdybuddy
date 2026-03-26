"""
레이더 Mock Producer
실제 레이더 장비 대신 CSV에 있는 데이터를 사용하여 마치 실시간 센서 데이터처럼 Kafka radar.events 토픽에 발행

전체 동작 흐름
--------------
1. CSV를 읽는다
   - 원본 CSV의 한글 컬럼명을 영문 컬럼명으로 변환한다.
   - `corrected_sec` 기준으로 데이터를 시간순 정렬한다.

2. Kafka Producer를 생성한다
   - Kafka 브로커로 메시지를 발행할 Producer 객체를 생성한다.

3. CSV 각 행을 순회한다
   - 각 행을 하나의 레이더 이벤트로 간주한다.

4. 원본 시간 간격을 재현한다
   - `corrected_sec` 값의 차이를 이용해 sleep을 수행하여
     실제 레이더 데이터가 들어오는 것처럼 재생한다.

5. Kafka 메시지를 생성한다
   - `sensor_id`, `track_id`, 위치, 속도, 위협도 등의 필드를 포함한
     JSON 메시지를 생성한다.
   - `timestamp`는 별도로 계산하여 추가한다.

6. Kafka 토픽으로 전송한다
   - 생성된 JSON 메시지를 `radar.events` 토픽으로 비동기 발행한다.

7. 종료 시 flush 수행
   - Producer 내부 버퍼에 남아있는 메시지를 모두 전송한 후 종료한다.

"""

import argparse # 실행 시 커맨드라인 인자를 받기 위한 표준 라이브러리.
import json # 파이썬 dict 객체를 JSON 문자열로 변환할 때 사용.
import logging
import os
import sys
import time # sleep(대기), monotonic(경과시간 측정) 등에 사용.
from datetime import datetime, timezone
from pathlib import Path

import pandas as pd
from confluent_kafka import Producer # confluent_kafka의 Producer |  Kafka에 메시지를 발행하는 객체.

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s", #   asctime = 시간, levelname = 로그 레벨, message = 실제 메시지
)
logger = logging.getLogger(__name__) # 현재 모듈 이름(__name__) 기준으로 logger 객체 생성.

# ── 원본 CSV 한글 컬럼 → 영문 매핑 ──────────────────────────────
COLUMN_RENAME = {
    "트랙ID": "track_id",
    "방위각": "azimuth",
    "피치각": "elevation",
    "거리": "range",
    "속도": "velocity",
    "항향": "heading",
    "목표속도방향": "target_speed_direction",
    "신호대잡음비": "snr",
    "위도": "latitude",
    "경도": "longitude",
    "고도": "altitude",
    "목표분류표지": "target_class",
    "목표위협도": "target_threat",
    "경보시간": "alert_time",
    # 하단 항목은 코드에서 따로 생성하므로 메시지 필드에는 포함되지 않음
    "년": "year",
    "월": "month",
    "일": "day",
    "시": "hour",
    "분": "minute",
    "초": "second",
    "보정시간_초": "corrected_sec",
}

# Kafka 메시지에 포함할 필드 (timestamp, sensor_id 는 별도 생성)
MESSAGE_FIELDS = [
    "track_id", "azimuth", "elevation", "range", "velocity",
    "heading", "altitude", "snr", "latitude", "longitude",
    "target_speed_direction", "target_class", "target_threat", "alert_time",
]
# timestamp와 sensor_id는 CSV에서 그대로 가져오는 게 아니라 코드에서 따로 생성하므로 이 리스트에는 포함하지 않음.

DEFAULT_CSV       = os.environ.get("RADAR_CSV_PATH", "")
DEFAULT_BOOTSTRAP = os.environ.get("KAFKA_BOOTSTRAP_SERVERS", "localhost:9094")
DEFAULT_TOPIC     = os.environ.get("KAFKA_RADAR_TOPIC", "radar.events")
DEFAULT_SENSOR_ID = int(os.environ.get("AIRPORT_ID", "1"))

# ── Kafka Producer 설정 ──────────────────────────────────────────
PRODUCER_LINGER_MS = 50          # 메시지 배치 전 대기 시간(ms)
PRODUCER_BATCH_SIZE = 32768      # 배치 전송을 위한 버퍼 크기 (bytes)
PRODUCER_COMPRESSION = "lz4"     # 메시지 압축 방식
PRODUCER_ACKS = "1"              # 메시지 전송 확인 방식

# ── 발행 루프 설정 ───────────────────────────────────────────────
POLL_INTERVAL = 500              # poll 호출 주기 (메시지 수)
LOG_INTERVAL = 10000             # 진행 로그 출력 주기 (메시지 수)
FLUSH_TIMEOUT_SEC = 10           # 종료 시 flush 대기 시간(초)


def build_producer(bootstrap_servers: str) -> Producer:
    """
    confluent-kafka Producer 생성.

    Kafka 브로커에 메시지를 발행하기 위한 Producer 객체를 생성한다.
    배치 효율과 압축을 위한 설정이 포함되어 있다.

    Args:
        bootstrap_servers: Kafka 브로커 주소 (예: "localhost:9094")

    Returns:
        Producer: 설정이 적용된 confluent-kafka Producer 객체
    """
    conf = {
        "bootstrap.servers": bootstrap_servers,
        "linger.ms": PRODUCER_LINGER_MS,
        "batch.size": PRODUCER_BATCH_SIZE,
        "compression.type": PRODUCER_COMPRESSION,
        "acks": PRODUCER_ACKS,
    }
    return Producer(conf)


def delivery_callback(err, msg):
    """
    Kafka 비동기 전송 결과 콜백.

    Producer.produce() 호출 시 메시지가 실제로 브로커에 전달되었는지
    비동기적으로 확인하는 콜백 함수. 전송 실패 시에만 에러 로그를 출력한다.

    Args:
        err: 전송 실패 시 에러 객체, 성공 시 None
        msg: 전송된 메시지 객체 (topic, partition, offset 등 포함)
    """
    if err is not None:
        logger.error("전송 실패: %s", err)


def load_csv(csv_path: str | None = None):
    """
    CSV 파일을 로드하여 전처리된 DataFrame 반환.

    수행 작업:
        1. COLUMN_RENAME에 정의된 컬럼만 선택하여 읽기
        2. 한글 컬럼명을 영문으로 변환
        3. 정수형 필드 타입 변환 (track_id, target_class 등)
        4. absolute_sec 계산 (날짜+시간 기반 절대 초)
        5. absolute_sec 기준 시간순 정렬

    Args:
        csv_path: 레이더 CSV 파일 경로

    Returns:
        pd.DataFrame: 전처리 완료된 레이더 데이터 (absolute_sec 컬럼 포함)
    """
    logger.info("CSV 로드 중: %s", csv_path)

    usecols = list(COLUMN_RENAME.keys()) # CSV에서 읽어올 컬럼 목록.   # COLUMN_RENAME의 key들(원본 한글 컬럼명)만 읽음.
    df = pd.read_csv(csv_path, usecols=usecols, dtype="float64") # CSV 파일을 읽어서 DataFrame으로 만듦.
    df.rename(columns=COLUMN_RENAME, inplace=True) # DataFrame의 컬럼명을 COLUMN_RENAME에 정의된 매핑에 따라 한글에서 영문으로 변경. inplace=True는 원본 DataFrame을 직접 수정한다는 의미.

    # 정수 필드 변환
    int_cols = ["track_id", "target_speed_direction", "target_class", "target_threat",
                "year", "month", "day", "hour", "minute"]
    for col in int_cols:
        df[col] = df[col].astype(int) # 위 컬럼들을 float -> int로 변환.

    # 날짜+시간 기준 절대 초 계산 (여러 날짜 데이터 지원)
    # 기준일(첫 번째 날짜)로부터의 경과 초
    base_date = df[["year", "month", "day"]].drop_duplicates().sort_values(["year", "month", "day"]).iloc[0]
    df["absolute_sec"] = (
        (df["day"] - base_date["day"]) * 86400 + df["corrected_sec"]
    )

    # 절대 초 기준 정렬 (날짜+시간순)
    df.sort_values("absolute_sec", inplace=True)
    df.reset_index(drop=True, inplace=True)

    logger.info("로드 완료: %s rows", f"{len(df):,}")
    return df


def make_timestamp(row, base_original: float, base_now: datetime) -> str:
    """
    원본 CSV 시각을 현재 시각 기준으로 리베이스.

    CSV의 absolute_sec 값과 첫 번째 행의 시각 차이를 계산하여,
    현재 시각(base_now)에 해당 차이를 더한 타임스탬프를 생성한다.
    이를 통해 과거 데이터를 현재 시점 기준으로 재생할 수 있다.

    Args:
        row: DataFrame의 한 행 (absolute_sec 컬럼 필요)
        base_original: CSV 첫 번째 행의 absolute_sec 값
        base_now: 발행 시작 시점의 현재 시각 (UTC)

    Returns:
        str: ISO 8601 형식의 타임스탬프 문자열 (예: "2024-01-01T12:00:00+00:00")
    """
    delta_sec = row["absolute_sec"] - base_original
    ts = base_now.timestamp() + delta_sec
    return datetime.fromtimestamp(ts, tz=timezone.utc).isoformat()


def run(csv_path: str, bootstrap: str, topic: str, sensor_id: int, speed: float):
    """
    CSV 데이터를 Kafka 토픽으로 발행하는 메인 루프.

    CSV 파일의 각 행을 순회하며 원본 시간 간격을 재현하여
    실시간 레이더 데이터처럼 Kafka에 발행한다.
    corrected_sec 값의 차이만큼 sleep하여 시간 간격을 유지하고,
    speed 배율에 따라 재생 속도를 조절할 수 있다.

    Args:
        csv_path: 레이더 CSV 파일 경로
        bootstrap: Kafka 브로커 주소
        topic: 발행할 Kafka 토픽명
        sensor_id: 메시지에 포함할 센서 식별자
        speed: 재생 속도 배율 (1.0=실시간, 10.0=10배속)

    Raises:
        KeyboardInterrupt: Ctrl+C로 중단 시 정상 종료 처리
    """
    df = load_csv(csv_path)
    producer = build_producer(bootstrap)

    base_original = df.iloc[0]["absolute_sec"]
    base_now = datetime.now(timezone.utc)

    total = len(df)
    sent = 0
    prev_sec = None
    loop_start = time.monotonic() # 루프 시작 시점의 단조 증가 시간. # 시스템 시간 변경 영향을 받지 않아 경과시간 측정에 적합.

    logger.info("발행 시작 — topic=%s, speed=%.1fx", topic, speed)

    try:
        for idx, row in df.iterrows():
            # ── 시간 조절: 같은 초 → 즉시 발행, 다른 초 → sleep ──
            # absolute_sec: 날짜+시간을 고려한 절대 초 (여러 날짜 데이터 지원)
            cur_sec = int(row["absolute_sec"])
            if prev_sec is not None and cur_sec > prev_sec:
                sleep_sec = (cur_sec - prev_sec) / speed # 원본 데이터의 초 차이를 재생 배속에 맞게 나눠서 실제 sleep 시간 계산. # 예: 2초 차이 데이터인데 speed=10이면 0.2초만 쉼.
                if sleep_sec > 0:
                    time.sleep(sleep_sec) # 필요한 만큼 대기해서 "실시간처럼" 재생.
            prev_sec = cur_sec

            # ── JSON 메시지 빌드 ──
            msg = {"sensor_id": sensor_id}
            for field in MESSAGE_FIELDS:
                val = row[field]
                # numpy → python 네이티브
                msg[field] = int(val) if field in ("track_id", "target_speed_direction",
                                                     "target_class", "target_threat") else float(val)
                # pandas/numpy 타입을 순수 Python 타입(int, float)으로 변환.
                # 이유:
                #   json.dumps 할 때 numpy.int64, numpy.float64가 문제를 일으킬 수 있어서
                #   미리 일반 Python 타입으로 바꿔줌.
                # track_id, 분류/방향 관련 필드는 정수로,
                # 나머지는 float로 넣음.
            msg["timestamp"] = make_timestamp(row, base_original, base_now)

            key = str(msg["track_id"])
            value = json.dumps(msg, ensure_ascii=False) #   한글이 있을 경우 \uXXXX 형태로 깨지지 않게 그대로 출력.

            producer.produce(
                topic,
                key=key.encode("utf-8"),
                value=value.encode("utf-8"),
                callback=delivery_callback,
            )

            sent += 1 # 발행한 메시지 수 증가.
            # 주기적 poll (내부 큐 비우기)
            # Kafka Producer는 비동기 방식으로 동작하므로
            # produce() 호출 시 메시지는 내부 큐에 적재되고,
            # poll()은 delivery callback 처리, 내부 이벤트 큐 정리,
            # 그리고 전송 관련 이벤트 처리를 진행한다.
            #
            # 따라서 주기적으로 poll()을 호출해
            # - delivery callback 실행
            # - 내부 이벤트 큐 정리
            # - 네트워크 I/O 진행
            # 을 처리해준다.
            #
            # 너무 늦게 호출하면 내부 큐가 쌓여 메모리 증가나
            # 'queue full' 오류가 발생할 수 있으므로
            # 일정 메시지마다 poll을 호출한다.
            if sent % POLL_INTERVAL == 0:
                producer.poll(0)
            if sent % LOG_INTERVAL == 0:
                elapsed = time.monotonic() - loop_start
                logger.info("진행: %s / %s  (%.1f msg/s)", f"{sent:,}", f"{total:,}",
                            sent / elapsed if elapsed > 0 else 0)

    except KeyboardInterrupt:
        logger.info("사용자 중단 (Ctrl+C)")
    finally:
        logger.info("flush 중...")
        producer.flush(timeout=FLUSH_TIMEOUT_SEC)
        logger.info("총 발행: %s 건", f"{sent:,}")


def main():
    """
    CLI 엔트리포인트.

    커맨드라인 인자를 파싱하여 run() 함수를 실행한다.

    사용법:
        python mock_radar.py <csv_path> [옵션]

    옵션:
        --bootstrap: Kafka 브로커 주소 (기본값: localhost:9094)
        --topic: Kafka 토픽명 (기본값: radar.events)
        --sensor-id: 센서 ID (기본값: 1)
        --speed: 재생 속도 배율 (기본값: 1.0)
    """
    parser = argparse.ArgumentParser(description="레이더 Mock Producer")
    parser.add_argument("csv", nargs="?", default=DEFAULT_CSV,
                        help=f"레이더 CSV 파일 경로 (기본값: $RADAR_CSV_PATH={DEFAULT_CSV!r})")
    parser.add_argument("--bootstrap", default=DEFAULT_BOOTSTRAP,
                        help=f"Kafka bootstrap servers (기본값: $KAFKA_BOOTSTRAP_SERVERS={DEFAULT_BOOTSTRAP!r})")
    parser.add_argument("--topic", default=DEFAULT_TOPIC,
                        help=f"Kafka 토픽 (기본값: $KAFKA_RADAR_TOPIC={DEFAULT_TOPIC!r})")
    parser.add_argument("--sensor-id", type=int, default=DEFAULT_SENSOR_ID,
                        help=f"센서 ID (기본값: $AIRPORT_ID={DEFAULT_SENSOR_ID})")
    parser.add_argument("--speed", type=float, default=1.0,
                        help="재생 속도 배율 (default: 1.0, 10이면 10배속)")
    args = parser.parse_args()

    if not args.csv:
        logger.error("CSV 파일 경로가 필요합니다. 인자로 전달하거나 RADAR_CSV_PATH 환경변수를 설정하세요.")
        sys.exit(1)

    csv_file = Path(args.csv)
    if not csv_file.exists():
        logger.error("CSV 파일을 찾을 수 없습니다: %s", csv_file)
        sys.exit(1)

    run(str(csv_file), args.bootstrap, args.topic, args.sensor_id, args.speed)


if __name__ == "__main__":
    main()
