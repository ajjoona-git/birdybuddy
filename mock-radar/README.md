# Mock Radar

`mock-radar` 디렉토리는 CSV에 저장된 레이더 로그를 읽어 Kafka `radar.events` 토픽으로 발행하는 mock producer입니다. 실제 레이더 장비 없이도 스트리밍 파이프라인과 분석 배치를 검증할 수 있도록 설계되어 있습니다.

## 역할

- CSV 레이더 로그를 입력으로 읽습니다.
- 원본 컬럼명을 내부 표준 컬럼명으로 변환합니다.
- `corrected_sec` 기준으로 시간 간격을 재현합니다.
- Kafka `radar.events` 토픽으로 JSON 메시지를 발행합니다.
- 재생 속도 배율을 조절할 수 있습니다.

## 처리 흐름

1. `mock_radar.py`가 CSV 파일을 로드합니다.
2. 원본 컬럼명을 시스템에서 쓰는 영문 컬럼명으로 정규화합니다.
3. 기준 시점 대비 상대 시간을 계산합니다.
4. 각 row를 하나의 레이더 이벤트로 간주합니다.
5. `sensor_id`, `track_id`, 위치, 고도, 위협도 등의 값을 JSON으로 만들어 Kafka로 발행합니다.
6. 다음 row와의 시간 차이를 `sleep`으로 재현해 실시간처럼 동작합니다.

## 입력과 출력

### 입력

- CSV 파일
- 주요 컬럼 예시: `track_id`, `azimuth`, `elevation`, `range`, `velocity`, `heading`, `latitude`, `longitude`, `altitude`

### 출력

- Kafka 토픽: `radar.events`

### 메시지 예시

```json
{
  "sensor_id": "<AIRPORT_ID>",
  "track_id": "<TRACK_ID>",
  "azimuth": "<AZIMUTH>",
  "elevation": "<ELEVATION>",
  "range": "<RANGE>",
  "velocity": "<VELOCITY>",
  "heading": "<HEADING>",
  "altitude": "<ALTITUDE>",
  "snr": "<SNR>",
  "latitude": "<LATITUDE>",
  "longitude": "<LONGITUDE>",
  "target_speed_direction": "<TARGET_SPEED_DIRECTION>",
  "target_class": "<TARGET_CLASS>",
  "target_threat": "<TARGET_THREAT>",
  "alert_time": "<ALERT_TIME>",
  "timestamp": "<ISO_TIMESTAMP>"
}
```

## 주요 파일

- `mock_radar.py`: CSV 로드, 시간 재생, Kafka 발행
- `requirements.txt`: Python 의존성
- `Dockerfile`: 실행 이미지 정의

## 환경 변수

| 이름 | 설명 | 비고 |
| --- | --- | --- |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka 연결 정보 | producer 연결에 사용 |
| `KAFKA_RADAR_TOPIC` | 발행 대상 토픽 | 운영 환경별로 달라질 수 있음 |
| `AIRPORT_ID` | 센서 식별자 | payload의 `sensor_id`로 사용 |
| `RADAR_CSV_PATH` | 입력 CSV 경로 | 배포 환경에 따라 마운트 위치 상이 |
| `RADAR_SPEED` | 재생 속도 배율 | 테스트 시 조정 가능 |
| `TZ` | 타임존 | 공통 런타임 설정 |

실제 값은 `.env` 또는 `.env.example`에서 관리합니다.

## 실행 방법

### 로컬 Python 실행

```bash
cd mock-radar
pip install -r requirements.txt
python mock_radar.py <CSV_FILE_PATH>
```

### Docker 실행

```bash
docker build -t birdybuddy-mock-radar ./mock-radar
docker run --env-file ./mock-radar/.env -v /path/to/radar.csv:/app/radar.csv birdybuddy-mock-radar
```

## 로컬 실행 메모

- 저장소에는 실제 CSV가 포함되어 있지 않을 수 있습니다.
- `로컬실행을_위해_이_자리에_radar_csv를_넣어주세요.txt` 파일은 CSV를 이 디렉토리에 두고 실행하라는 안내용 파일입니다.

## 문서화 포인트

- 이 디렉토리는 레이더 분석 로직이 아니라 "레이더 이벤트 재생기"입니다.
- 출력은 Kafka 메시지이며, 이후 `data-pipeline`이 이를 소비합니다.
- 실제 장비 없이도 레이더 스트리밍 파이프라인을 검증하는 데 사용됩니다.
