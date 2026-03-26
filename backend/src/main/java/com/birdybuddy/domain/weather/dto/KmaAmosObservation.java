package com.birdybuddy.domain.weather.dto;

import java.time.LocalDateTime;

public record KmaAmosObservation(
        Integer stationCode,
        LocalDateTime observedAt,
        Double temperatureCelsius,
        Integer humidityPercent,
        Double seaLevelPressureHpa,
        Double localPressureHpa,
        Integer windDirection2MinDeg,
        Double windSpeed2MinMps,
        Integer windDirection10MinDeg,
        Double windSpeed10MinMps
) {
}
