package com.birdybuddy.domain.weather.dto;

import java.time.LocalDateTime;

public record KmaAmosFetchResult(
        LocalDateTime requestedAt,
        Integer stationCode,
        Integer lookbackMinutes,
        KmaAmosObservation observation,
        String rawResponse
) {
}
