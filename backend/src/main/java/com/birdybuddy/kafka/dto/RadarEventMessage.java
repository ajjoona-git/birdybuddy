package com.birdybuddy.kafka.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Kafka radar.transformed 토픽 메시지 구조
 * Spark Streaming이 좌표 변환 후 발행
 */
@Getter
@NoArgsConstructor
public class RadarEventMessage {

    @JsonProperty("sensor_id")
    private Integer sensorId;

    @JsonProperty("track_id")
    private Integer trackId;

    private Double x;

    private Double y;

    private Double altitude;

    private String timestamp;
}
