package com.birdybuddy.domain.metarprobe.dto;

public record MetarProbeResponse(
        String icao,
        String dataType,
        Integer pageNo,
        Integer numOfRows,
        String resultCode,
        String resultMsg,
        String rawResponse
) {
}
