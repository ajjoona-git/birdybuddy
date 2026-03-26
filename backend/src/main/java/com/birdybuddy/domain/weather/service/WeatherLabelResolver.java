package com.birdybuddy.domain.weather.service;

import java.util.Locale;

public final class WeatherLabelResolver {

    private static final String UNKNOWN_LABEL = "\uC815\uBCF4\uC5C6\uC74C";

    private WeatherLabelResolver() {
    }

    public static String resolve(String rawWeather) {
        if (rawWeather == null || rawWeather.isBlank()) {
            return UNKNOWN_LABEL;
        }

        String normalized = rawWeather.trim().toUpperCase(Locale.ROOT);

        if (containsAny(normalized, "CAVOK", "CLEAR", "NSC", "NCD", "SKC", "FEW")) {
            return "\uB9D1\uC74C";
        }

        if (containsAny(normalized, "TS", "THUNDER")) {
            return "\uB1CC\uC6B0";
        }

        if (containsAny(normalized, "SN", "SG", "GR", "GS", "ICE", "SLEET", "HAIL")) {
            return "\uB208";
        }

        if (containsAny(normalized, "RA", "DZ", "RAIN", "DRIZZLE", "SHRA")) {
            return "\uBE44";
        }

        if (containsAny(normalized, "FG", "FOG")) {
            return "\uC548\uAC1C";
        }

        if (containsAny(normalized, "BR", "HZ", "FU", "DU", "SA", "VA", "MIST", "SMOKE", "DUST", "HAZE")) {
            return "\uC5F0\uBB34";
        }

        return UNKNOWN_LABEL;
    }

    private static boolean containsAny(String source, String... candidates) {
        for (String candidate : candidates) {
            if (source.contains(candidate)) {
                return true;
            }
        }
        return false;
    }
}
