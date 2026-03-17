# 🎥 Mock CCTV Simulation

가상 환경에서 실시간 RTSP 스트림을 생성하는 시뮬레이터입니다.  
프로젝트 루트의 환경 설정 파일(.env)을 기반으로 동작하며, 지정된 미디어 프록시 서버로 영상을 무한 반복 송출합니다.

## 🛠 주요 기능
- **FFmpeg 기반 스트리밍**: 원본 영상 자원을 실시간 RTSP 규격에 맞춰 변환 및 전송합니다.
- **무한 반복(Looping)**: 자동 루프 기능을 통해 중단 없는 24시간 스트리밍 환경을 시뮬레이션합니다.
- **동적 경로 설정**: 환경 변수에 설정된 식별자를 기반으로 스트림 엔드포인트를 자동 생성합니다.

## 🏗 시스템 구조
1. **Source**: 원본 비디오 파일 (`cctv.mp4`)
2. **Streamer**: `mock-cctv` 컨테이너 (FFmpeg)
3. **Receiver**: `media-proxy` 컨테이너 (MediaMTX)
4. **Protocol**: RTSP (TCP)

## 🚀 실행 방법

### 1. 환경 설정 (.env)
본 서비스는 루트 경로의 `.env` 파일 내 다음 변수들을 참조합니다.
- `MEDIA_PROXY_URL`: 스트림을 수신할 미디어 프록시의 내부/외부 주소
- `AIRPORT_ID`: 개별 카메라 식별을 위한 경로 ID
- `CCTV_FPS`: 송출 프레임 속도 제어
- `TZ`: 컨테이너 운영 시간대 설정

### 2. 컨테이너 실행
```bash
docker compose -f docker-compose.local.yml up -d --build mock-cctv
```

### 3. 스트림 확인

RTSP 수신이 가능한 플레이어(VLC 등)를 통해 정상 송출 여부를 확인합니다.

* **URL 형식**: `{MEDIA_PROXY_HOST}:{PORT}/{AIRPORT_ID}`

## 📝 로그 확인

송출 상태 및 FFmpeg 동작 프로세스를 실시간으로 모니터링할 수 있습니다.

```bash
docker logs -f birdybuddy-mock-cctv
```