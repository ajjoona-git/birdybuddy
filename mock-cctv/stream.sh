#!/bin/bash

# 환경 변수가 없을 경우를 대비한 기본값 설정
PROXY_URL=${MEDIA_PROXY_URL}
PATH_ID=${AIRPORT_ID}
FPS=${CCTV_FPS}
INPUT_FILE="cctv.mp4"

TARGET_URL="${PROXY_URL}/airport-${AIRPORT_ID}/camera-${CAM_ID}"

echo "========================================"
echo "[mock-cctv] 스트리밍 시작"
echo " - 원본 영상: $INPUT_FILE"
echo " - 타겟 URL: $TARGET_URL"
echo " - 송출 FPS: $FPS"
echo "========================================"

# ffmpeg 실행
# -re: 원본 영상의 프레임 속도에 맞춰 읽기
# -stream_loop -1: 무한 반복
# -i: 입력 파일
# -c:v libx264: H.264 코덱 사용
# -preset ultrafast: CPU 사용량 최소화
# -tune zerolatency: 지연 시간 최소화
# -an: 오디오 스트림 제거
# -f rtsp: RTSP 프로토콜로 전송
ffmpeg -re -stream_loop -1 -i "$INPUT_FILE" \
    -c:v libx264 -preset ultrafast -tune zerolatency \
    -r "$FPS" -b:v 1000k \
    -an \
    -f rtsp -rtsp_transport tcp "$TARGET_URL"