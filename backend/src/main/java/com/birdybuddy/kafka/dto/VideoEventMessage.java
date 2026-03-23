package com.birdybuddy.kafka.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Kafka bird.detection 토픽 메시지 구조
 * YOLO 서버가 이벤트(새 감지) 발생 시 발행
 */
@Getter
@NoArgsConstructor
public class VideoEventMessage {

    @JsonProperty("cam_id")
    private Integer camId;

    private String timestamp;

    @JsonProperty("s3_path")
    private String s3Path;

    private List<Detection> detections;

    @Getter
    @NoArgsConstructor
    public static class Detection {

        @JsonProperty("class_id")
        private Integer classId;

        @JsonProperty("x_center")
        private Double xCenter;

        @JsonProperty("y_center")
        private Double yCenter;

        private Double width;
        private Double height;
    }
}
