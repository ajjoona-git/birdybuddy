# AI

`ai` 디렉토리는 CCTV RTSP 스트림에서 조류를 탐지하고, 탐지 결과를 스냅샷과 이벤트 형태로 외부 시스템에 전달하는 실시간 추론 워커입니다.

## 역할

- MediaMTX가 제공하는 RTSP 스트림을 읽습니다.
- TFLite 기반 YOLO 모델로 프레임에서 객체를 탐지합니다.
- 조류(`class_id == 0`)만 선별합니다.
- 탐지 시점의 프레임을 JPEG로 인코딩해 MinIO에 업로드합니다.
- 업로드가 성공한 경우 Kafka `bird.detection` 토픽으로 탐지 이벤트를 발행합니다.

## 처리 흐름

1. `main.py`가 `MEDIA_PROXY_URL`, `AIRPORT_ID`, `CAM_ID`를 조합해 RTSP 주소를 만듭니다.
2. `LatestFrameReader`가 스트림에서 최신 프레임을 계속 읽어 메모리에 유지합니다.
3. 메인 루프는 1fps 기준으로 최신 프레임만 추론에 사용합니다.
4. `detector.py`가 TFLite 모델을 로드하고 추론 결과를 정규화된 바운딩 박스로 반환합니다.
5. 조류 탐지가 처음 발생했거나, 탐지가 유지되는 동안 5초가 지났으면 이벤트를 발행합니다.
6. `handler.py`가 프레임을 MinIO에 업로드하고 Kafka 메시지를 발행합니다.

## 입출력

### 입력

- RTSP CCTV 스트림
- TFLite 모델 파일: `weights/best.tflite`

### 출력

- MinIO 객체: `s3://{bucket}/{YYYYMMDD}/cam{cam_id}_{HHMMSS}.jpg`
- Kafka 토픽: `bird.detection`

### Kafka 메시지 예시

```json
{
  "cam_id": "<CAM_ID>",
  "timestamp": "<ISO_TIMESTAMP>",
  "s3_path": "s3://<MINIO_BUCKET>/<DATE>/cam<CAM_ID>_<TIME>.jpg",
  "detections": [
    {
      "class_id": 0,
      "x_center": 0.5234,
      "y_center": 0.4111,
      "width": 0.1022,
      "height": 0.0844
    }
  ]
}
```

## 주요 파일

- `main.py`: RTSP 수신, 프레임 루프, 이벤트 발행 조건 제어
- `detector.py`: TFLite YOLO 추론 및 후처리
- `handler.py`: MinIO 업로드, Kafka 발행
- `weights/best.tflite`: 추론 모델

## 환경 변수

| 이름 | 설명 | 비고 |
| --- | --- | --- |
| `MEDIA_PROXY_URL` | RTSP 프록시 주소 | 스트림 입력 경로 구성에 사용 |
| `AIRPORT_ID` | 공항 식별자 | RTSP 경로 구성에 사용 |
| `CAM_ID` | 카메라 식별자 | RTSP 경로 및 이벤트 payload에 사용 |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka 연결 정보 | 탐지 이벤트 발행에 사용 |
| `KAFKA_DETECTION_TOPIC` | 탐지 이벤트 토픽 | 운영 환경별로 달라질 수 있음 |
| `MINIO_ENDPOINT` | MinIO 엔드포인트 | 스냅샷 업로드에 사용 |
| `MINIO_ACCESS_KEY` | MinIO access key | 민감 정보 |
| `MINIO_SECRET_KEY` | MinIO secret key | 민감 정보 |
| `MINIO_BUCKET` | 스냅샷 버킷 이름 | 운영 환경별로 달라질 수 있음 |
| `MODEL_PATH` | TFLite 모델 경로 | 배포 방식에 따라 달라질 수 있음 |
| `CONFIDENCE_THRESHOLD` | 탐지 threshold | 운영 튜닝 대상 |
| `TZ` | 타임존 | 공통 런타임 설정 |

실제 값은 `.env` 또는 `.env.example`에서 관리합니다.

## 실행 방법

### 로컬 Python 실행

```bash
cd ai
pip install -r requirements.txt
python main.py
```

### Docker 실행

```bash
docker build -t birdybuddy-ai ./ai
docker run --env-file ./ai/.env birdybuddy-ai
```

## 의존성

- `opencv-python-headless`
- `tflite-runtime`
- `minio`
- `confluent-kafka`
- `numpy`

## 문서화 포인트

- 이 디렉토리는 "탐지 모델 학습"이 아니라 "실시간 추론 및 이벤트 발행" 역할에 가깝습니다.
- Kafka 발행은 MinIO 업로드 성공 이후에만 수행됩니다.
- 이벤트는 모든 프레임마다 발행되지 않고, 탐지 시작 또는 5초 간격 유지 기준으로 제한됩니다.
