package com.birdybuddy.domain.metarprobe.dto;

public record MetarProbeResponse(
        String requestedUrl,
        String icao,
        String dataType,
        Integer pageNo,
        Integer numOfRows,
        String resultCode,
        String resultMsg,
        String rawResponse
) {
}
