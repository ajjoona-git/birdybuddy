package com.birdybuddy.domain.weather.dto;

public record ShortStatusResponse(
        String serverTime,
        Double temp,
        Double windSpeed,
        String windDirection,
        String weather
) {
}
