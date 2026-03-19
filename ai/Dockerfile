FROM python:3.11-slim

# 시스템 의존성 (OpenCV, ffmpeg용)
RUN apt-get update && apt-get install -y --no-install-recommends \
    libglib2.0-0 \
    libgl1 \
    && rm -rf /var/lib/apt/lists/*

ENV TZ=Asia/Seoul
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# 소스 코드
COPY main.py detector.py handler.py ./

# TFLite 모델 이미지에 포함
RUN mkdir -p weights
COPY weights/best.tflite weights/

CMD ["python", "main.py"]