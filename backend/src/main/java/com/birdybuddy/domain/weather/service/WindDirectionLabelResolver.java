package com.birdybuddy.domain.weather.service;

public final class WindDirectionLabelResolver {

    public static final String CALM_LABEL = "\uBB34\uD48D";
    private static final double SECTOR_SIZE = 22.5;
    private static final double HALF_SECTOR_SIZE = SECTOR_SIZE / 2.0;
    private static final String[] LABELS = {
            "\uBD81",
            "\uBD81\uBD81\uB3D9",
            "\uBD81\uB3D9",
            "\uB3D9\uBD81\uB3D9",
            "\uB3D9",
            "\uB3D9\uB0A8\uB3D9",
            "\uB0A8\uB3D9",
            "\uB0A8\uB0A8\uB3D9",
            "\uB0A8",
            "\uB0A8\uB0A8\uC11C",
            "\uB0A8\uC11C",
            "\uC11C\uB0A8\uC11C",
            "\uC11C",
            "\uC11C\uBD81\uC11C",
            "\uBD81\uC11C",
            "\uBD81\uBD81\uC11C"
    };

    private WindDirectionLabelResolver() {
    }

    public static String resolve(Integer windDirectionDeg) {
        return windDirectionDeg == null ? CALM_LABEL : resolve(windDirectionDeg.doubleValue());
    }

    public static String resolve(Double windDirectionDeg) {
        if (windDirectionDeg == null || windDirectionDeg.isNaN() || windDirectionDeg.isInfinite()) {
            return CALM_LABEL;
        }

        double normalized = normalize(windDirectionDeg);
        int index = (int) Math.floor((normalized + HALF_SECTOR_SIZE) / SECTOR_SIZE) % LABELS.length;
        return LABELS[index];
    }

    private static double normalize(double value) {
        double normalized = value % 360.0;
        return normalized < 0 ? normalized + 360.0 : normalized;
    }
}
