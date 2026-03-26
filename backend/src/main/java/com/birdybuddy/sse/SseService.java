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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class SseService {

    private static final long TIMEOUT = 30 * 60 * 1000L; // 30분
    private static final double RADAR_RADIUS = 5000.0; // 레이더 최대 탐지 거리 (m)
    private static final long BATCH_INTERVAL_MS = 1000L; // 배치 전송 간격 (1초)

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();
    private final CctvService cctvService;

    // Radar 데이터 버퍼 (여러 마리를 모아서 전송)
    private final List<RadarSseResponse.RadarBirdDto> birdBuffer = new ArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public SseService(CctvService cctvService) {
        this.cctvService = cctvService;
        // 주기적으로 버퍼 flush
        scheduler.scheduleAtFixedRate(this::flushRadarBuffer, BATCH_INTERVAL_MS, BATCH_INTERVAL_MS, TimeUnit.MILLISECONDS);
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
        RadarSseResponse.RadarBirdDto bird = toBirdDto(message);
        synchronized (birdBuffer) {
            birdBuffer.add(bird);
        }
    }

    private void flushRadarBuffer() {
        List<RadarSseResponse.RadarBirdDto> birdsToSend;
        synchronized (birdBuffer) {
            if (birdBuffer.isEmpty()) {
                return;
            }
            birdsToSend = new ArrayList<>(birdBuffer);
            birdBuffer.clear();
        }
        RadarSseResponse response = new RadarSseResponse(1, birdsToSend);
        send("radar-update", response);
    }

    private RadarSseResponse.RadarBirdDto toBirdDto(RadarEventMessage message) {
        // x, y: 레이더 반지름 기준 정규화 (-1.0 ~ 1.0), 소수점 2자리
        double normalizedX = Math.round(message.getX() / RADAR_RADIUS * 100.0) / 100.0;
        double normalizedY = Math.round(message.getY() / RADAR_RADIUS * 100.0) / 100.0;
        // z: 고도 정수 변환
        int altitude = message.getAltitude() != null ? message.getAltitude().intValue() : 0;

        return new RadarSseResponse.RadarBirdDto(
                message.getTrackId(),
                normalizedX,
                normalizedY,
                altitude
        );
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
