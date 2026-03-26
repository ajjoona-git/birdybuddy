import asyncio
import logging
import os
import threading
import time

import cv2
import numpy as np

from detector import Detector
from handler import handle_detection

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
)
logger = logging.getLogger(__name__)

MEDIA_PROXY_URL = os.environ["MEDIA_PROXY_URL"]
CAM_ID = int(os.environ["CAM_ID"])
AIRPORT_ID = int(os.environ["AIRPORT_ID"])
MODEL_PATH = os.environ.get("MODEL_PATH", "weights/best.tflite")
TARGET_FPS = 1
FRAME_INTERVAL = 1.0 / TARGET_FPS
PUBLISH_INTERVAL = 5.0


class LatestFrameReader:
    """
    RTSP 스트림에서 프레임을 수신하는 백그라운드 스레드.

    cap.read()를 계속 호출하여 항상 최신 프레임만 유지한다.
    추론 루프가 느리거나 핸들러가 지연되어도 프레임이 밀리지 않도록
    버퍼 역할을 수행한다.
    """

    def __init__(self, rtsp_url: str):
        self._url = rtsp_url
        self._frame: np.ndarray | None = None
        self._lock = threading.Lock()
        self._stop_event = threading.Event()
        self._thread = threading.Thread(target=self._run, daemon=True)

    def start(self):
        self._thread.start()

    def stop(self):
        self._stop_event.set()
        self._thread.join()

    def get(self) -> np.ndarray | None:
        """
        최신 프레임의 복사본을 반환한다.
        복사본을 반환하므로 추론에 사용한 프레임과
        MinIO에 업로드하는 프레임의 정합성이 보장된다.
        프레임이 없으면 None을 반환한다.
        """
        with self._lock:
            if self._frame is None:
                return None
            return self._frame.copy()

    def _run(self):
        """백그라운드 스레드 실행 루프. 연결 실패 시 자동 재연결한다."""
        cap = cv2.VideoCapture(self._url)
        while not self._stop_event.is_set():
            if not cap.isOpened():
                logger.warning("RTSP 스트림 재연결 시도...")
                time.sleep(1)
                cap = cv2.VideoCapture(self._url)
                continue

            ret, frame = cap.read()
            if not ret:
                logger.warning("프레임 수신 실패, 재연결 시도...")
                cap.release()
                cap = cv2.VideoCapture(self._url)
                time.sleep(1)
                continue

            with self._lock:
                # 항상 최신 프레임으로 덮어써서 프레임 지연을 방지한다
                self._frame = frame

        cap.release()


async def main():
    rtsp_url = f"{MEDIA_PROXY_URL}/airport-{AIRPORT_ID}/camera-{CAM_ID}"
    logger.info(f"RTSP 연결 시도: {rtsp_url}")

    # TFLite 모델 초기화
    detector = Detector(MODEL_PATH)
    logger.info("TFLite 모델 로드 완료")

    # RTSP 수신 스레드 시작
    reader = LatestFrameReader(rtsp_url)
    reader.start()
    logger.info("프레임 리더 시작")

    # 비동기 핸들러 태스크 관리 집합
    # 종료 시 진행 중인 태스크를 모두 완료 후 종료한다
    pending_tasks: set[asyncio.Task] = set()
    last_processed = 0.0
    last_published = 0.0
    prev_bird_count = 0

    try:
        while True:
            # 1fps 유지: FRAME_INTERVAL(1초)마다 추론 수행
            now = time.monotonic()
            elapsed = now - last_processed
            if elapsed < FRAME_INTERVAL:
                await asyncio.sleep(FRAME_INTERVAL - elapsed)
                continue

            # 추론 시점에 최신 프레임 복사본 획득
            frame = reader.get()
            if frame is None:
                logger.warning("프레임 없음 - 스트림 대기 중...")
                await asyncio.sleep(0.1)
                continue

            last_processed = time.monotonic()

            h, w = frame.shape[:2]
            logger.info(f"프레임 수신 OK | 해상도: {w}x{h} | CAM_ID: {CAM_ID}")

            # 객체 탐지 수행
            # 탐지 결과는 1280x720 기준 정규화 좌표로 반환된다
            detections = detector.detect(frame)
            # class_id 0(bird)만 필터링, 1(boar)은 저장/발행 제외
            bird_detections = [d for d in detections if d["class_id"] == 0]
            bird_count = len(bird_detections)

            # 세션 기반 이벤트 발행
            # 0→N: 세션 시작, 즉시 발행
            # N→M: 세션 유지, 5초 간격 발행
            # N→0: 세션 종료, 발행 안 함
            should_publish = False
            if bird_count > 0 and prev_bird_count == 0:
                should_publish = True
                logger.info(f"세션 시작: {bird_count}마리 탐지")
            elif bird_count > 0 and (now - last_published) >= PUBLISH_INTERVAL:
                should_publish = True
            elif bird_count == 0 and prev_bird_count > 0:
                logger.info("세션 종료: 조류 미탐지")

            prev_bird_count = bird_count

            if should_publish:
                logger.info(f"조류 탐지: {bird_count}개 | {bird_detections}")
                last_published = now

                task = asyncio.create_task(
                    handle_detection(CAM_ID, frame, bird_detections)
                )
                pending_tasks.add(task)
                task.add_done_callback(pending_tasks.discard)

    except asyncio.CancelledError:
        logger.info("종료 신호 수신")
    finally:
        reader.stop()
        # 종료 시 진행 중인 핸들러 태스크가 있으면 완료까지 대기
        if pending_tasks:
            logger.info(f"진행 중인 태스크 완료 대기: {len(pending_tasks)}개")
            await asyncio.gather(*pending_tasks, return_exceptions=True)
        logger.info("ai-worker 종료")


if __name__ == "__main__":
    asyncio.run(main())