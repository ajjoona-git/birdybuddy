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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
            topics = "video-events",
            containerFactory = "videoEventListenerContainerFactory"
    )
    public void consume(VideoEventMessage message) {
        log.debug("Kafka 수신: cam_id={}, timestamp={}", message.getCamId(), message.getTimestamp());

        CctvFrameIngest ingest = saveIngest(message);
        saveDetections(message, ingest);
        sseService.pushCctvAlert(ingest, message.getDetections());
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

    private void saveDetections(VideoEventMessage message, CctvFrameIngest ingest) {
        if (message.getDetections() == null) return;

        List<CctvDetection> detections = message.getDetections().stream()
                .map(d -> CctvDetection.builder()
                        .ingestId(ingest.getIngestId())
                        .objectClass("bird")
                        .bboxX(toPixel(d.getXCenter() - d.getWidth()  / 2))
                        .bboxY(toPixel(d.getYCenter() - d.getHeight() / 2))
                        .bboxW(toPixel(d.getWidth()))
                        .bboxH(toPixel(d.getHeight()))
                        .build())
                .toList();

        detectionRepository.saveAll(detections);
    }

    private LocalDateTime parseTimestamp(String timestamp) {
        return LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private int toPixel(double normalized) {
        return (int) (normalized * FRAME_SIZE);
    }
}
