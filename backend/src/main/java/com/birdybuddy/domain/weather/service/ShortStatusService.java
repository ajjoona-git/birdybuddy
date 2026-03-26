package com.birdybuddy.domain.weather.service;

import com.birdybuddy.domain.weather.dto.KmaAmosFetchResult;
import com.birdybuddy.domain.weather.dto.KmaAmosObservation;
import com.birdybuddy.domain.weather.dto.KmaMetarFetchResult;
import com.birdybuddy.domain.weather.dto.KmaMetarObservation;
import com.birdybuddy.domain.weather.dto.ShortStatusResponse;
import com.birdybuddy.domain.weather.dto.WeatherSourceBundle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ShortStatusService {

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter SERVER_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final double KNOT_TO_MPS = 0.514444;

    private final WeatherStatusService weatherStatusService;
    private final Clock clock = Clock.system(KOREA_ZONE);

    public ShortStatusResponse getStatus() {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        WeatherSourceBundle weatherSources = weatherStatusService.fetchWeatherSources();

        KmaAmosObservation amosObservation = extractAmosObservation(weatherSources);
        KmaMetarObservation metarObservation = extractMetarObservation(weatherSources);

        Double temperature = roundToOneDecimal(firstNonNull(
                amosObservation == null ? null : amosObservation.temperatureCelsius(),
                metarObservation == null ? null : metarObservation.airTemperatureCelsius()
        ));

        Double windSpeed = roundToOneDecimal(firstNonNull(
                amosObservation == null ? null : amosObservation.windSpeed10MinMps(),
                amosObservation == null ? null : amosObservation.windSpeed2MinMps(),
                metarObservation == null ? null : toMetersPerSecond(metarObservation.meanWindSpeedKt())
        ));

        Integer windDirectionDeg = firstNonNull(
                amosObservation == null ? null : amosObservation.windDirection10MinDeg(),
                amosObservation == null ? null : amosObservation.windDirection2MinDeg(),
                metarObservation == null ? null : metarObservation.meanWindDirectionDeg()
        );

        return new ShortStatusResponse(
                now.format(SERVER_TIME_FORMATTER),
                temperature,
                windSpeed,
                WindDirectionLabelResolver.resolve(windDirectionDeg),
                WeatherLabelResolver.resolve(metarObservation == null ? null : metarObservation.presentWeather())
        );
    }

    private KmaAmosObservation extractAmosObservation(WeatherSourceBundle bundle) {
        KmaAmosFetchResult amos = bundle == null ? null : bundle.amos();
        return amos == null ? null : amos.observation();
    }

    private KmaMetarObservation extractMetarObservation(WeatherSourceBundle bundle) {
        KmaMetarFetchResult metar = bundle == null ? null : bundle.metar();
        return metar == null ? null : metar.observation();
    }

    private Double toMetersPerSecond(Double knots) {
        return knots == null ? null : knots * KNOT_TO_MPS;
    }

    @SafeVarargs
    private <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private Double roundToOneDecimal(Double value) {
        if (value == null) {
            return null;
        }
        return Math.round(value * 10.0) / 10.0;
    }
}
