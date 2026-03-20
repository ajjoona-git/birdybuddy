package com.birdybuddy.kafka;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import com.birdybuddy.domain.cctv.repository.CctvDetectionRepository;
import com.birdybuddy.domain.cctv.repository.CctvFrameIngestRepository;
import com.birdybuddy.kafka.dto.VideoEventMessage;
import com.birdybuddy.sse.SseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoEventConsumerTest {

    @Mock
    private CctvFrameIngestRepository ingestRepository;

    @Mock
    private CctvDetectionRepository detectionRepository;

    @Mock
    private SseService sseService;

    @InjectMocks
    private VideoEventConsumer videoEventConsumer;

    @Test
    void consumePushesAlertForPersistedBirdMessage() {
        VideoEventMessage message = buildMessage(
                7,
                "2026-03-19T17:24:00",
                List.of(buildDetection(0, 0.5, 0.4, 0.2, 0.1))
        );

        CctvFrameIngest savedIngest = CctvFrameIngest.builder()
                .ingestId(101L)
                .cameraId(7)
                .ingestedAt(LocalDateTime.of(2026, 3, 19, 17, 24, 0))
                .s3Path("s3://birdybuddy/20260319/cam7_172400.jpg")
                .frameWidth(1280)
                .frameHeight(720)
                .modelVersion("yolo")
                .build();

        List<CctvDetection> savedDetections = List.of(
                CctvDetection.builder()
                        .detectionId(1001L)
                        .ingestId(101L)
                        .objectClass("bird")
                        .bboxX(512)
                        .bboxY(252)
                        .bboxW(256)
                        .bboxH(72)
                        .build()
        );

        when(ingestRepository.findFirstByCameraIdAndIngestedAtAndS3Path(
                eq(7),
                any(LocalDateTime.class),
                eq("s3://birdybuddy/20260319/cam7_172400.jpg")
        )).thenReturn(Optional.of(savedIngest));
        when(detectionRepository.findByIngestIdOrderByDetectionIdAsc(101L)).thenReturn(savedDetections);

        videoEventConsumer.consume(message);

        verify(sseService).pushCctvAlert(savedIngest, savedDetections);
    }

    @Test
    void consumeSkipsInvalidMessage() {
        VideoEventMessage message = buildMessage(7, null, List.of());

        videoEventConsumer.consume(message);

        verify(ingestRepository, never()).findFirstByCameraIdAndIngestedAtAndS3Path(any(), any(), any());
        verify(detectionRepository, never()).findByIngestIdOrderByDetectionIdAsc(any());
        verify(sseService, never()).pushCctvAlert(any(), anyList());
    }

    @Test
    void consumeSkipsMessageWithoutValidBirdDetections() {
        VideoEventMessage message = buildMessage(
                1,
                "2026-03-19T17:24:00Z",
                List.of(
                        buildDetection(0, 0.2, 0.3, null, 0.4),
                        buildDetection(1, 0.1, 0.2, 1.5, 1.3)
                )
        );

        videoEventConsumer.consume(message);

        verify(ingestRepository, never()).findFirstByCameraIdAndIngestedAtAndS3Path(any(), any(), any());
        verify(detectionRepository, never()).findByIngestIdOrderByDetectionIdAsc(any());
        verify(sseService, never()).pushCctvAlert(any(), anyList());
    }

    @Test
    void consumeSkipsWhenPersistedRowsAreMissing() {
        VideoEventMessage message = buildMessage(
                3,
                "2026-03-19T17:24:00",
                List.of(buildDetection(0, 0.5, 0.4, 0.2, 0.1))
        );

        when(ingestRepository.findFirstByCameraIdAndIngestedAtAndS3Path(
                eq(3),
                any(LocalDateTime.class),
                eq("s3://birdybuddy/20260319/cam3_172400.jpg")
        )).thenReturn(Optional.empty());

        videoEventConsumer.consume(message);

        verify(detectionRepository, never()).findByIngestIdOrderByDetectionIdAsc(any());
        verify(sseService, never()).pushCctvAlert(any(), anyList());
    }

    private VideoEventMessage buildMessage(Integer camId, String timestamp, List<VideoEventMessage.Detection> detections) {
        VideoEventMessage message = new VideoEventMessage();
        ReflectionTestUtils.setField(message, "camId", camId);
        ReflectionTestUtils.setField(message, "timestamp", timestamp);
        ReflectionTestUtils.setField(message, "s3Path", "s3://birdybuddy/20260319/cam" + camId + "_172400.jpg");
        ReflectionTestUtils.setField(message, "detections", detections);
        return message;
    }

    private VideoEventMessage.Detection buildDetection(Integer classId, Double xCenter, Double yCenter, Double width, Double height) {
        VideoEventMessage.Detection detection = new VideoEventMessage.Detection();
        ReflectionTestUtils.setField(detection, "classId", classId);
        ReflectionTestUtils.setField(detection, "xCenter", xCenter);
        ReflectionTestUtils.setField(detection, "yCenter", yCenter);
        ReflectionTestUtils.setField(detection, "width", width);
        ReflectionTestUtils.setField(detection, "height", height);
        return detection;
    }
}
