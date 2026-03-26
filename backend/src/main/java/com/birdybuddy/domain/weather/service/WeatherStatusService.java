package com.birdybuddy.domain.weather.service;

import com.birdybuddy.domain.weather.client.KmaWeatherApiClient;
import com.birdybuddy.domain.weather.dto.KmaAmosFetchResult;
import com.birdybuddy.domain.weather.dto.KmaMetarFetchResult;
import com.birdybuddy.domain.weather.dto.WeatherSourceBundle;
import com.birdybuddy.domain.weather.config.KmaWeatherSettings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherStatusService {

    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final KmaWeatherApiClient kmaWeatherApiClient;
    private final KmaWeatherSettings settings;
    private final Clock clock = Clock.system(KOREA_ZONE);
    private volatile WeatherSourceBundle cachedWeatherSources;

    public WeatherSourceBundle fetchWeatherSources() {
        WeatherSourceBundle currentCache = cachedWeatherSources;
        if (isFresh(currentCache)) {
            return currentCache;
        }

        synchronized (this) {
            currentCache = cachedWeatherSources;
            if (isFresh(currentCache)) {
                return currentCache;
            }

            WeatherSourceBundle refreshed = fetchFreshWeatherSources();
            WeatherSourceBundle merged = mergeWithCurrentCache(refreshed, currentCache);
            if (hasUsableSource(merged)) {
                cachedWeatherSources = merged;
                return merged;
            }

            if (currentCache != null) {
                log.warn("Keeping stale cached weather data because refresh returned no usable source.");
                return currentCache;
            }

            return refreshed;
        }
    }

    private WeatherSourceBundle fetchFreshWeatherSources() {
        return new WeatherSourceBundle(
                LocalDateTime.now(clock),
                fetchAmosSafely(),
                fetchMetarSafely()
        );
    }

    private WeatherSourceBundle mergeWithCurrentCache(WeatherSourceBundle refreshed, WeatherSourceBundle currentCache) {
        if (refreshed == null || currentCache == null) {
            return refreshed;
        }

        return new WeatherSourceBundle(
                refreshed.fetchedAt(),
                refreshed.amos() != null ? refreshed.amos() : currentCache.amos(),
                refreshed.metar() != null ? refreshed.metar() : currentCache.metar()
        );
    }

    private boolean isFresh(WeatherSourceBundle weatherSourceBundle) {
        if (weatherSourceBundle == null || weatherSourceBundle.fetchedAt() == null) {
            return false;
        }

        Duration cacheAge = Duration.between(weatherSourceBundle.fetchedAt(), LocalDateTime.now(clock));
        return cacheAge.compareTo(Duration.ofMinutes(settings.cacheTtlMinutes())) < 0;
    }

    private boolean hasUsableSource(WeatherSourceBundle weatherSourceBundle) {
        return weatherSourceBundle != null
                && (weatherSourceBundle.amos() != null || weatherSourceBundle.metar() != null);
    }

    private KmaAmosFetchResult fetchAmosSafely() {
        try {
            return kmaWeatherApiClient.fetchLatestAmosRaw();
        } catch (RuntimeException exception) {
            log.warn("Failed to fetch AMOS weather data.", exception);
            return null;
        }
    }

    private KmaMetarFetchResult fetchMetarSafely() {
        try {
            return kmaWeatherApiClient.fetchLatestMetar();
        } catch (RuntimeException exception) {
            log.warn("Failed to fetch METAR weather data.", exception);
            return null;
        }
    }
}
