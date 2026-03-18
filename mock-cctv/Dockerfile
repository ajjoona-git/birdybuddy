FROM alpine:3.19

# 패키지 업데이트 및 필수 패키지 설치
RUN apk update && \
    apk add --no-cache bash ffmpeg tzdata

# 시간대 설정
ENV TZ=Asia/Seoul
RUN cp /usr/share/zoneinfo/Asia/Seoul /etc/localtime && \
    echo "Asia/Seoul" > /etc/timezone

WORKDIR /app

# 실행 권한 부여를 Dockerfile 내부에 명시
# (파일이 복사되거나 마운트된 후 실행될 수 있도록 보장)
COPY stream.sh .
RUN chmod +x /app/stream.sh

# 영상 파일 복사 (cctv.mp4가 같은 폴더에 있어야 함)
COPY cctv.mp4 .

# 컨테이너 실행 시 스크립트 실행
CMD ["/bin/bash", "-c", "sed -i 's/\\r//' /app/stream.sh && /bin/bash /app/stream.sh"]