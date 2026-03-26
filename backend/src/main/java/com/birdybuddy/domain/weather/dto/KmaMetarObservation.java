package com.birdybuddy.domain.weather.dto;

import java.time.LocalDateTime;

public record KmaMetarObservation(
        String airportIcaoCode,
        LocalDateTime observedAt,
        Double airTemperatureCelsius,
        Integer meanWindDirectionDeg,
        Double meanWindSpeedKt,
        String presentWeather,
        String rawMetarXml
) {
}
