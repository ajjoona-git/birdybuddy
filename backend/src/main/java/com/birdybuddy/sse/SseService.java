package com.birdybuddy.sse;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import com.birdybuddy.domain.cctv.service.CctvService;
import com.birdybuddy.kafka.dto.RadarEventMessage;
import com.birdybuddy.sse.dto.RadarSseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SseService {

    private static final long TIMEOUT = 30 * 60 * 1000L; // 30분

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();
    private final CctvService cctvService;

    public SseService(CctvService cctvService) {
        this.cctvService = cctvService;
    }

    public SseEmitter subscribe() {
        Long id = idGenerator.incrementAndGet();
        SseEmitter emitter = new SseEmitter(TIMEOUT);

        emitter.onCompletion(() -> emitters.remove(id));
        emitter.onTimeout(() -> emitters.remove(id));
        emitter.onError(e -> emitters.remove(id));

        emitters.put(id, emitter);
        log.debug("SSE 구독 등록: id={}, 현재 구독자={}", id, emitters.size());
        return emitter;
    }

    public void pushCctvAlert(CctvFrameIngest ingest, List<CctvDetection> detections) {
        send("cctv-alert", cctvService.toLogResponse(ingest, detections));
    }

    public void pushRadarUpdate(RadarEventMessage message) {
        RadarSseResponse response = toRadarSseResponse(message);
        send("radar-update", response);
    }

    private RadarSseResponse toRadarSseResponse(RadarEventMessage message) {
        RadarSseResponse.RadarBirdDto bird = new RadarSseResponse.RadarBirdDto(
                message.getTrackId(),
                message.getX(),
                message.getY(),
                message.getAltitude()
        );
        return new RadarSseResponse(message.getSensorId(), List.of(bird));
    }

    private void send(String eventName, Object data) {
        emitters.forEach((id, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException e) {
                emitter.completeWithError(e);
                emitters.remove(id);
            }
        });
    }
}
