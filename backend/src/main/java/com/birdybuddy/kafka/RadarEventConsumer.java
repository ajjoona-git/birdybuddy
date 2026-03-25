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
        if (!isValid(message)) {
            log.warn("Skip invalid radar event: sensorId={}, trackId={}",
                    message == null ? null : message.getSensorId(),
                    message == null ? null : message.getTrackId());
            return;
        }

        sseService.pushRadarUpdate(message);
        log.debug("Delivered radar update: sensorId={}, trackId={}, x={}, y={}, altitude={}",
                message.getSensorId(), message.getTrackId(),
                message.getX(), message.getY(), message.getAltitude());
    }

    private boolean isValid(RadarEventMessage message) {
        return message != null
                && message.getSensorId() != null
                && message.getTrackId() != null
                && message.getX() != null
                && message.getY() != null;
    }
}
