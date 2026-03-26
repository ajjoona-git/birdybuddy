package com.birdybuddy.kafka;

import com.birdybuddy.kafka.dto.RadarEventMessage;
import com.birdybuddy.sse.SseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RadarEventConsumer {

    private final SseService sseService;

    @KafkaListener(
            topics = "${app.kafka.radar-transformed-topic}",
            containerFactory = "radarEventListenerContainerFactory"
    )
    public void consume(RadarEventMessage message) {
        if (message == null || message.getSensorId() == null || message.getTracks() == null) {
            log.warn("Skip invalid radar batch event");
            return;
        }

        sseService.pushRadarBatch(message);
        log.debug("Delivered radar batch: sensorId={}, tracks={}",
                message.getSensorId(), message.getTracks().size());
    }
}
