package com.birdybuddy.kafka;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import com.birdybuddy.domain.cctv.repository.CctvDetectionRepository;
import com.birdybuddy.domain.cctv.repository.CctvFrameIngestRepository;
import com.birdybuddy.kafka.dto.VideoEventMessage;
import com.birdybuddy.sse.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoEventConsumer {

    private static final int FRAME_SIZE = 640;

    private final CctvFrameIngestRepository ingestRepository;
    private final CctvDetectionRepository detectionRepository;
    private final SseService sseService;

    @Transactional
    @KafkaListener(
            topics = "${app.kafka.detection-topic}",
            containerFactory = "videoEventListenerContainerFactory"
    )
    public void consume(VideoEventMessage message) {
        if (!isValid(message)) {
            log.warn("Skip invalid CCTV event: camId={}, timestamp={}",
                    message == null ? null : message.getCamId(),
                    message == null ? null : message.getTimestamp());
            return;
        }

        CctvFrameIngest ingest = saveIngest(message);
        List<CctvDetection> detections = saveDetections(message, ingest);
        sseService.pushCctvAlert(ingest, detections);

        log.info("Saved CCTV event: ingestId={}, cameraId={}, detections={}",
                ingest.getIngestId(), ingest.getCameraId(), detections.size());
    }

    private CctvFrameIngest saveIngest(VideoEventMessage message) {
        CctvFrameIngest ingest = CctvFrameIngest.builder()
                .cameraId(message.getCamId())
                .ingestedAt(parseTimestamp(message.getTimestamp()))
                .s3Path(message.getS3Path())
                .frameWidth(FRAME_SIZE)
                .frameHeight(FRAME_SIZE)
                .modelVersion("yolo")
                .build();
        return ingestRepository.save(ingest);
    }

    private List<CctvDetection> saveDetections(VideoEventMessage message, CctvFrameIngest ingest) {
        if (message.getDetections() == null) {
            return List.of();
        }

        List<CctvDetection> detections = message.getDetections().stream()
                .filter(this::isValidDetection)
                .map(detection -> CctvDetection.builder()
                        .ingestId(ingest.getIngestId())
                        .objectClass("bird")
                        .bboxX(toPixel(detection.getXCenter() - detection.getWidth() / 2))
                        .bboxY(toPixel(detection.getYCenter() - detection.getHeight() / 2))
                        .bboxW(toPixel(detection.getWidth()))
                        .bboxH(toPixel(detection.getHeight()))
                        .build())
                .toList();

        if (detections.isEmpty()) {
            return List.of();
        }

        return detectionRepository.saveAll(detections);
    }

    private LocalDateTime parseTimestamp(String timestamp) {
        try {
            return LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {
        }

        try {
            return OffsetDateTime.parse(timestamp, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
        }

        try {
            return Instant.parse(timestamp).atZone(ZoneId.systemDefault()).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
        }

        throw new IllegalArgumentException("Unsupported timestamp format: " + timestamp);
    }

    private int toPixel(double normalized) {
        int pixel = (int) Math.round(normalized * FRAME_SIZE);
        return Math.max(0, Math.min(FRAME_SIZE, pixel));
    }

    private boolean isValid(VideoEventMessage message) {
        return message != null
                && message.getCamId() != null
                && message.getTimestamp() != null
                && !message.getTimestamp().isBlank();
    }

    private boolean isValidDetection(VideoEventMessage.Detection detection) {
        return detection != null
                && detection.getXCenter() != null
                && detection.getYCenter() != null
                && detection.getWidth() != null
                && detection.getHeight() != null;
    }
}
