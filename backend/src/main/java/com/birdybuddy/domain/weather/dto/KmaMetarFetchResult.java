package com.birdybuddy.domain.weather.dto;

import java.time.LocalDateTime;

public record KmaMetarFetchResult(
        LocalDateTime requestedAt,
        String airportIcaoCode,
        KmaMetarObservation observation,
        String rawResponse
) {
}
