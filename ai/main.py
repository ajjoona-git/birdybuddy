import asyncio
import logging
import os
import threading
import time

import cv2
import numpy as np

# ── [TODO] Jira: AI 추론 단계에서 주석 해제 ──────────────────
# from detector import Detector
# from handler import handle_detection
# ─────────────────────────────────────────────────────────────

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
)
logger = logging.getLogger(__name__)

MEDIA_PROXY_URL = os.environ["MEDIA_PROXY_URL"]
CAM_ID = int(os.environ["CAM_ID"])
# ── [TODO] Jira: AI 추론 단계에서 주석 해제 ──────────────────
# MODEL_PATH = os.environ.get("MODEL_PATH", "weights/best.tflite")
# ─────────────────────────────────────────────────────────────
TARGET_FPS = 1
FRAME_INTERVAL = 1.0 / TARGET_FPS


class LatestFrameReader:
    """
    별도 스레드에서 cap.read()를 계속 호출하여 항상 최신 프레임만 유지.
    추론 루프는 get()으로 최신 프레임을 가져간다.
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
        """최신 프레임의 복사본을 반환. 프레임 없으면 None."""
        with self._lock:
            if self._frame is None:
                return None
            return self._frame.copy()  # 복사본 반환 → 정합성 보장

    def _run(self):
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
                self._frame = frame  # 항상 최신 프레임으로 덮어씀

        cap.release()


async def main():
    rtsp_url = f"{MEDIA_PROXY_URL}/{CAM_ID}"
    logger.info(f"RTSP 연결 시도: {rtsp_url}")

    # ── [TODO] Jira: AI 추론 단계에서 주석 해제 ──────────────
    # detector = Detector(MODEL_PATH)
    # logger.info("TFLite 모델 로드 완료")
    # ─────────────────────────────────────────────────────────

    reader = LatestFrameReader(rtsp_url)
    reader.start()
    logger.info("프레임 리더 시작")

    # ── [TODO] Jira: 추론 결과 발행 단계에서 주석 해제 ────────
    # pending_tasks: set[asyncio.Task] = set()
    # ─────────────────────────────────────────────────────────
    last_processed = 0.0

    try:
        while True:
            now = time.monotonic()
            elapsed = now - last_processed
            if elapsed < FRAME_INTERVAL:
                await asyncio.sleep(FRAME_INTERVAL - elapsed)
                continue

            frame = reader.get()
            if frame is None:
                logger.warning("프레임 없음 - 스트림 대기 중...")
                await asyncio.sleep(0.1)
                continue

            last_processed = time.monotonic()

            h, w = frame.shape[:2]
            logger.info(f"프레임 수신 OK | 해상도: {w}x{h} | CAM_ID: {CAM_ID}")

            # ── [TODO] Jira: AI 추론 단계에서 주석 해제 ──────
            # detections = detector.detect(frame)
            # if detections:
            #     logger.info(f"객체 탐지: {len(detections)}개")
            #     # ── [TODO] Jira: 추론 결과 발행 단계에서 주석 해제
            #     # task = asyncio.create_task(
            #     #     handle_detection(CAM_ID, frame, detections)
            #     # )
            #     # pending_tasks.add(task)
            #     # task.add_done_callback(pending_tasks.discard)
            # ─────────────────────────────────────────────────

    except asyncio.CancelledError:
        logger.info("종료 신호 수신")
    finally:
        reader.stop()
        # ── [TODO] Jira: 추론 결과 발행 단계에서 주석 해제 ────
        # if pending_tasks:
        #     logger.info(f"진행 중인 태스크 완료 대기: {len(pending_tasks)}개")
        #     await asyncio.gather(*pending_tasks, return_exceptions=True)
        # ─────────────────────────────────────────────────────
        logger.info("ai-worker 종료")


if __name__ == "__main__":
    asyncio.run(main())