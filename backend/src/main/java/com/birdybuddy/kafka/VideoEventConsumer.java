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
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class VideoEventConsumer {

    private static final int BIRD_CLASS_ID = 0;
    private static final int LOOKUP_ATTEMPTS = 20;
    private static final long LOOKUP_DELAY_MS = 250L;

    private final CctvFrameIngestRepository ingestRepository;
    private final CctvDetectionRepository detectionRepository;
    private final SseService sseService;

    @Transactional(readOnly = true)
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

        List<VideoEventMessage.Detection> birdDetections = extractBirdDetections(message);
        if (birdDetections.isEmpty()) {
            log.warn("Skip CCTV event without valid bird detections: camId={}, timestamp={}",
                    message.getCamId(), message.getTimestamp());
            return;
        }

        CctvFrameIngest ingest = awaitPersistedIngest(message);
        if (ingest == null) {
            log.warn("Skip CCTV alert because persisted ingest was not found: camId={}, timestamp={}, s3Path={}",
                    message.getCamId(), message.getTimestamp(), message.getS3Path());
            return;
        }

        List<CctvDetection> detections = detectionRepository.findByIngestIdOrderByDetectionIdAsc(ingest.getIngestId());
        if (detections.isEmpty()) {
            log.warn("Skip CCTV alert because persisted detections were not found: ingestId={}, cameraId={}",
                    ingest.getIngestId(), ingest.getCameraId());
            return;
        }

        sseService.pushCctvAlert(ingest, detections);
        log.info("Delivered CCTV alert: ingestId={}, cameraId={}, detections={}",
                ingest.getIngestId(), ingest.getCameraId(), detections.size());
    }

    private CctvFrameIngest awaitPersistedIngest(VideoEventMessage message) {
        LocalDateTime ingestedAt = parseTimestamp(message.getTimestamp());

        for (int attempt = 1; attempt <= LOOKUP_ATTEMPTS; attempt++) {
            Optional<CctvFrameIngest> ingest = ingestRepository.findFirstByCameraIdAndIngestedAtAndS3Path(
                    message.getCamId(),
                    ingestedAt,
                    message.getS3Path()
            );
            if (ingest.isPresent()) {
                return ingest.get();
            }

            if (attempt < LOOKUP_ATTEMPTS) {
                pauseBeforeRetry();
            }
        }

        return null;
    }

    private List<VideoEventMessage.Detection> extractBirdDetections(VideoEventMessage message) {
        if (message.getDetections() == null) {
            return List.of();
        }

        return message.getDetections().stream()
                .filter(this::isValidBirdDetection)
                .toList();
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

    private void pauseBeforeRetry() {
        try {
            Thread.sleep(LOOKUP_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for CCTV ingest persistence");
        }
    }

    private boolean isValid(VideoEventMessage message) {
        return message != null
                && message.getCamId() != null
                && message.getTimestamp() != null
                && !message.getTimestamp().isBlank()
                && message.getS3Path() != null
                && !message.getS3Path().isBlank();
    }

    private boolean isValidBirdDetection(VideoEventMessage.Detection detection) {
        return detection != null
                && Objects.equals(detection.getClassId(), BIRD_CLASS_ID)
                && detection.getXCenter() != null
                && detection.getYCenter() != null
                && detection.getWidth() != null
                && detection.getHeight() != null;
    }
}
