package com.birdybuddy.kafka.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Kafka radar.transformed 토픽 배치 메시지 구조
 * Spark Streaming이 1초 micro-batch 내 전체 track을 묶어서 발행
 */
@Getter
@NoArgsConstructor
public class RadarEventMessage {

    @JsonProperty("sensor_id")
    private Integer sensorId;

    private List<Track> tracks;

    @Getter
    @NoArgsConstructor
    public static class Track {
        @JsonProperty("track_id")
        private Integer trackId;

        private Double x;

        private Double y;

        private Double altitude;
    }
}
