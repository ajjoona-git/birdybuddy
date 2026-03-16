#!/bin/bash

# 환경 변수가 없을 경우를 대비한 기본값 설정
PROXY_URL=${MEDIA_PROXY_URL:-"rtsp://media-proxy:8554"}
PATH_ID=${AIRPORT_ID:-"1"}
FPS=${CCTV_FPS:-10}
INPUT_FILE="cctv.mp4"

TARGET_URL="${PROXY_URL}/${PATH_ID}"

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
# -f rtsp: RTSP 프로토콜로 전송
ffmpeg -re -stream_loop -1 -i "$INPUT_FILE" \
    -c:v libx264 -preset ultrafast -tune zerolatency \
    -r "$FPS" -b:v 2000k \
    -c:a aac -ar 44100 -ab 128k \
    -f rtsp -rtsp_transport tcp "$TARGET_URL"