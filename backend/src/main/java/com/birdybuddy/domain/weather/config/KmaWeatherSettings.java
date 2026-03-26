package com.birdybuddy.domain.weather.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KmaWeatherSettings {

    private final String apiHubBaseUrl;
    private final String authKey;
    private final String airportIcaoCode;
    private final Integer airportStationCode;
    private final Integer amosLookbackMinutes;
    private final Integer metarNumOfRows;
    private final Integer cacheTtlMinutes;
    private final Integer connectTimeoutMillis;
    private final Integer readTimeoutMillis;

    public KmaWeatherSettings(
            @Value("${app.weather.kma.api-hub-base-url:https://apihub.kma.go.kr}") String apiHubBaseUrl,
            @Value("${app.weather.kma.auth-key:}") String authKey,
            @Value("${app.weather.kma.airport-icao-code:RKSI}") String airportIcaoCode,
            @Value("${app.weather.kma.airport-station-code:113}") Integer airportStationCode,
            @Value("${app.weather.kma.amos-lookback-minutes:10}") Integer amosLookbackMinutes,
            @Value("${app.weather.kma.metar-num-of-rows:1}") Integer metarNumOfRows,
            @Value("${app.weather.kma.cache-ttl-minutes:60}") Integer cacheTtlMinutes,
            @Value("${app.weather.kma.connect-timeout-millis:5000}") Integer connectTimeoutMillis,
            @Value("${app.weather.kma.read-timeout-millis:12000}") Integer readTimeoutMillis
    ) {
        this.apiHubBaseUrl = apiHubBaseUrl;
        this.authKey = authKey;
        this.airportIcaoCode = airportIcaoCode;
        this.airportStationCode = airportStationCode;
        this.amosLookbackMinutes = amosLookbackMinutes;
        this.metarNumOfRows = metarNumOfRows;
        this.cacheTtlMinutes = cacheTtlMinutes;
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public String apiHubBaseUrl() {
        return apiHubBaseUrl;
    }

    public String authKey() {
        return authKey;
    }

    public String airportIcaoCode() {
        return airportIcaoCode;
    }

    public Integer airportStationCode() {
        return airportStationCode;
    }

    public Integer amosLookbackMinutes() {
        return amosLookbackMinutes;
    }

    public Integer metarNumOfRows() {
        return metarNumOfRows;
    }

    public Integer cacheTtlMinutes() {
        return cacheTtlMinutes;
    }

    public Integer connectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public Integer readTimeoutMillis() {
        return readTimeoutMillis;
    }
}
