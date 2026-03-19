package com.birdybuddy.kafka;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import com.birdybuddy.domain.cctv.repository.CctvDetectionRepository;
import com.birdybuddy.domain.cctv.repository.CctvFrameIngestRepository;
import com.birdybuddy.kafka.dto.VideoEventMessage;
import com.birdybuddy.sse.SseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    void consumeSavesIngestAndDetectionsForValidMessage() {
        VideoEventMessage message = buildMessage(
                7,
                "2026-03-19T17:24:00",
                List.of(buildDetection(0.5, 0.4, 0.2, 0.1))
        );

        CctvFrameIngest savedIngest = CctvFrameIngest.builder()
                .ingestId(101L)
                .cameraId(7)
                .ingestedAt(LocalDateTime.of(2026, 3, 19, 17, 24, 0))
                .s3Path("s3://birdybuddy/20260319/cam7_172400.jpg")
                .frameWidth(640)
                .frameHeight(640)
                .modelVersion("yolo")
                .build();

        when(ingestRepository.save(any(CctvFrameIngest.class))).thenReturn(savedIngest);
        when(detectionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        videoEventConsumer.consume(message);

        ArgumentCaptor<CctvFrameIngest> ingestCaptor = ArgumentCaptor.forClass(CctvFrameIngest.class);
        verify(ingestRepository).save(ingestCaptor.capture());

        CctvFrameIngest ingest = ingestCaptor.getValue();
        assertThat(ingest.getCameraId()).isEqualTo(7);
        assertThat(ingest.getS3Path()).isEqualTo("s3://birdybuddy/20260319/cam7_172400.jpg");
        assertThat(ingest.getFrameWidth()).isEqualTo(640);
        assertThat(ingest.getFrameHeight()).isEqualTo(640);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CctvDetection>> detectionsCaptor = ArgumentCaptor.forClass(List.class);
        verify(detectionRepository).saveAll(detectionsCaptor.capture());

        List<CctvDetection> detections = detectionsCaptor.getValue();
        assertThat(detections).hasSize(1);
        assertThat(detections.getFirst().getBboxX()).isEqualTo(256);
        assertThat(detections.getFirst().getBboxY()).isEqualTo(224);
        assertThat(detections.getFirst().getBboxW()).isEqualTo(128);
        assertThat(detections.getFirst().getBboxH()).isEqualTo(64);

        verify(sseService).pushCctvAlert(savedIngest, detections);
    }

    @Test
    void consumeSkipsInvalidMessage() {
        VideoEventMessage message = buildMessage(7, null, List.of());

        videoEventConsumer.consume(message);

        verify(ingestRepository, never()).save(any());
        verify(detectionRepository, never()).saveAll(anyList());
        verify(sseService, never()).pushCctvAlert(any(), anyList());
    }

    @Test
    void consumeFiltersIncompleteDetectionsAndClampsPixels() {
        VideoEventMessage message = buildMessage(
                1,
                "2026-03-19T17:24:00Z",
                List.of(
                        buildDetection(0.2, 0.3, null, 0.4),
                        buildDetection(0.1, 0.2, 1.5, 1.3)
                )
        );

        CctvFrameIngest savedIngest = CctvFrameIngest.builder()
                .ingestId(55L)
                .cameraId(1)
                .ingestedAt(LocalDateTime.of(2026, 3, 19, 17, 24, 0))
                .s3Path("s3://birdybuddy/20260319/cam1_172400.jpg")
                .frameWidth(640)
                .frameHeight(640)
                .modelVersion("yolo")
                .build();

        when(ingestRepository.save(any(CctvFrameIngest.class))).thenReturn(savedIngest);
        when(detectionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        videoEventConsumer.consume(message);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CctvDetection>> detectionsCaptor = ArgumentCaptor.forClass(List.class);
        verify(detectionRepository).saveAll(detectionsCaptor.capture());

        List<CctvDetection> detections = detectionsCaptor.getValue();
        assertThat(detections).hasSize(1);
        assertThat(detections.getFirst().getBboxX()).isEqualTo(0);
        assertThat(detections.getFirst().getBboxY()).isEqualTo(0);
        assertThat(detections.getFirst().getBboxW()).isEqualTo(640);
        assertThat(detections.getFirst().getBboxH()).isEqualTo(640);
    }

    private VideoEventMessage buildMessage(Integer camId, String timestamp, List<VideoEventMessage.Detection> detections) {
        VideoEventMessage message = new VideoEventMessage();
        ReflectionTestUtils.setField(message, "camId", camId);
        ReflectionTestUtils.setField(message, "timestamp", timestamp);
        ReflectionTestUtils.setField(message, "s3Path", "s3://birdybuddy/20260319/cam" + camId + "_172400.jpg");
        ReflectionTestUtils.setField(message, "detections", detections);
        return message;
    }

    private VideoEventMessage.Detection buildDetection(Double xCenter, Double yCenter, Double width, Double height) {
        VideoEventMessage.Detection detection = new VideoEventMessage.Detection();
        ReflectionTestUtils.setField(detection, "xCenter", xCenter);
        ReflectionTestUtils.setField(detection, "yCenter", yCenter);
        ReflectionTestUtils.setField(detection, "width", width);
        ReflectionTestUtils.setField(detection, "height", height);
        return detection;
    }
}
