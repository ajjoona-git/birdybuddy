import logging
import os

import cv2
import numpy as np

logger = logging.getLogger(__name__)

CONF_THRESH = float(os.environ.get("CONFIDENCE_THRESHOLD", "0.5"))
IOU_THRESH = 0.45
INPUT_SIZE = 640


class Detector:
    def __init__(self, model_path: str):
        try:
            from tflite_runtime.interpreter import Interpreter
        except ImportError:
            from tensorflow.lite.python.interpreter import Interpreter

        self.interpreter = Interpreter(model_path=model_path)
        self.interpreter.allocate_tensors()

        self.input_details = self.interpreter.get_input_details()
        self.output_details = self.interpreter.get_output_details()

        logger.info(
            f"모델 로드 완료: {model_path} | "
            f"입력 dtype: {self.input_details[0]['dtype']} | "
            f"출력 dtype: {self.output_details[0]['dtype']}"
        )

    @staticmethod
    def _letterbox(frame: np.ndarray) -> tuple[np.ndarray, float, int, int]:
        """비율 유지 letterbox, 패딩값 114."""
        h, w = frame.shape[:2]
        scale = INPUT_SIZE / max(h, w)
        nh, nw = int(h * scale), int(w * scale)
        resized = cv2.resize(frame, (nw, nh))

        padded = np.full((INPUT_SIZE, INPUT_SIZE, 3), 114, dtype=np.uint8)
        pad_top = (INPUT_SIZE - nh) // 2
        pad_left = (INPUT_SIZE - nw) // 2
        padded[pad_top:pad_top + nh, pad_left:pad_left + nw] = resized

        return padded, scale, pad_top, pad_left

    @staticmethod
    def _nms(boxes: np.ndarray, scores: np.ndarray, iou_thresh: float) -> list[int]:
        if len(boxes) == 0:
            return []
        x1, y1, x2, y2 = boxes[:, 0], boxes[:, 1], boxes[:, 2], boxes[:, 3]
        areas = (x2 - x1) * (y2 - y1)
        order = scores.argsort()[::-1]
        keep = []
        while order.size > 0:
            i = order[0]
            keep.append(i)
            xx1 = np.maximum(x1[i], x1[order[1:]])
            yy1 = np.maximum(y1[i], y1[order[1:]])
            xx2 = np.minimum(x2[i], x2[order[1:]])
            yy2 = np.minimum(y2[i], y2[order[1:]])
            w = np.maximum(0, xx2 - xx1)
            h = np.maximum(0, yy2 - yy1)
            iou = (w * h) / (areas[i] + areas[order[1:]] - w * h)
            order = order[1:][iou <= iou_thresh]
        return keep

    def _preprocess(self, frame: np.ndarray) -> tuple[np.ndarray, float, int, int, int, int]:
        orig_h, orig_w = frame.shape[:2]
        padded, scale, pad_top, pad_left = self._letterbox(frame)

        dtype = self.input_details[0]["dtype"]
        if dtype == np.int8:
            input_scale, input_zero_point = self.input_details[0]["quantization"]
            tensor = padded.astype(np.float32) / 255.0
            tensor = tensor / input_scale + input_zero_point
            tensor = np.clip(tensor, -128, 127).astype(np.int8)
        else:
            tensor = padded.astype(np.float32) / 255.0

        return np.expand_dims(tensor, axis=0), scale, pad_top, pad_left, orig_h, orig_w

    def _postprocess(
        self,
        output: np.ndarray,
        scale: float,
        pad_top: int,
        pad_left: int,
        orig_h: int,
        orig_w: int,
    ) -> list[dict]:
        preds = output[0]

        # 역양자화
        if self.output_details[0]["dtype"] == np.int8:
            out_scale, out_zero_point = self.output_details[0]["quantization"]
            preds = (preds.astype(np.float32) - out_zero_point) * out_scale
        else:
            preds = preds.astype(np.float32)

        # [6, 8400] → [8400, 6]
        if preds.shape[0] < preds.shape[-1]:
            preds = preds.T

        boxes_out, scores_out, classes_out = [], [], []
        for pred in preds:
            # tflite는 정규화된 좌표 → 픽셀 단위로 변환
            cx = pred[0] * INPUT_SIZE
            cy = pred[1] * INPUT_SIZE
            w = pred[2] * INPUT_SIZE
            h = pred[3] * INPUT_SIZE

            cls_scores = pred[4:]
            cls_id = int(np.argmax(cls_scores))
            conf = float(cls_scores[cls_id])
            if conf < CONF_THRESH:
                continue

            x1 = (cx - w / 2 - pad_left) / scale
            y1 = (cy - h / 2 - pad_top) / scale
            x2 = (cx + w / 2 - pad_left) / scale
            y2 = (cy + h / 2 - pad_top) / scale
            x1 = max(0, min(x1, orig_w))
            y1 = max(0, min(y1, orig_h))
            x2 = max(0, min(x2, orig_w))
            y2 = max(0, min(y2, orig_h))

            boxes_out.append([x1, y1, x2, y2])
            scores_out.append(conf)
            classes_out.append(cls_id)

        if not boxes_out:
            return []

        boxes_np = np.array(boxes_out)
        scores_np = np.array(scores_out)
        keep = self._nms(boxes_np, scores_np, IOU_THRESH)

        results = []
        for i in keep:
            x1, y1, x2, y2 = boxes_np[i]

            # 1280x720 기준 정규화 좌표
            x_center = round(float((x1 + x2) / 2 / orig_w), 4)
            y_center = round(float((y1 + y2) / 2 / orig_h), 4)
            width = round(float((x2 - x1) / orig_w), 4)
            height = round(float((y2 - y1) / orig_h), 4)

            results.append(
                {
                    "class_id": int(classes_out[i]),
                    "x_center": x_center,
                    "y_center": y_center,
                    "width": width,
                    "height": height,
                }
            )

        return results

    def detect(self, frame: np.ndarray) -> list[dict]:
        """
        frame: BGR numpy array (원본 해상도)
        returns: list of {class_id, x_center, y_center, width, height, box_640}
        """
        tensor, scale, pad_top, pad_left, orig_h, orig_w = self._preprocess(frame)

        self.interpreter.set_tensor(self.input_details[0]["index"], tensor)
        self.interpreter.invoke()
        output = self.interpreter.get_tensor(self.output_details[0]["index"])

        return self._postprocess(output, scale, pad_top, pad_left, orig_h, orig_w)