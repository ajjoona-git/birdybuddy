# 🎥 Mock CCTV Simulation

가상 환경에서 실시간 RTSP 스트림을 생성하는 시뮬레이터입니다.

로컬 프로젝트 루트의 `.env` 설정을 기반으로 동작하며, `media-proxy` 서버로 영상을 무한 반복 송출합니다.

## 🛠 주요 기능

* **FFmpeg 기반 스트리밍**: 원본 영상(`cctv.mp4`)을 실시간 RTSP 규격에 맞춰 변환 및 송출합니다.
* **무한 반복(Looping)**: 영상이 종료되면 자동으로 처음부터 다시 송출하여 24시간 스트리밍 환경을 시뮬레이션합니다.
* **환경 변수 연동**: `AIRPORT_ID`를 기반으로 스트림 경로를 자동으로 설정합니다. (예: `/1`, `/2`)

## 🏗 시스템 구조

1. **Source**: `cctv.mp4` (H.264 / AAC)
2. **Streamer**: `mock-cctv` 컨테이너 (FFmpeg)
3. **Receiver**: `media-proxy` 컨테이너 (MediaMTX)
4. **Protocol**: RTSP (TCP)

## 🚀 실행 방법

### 1. 환경 설정 (.env)

프로젝트 루트의 `.env` 파일에 아래 설정이 포함되어 있어야 합니다.

* **MEDIA_PROXY_URL**: 미디어 프록시 서버 주소
* **AIRPORT_ID**: 스트림 식별 번호 (RTSP 경로로 사용됨)
* **CCTV_FPS**: 송출 프레임 수

### 2. 컨테이너 실행

프로젝트 루트에서 다음 명령어를 실행합니다.

```bash
docker compose -f docker-compose.local.yml up -d --build mock-cctv
```

### 3. 스트림 확인

VLC 미디어 플레이어 또는 네트워크 재생기에서 아래 주소를 입력합니다.

* **RTSP 주소**: `rtsp://localhost:8554/{AIRPORT_ID}` (예: `rtsp://localhost:8554/1`)

## 📝 로그 확인

송출 상태를 실시간으로 확인하려면 아래 명령어를 사용하세요.

```bash
docker logs -f birdybuddy-mock-cctv
```
