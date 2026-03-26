package com.birdybuddy.domain.weather.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherLabelResolverTest {

    private static final String CLEAR = "\uB9D1\uC74C";
    private static final String RAIN = "\uBE44";
    private static final String SNOW = "\uB208";
    private static final String FOG = "\uC548\uAC1C";
    private static final String HAZE = "\uC5F0\uBB34";
    private static final String UNKNOWN = "\uC815\uBCF4\uC5C6\uC74C";

    @Test
    void resolvesClearConditions() {
        assertThat(WeatherLabelResolver.resolve("CAVOK")).isEqualTo(CLEAR);
        assertThat(WeatherLabelResolver.resolve("clear sky")).isEqualTo(CLEAR);
    }

    @Test
    void resolvesRainConditions() {
        assertThat(WeatherLabelResolver.resolve("RA")).isEqualTo(RAIN);
        assertThat(WeatherLabelResolver.resolve("light rain")).isEqualTo(RAIN);
    }

    @Test
    void resolvesSnowConditions() {
        assertThat(WeatherLabelResolver.resolve("SN")).isEqualTo(SNOW);
        assertThat(WeatherLabelResolver.resolve("hail")).isEqualTo(SNOW);
    }

    @Test
    void resolvesFogAndHazeConditions() {
        assertThat(WeatherLabelResolver.resolve("FG")).isEqualTo(FOG);
        assertThat(WeatherLabelResolver.resolve("HZ")).isEqualTo(HAZE);
    }

    @Test
    void returnsUnknownWhenBlankOrUnsupported() {
        assertThat(WeatherLabelResolver.resolve(null)).isEqualTo(UNKNOWN);
        assertThat(WeatherLabelResolver.resolve("")).isEqualTo(UNKNOWN);
        assertThat(WeatherLabelResolver.resolve("UNKNOWN_WEATHER")).isEqualTo(UNKNOWN);
    }
}
