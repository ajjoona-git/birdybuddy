package com.birdybuddy.domain.weather.dto;

import java.time.LocalDateTime;

public record WeatherSourceBundle(
        LocalDateTime fetchedAt,
        KmaAmosFetchResult amos,
        KmaMetarFetchResult metar
) {
}
