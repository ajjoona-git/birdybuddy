# Mock CCTV

`mock-cctv` 디렉토리는 로컬 영상 파일을 실시간 CCTV 스트림처럼 RTSP로 송출하는 시뮬레이터입니다. 실제 카메라가 없는 환경에서도 `ai` 워커와 MediaMTX를 연결해 실시간 처리 흐름을 재현할 수 있습니다.

## 역할

- `cctv.mp4` 파일을 입력 영상으로 사용합니다.
- FFmpeg로 영상을 무한 반복 재생합니다.
- RTSP over TCP로 MediaMTX에 송출합니다.
- `AIRPORT_ID`, `CAM_ID` 기반 경로로 스트림을 구분합니다.

## 처리 흐름

1. `stream.sh`가 환경 변수를 읽어 RTSP 목적지 URL을 구성합니다.
2. FFmpeg가 `cctv.mp4`를 실시간 속도로 읽습니다.
3. 영상은 무한 반복되며 MediaMTX로 송출됩니다.
4. `ai` 디렉토리의 추론 워커가 이 RTSP 주소를 구독해 탐지를 수행합니다.

## 주요 파일

- `stream.sh`: FFmpeg RTSP 송출 스크립트
- `cctv.mp4`: 샘플 입력 영상
- `Dockerfile`: 실행 이미지 정의

## 환경 변수

| 이름 | 설명 | 비고 |
| --- | --- | --- |
| `MEDIA_PROXY_URL` | MediaMTX RTSP 주소 | 송출 대상 주소 |
| `AIRPORT_ID` | 공항 식별자 | 스트림 경로 구성에 사용 |
| `CAM_ID` | 카메라 식별자 | 스트림 경로 구성에 사용 |
| `CCTV_FPS` | 송출 FPS | 테스트 시 조정 가능 |
| `TZ` | 타임존 | 공통 런타임 설정 |

실제 값은 `.env` 또는 `.env.example`에서 관리합니다.

## 스트림 주소 형식

송출 대상은 아래 형식으로 만들어집니다.

```text
{MEDIA_PROXY_URL}/airport-{AIRPORT_ID}/camera-{CAM_ID}
```

형식 예시:

```text
<MEDIA_PROXY_URL>/airport-<AIRPORT_ID>/camera-<CAM_ID>
```

## 실행 방법

### Docker Compose 실행

프로젝트 루트에서 실행합니다.

```bash
docker compose -f docker-compose.local.yml up -d --build mock-cctv
```

### 단독 Docker 실행

```bash
docker build -t birdybuddy-mock-cctv ./mock-cctv
docker run --env-file ./mock-cctv/.env birdybuddy-mock-cctv
```

## 로그 확인

```bash
docker logs -f birdybuddy-mock-cctv
```

## 문서화 포인트

- 이 디렉토리는 분석 로직이 아니라 "입력 소스 시뮬레이션"이 목적입니다.
- 출력은 파일이 아니라 RTSP 스트림입니다.
- 실제 카메라 대신 테스트 영상으로 end-to-end 파이프라인을 검증할 때 사용합니다.
