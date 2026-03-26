package com.birdybuddy.sse.dto;

import java.util.List;

/**
 * SSE radar-update 이벤트 응답 DTO
 * 프론트엔드 RadarBirdResponse 타입과 일치
 */
public record RadarSseResponse(
        Integer radarId,
        List<RadarBirdDto> birds
) {
    public record RadarBirdDto(
            Integer birdId,
            Double x,
            Double y,
            Integer z
    ) {}
}
