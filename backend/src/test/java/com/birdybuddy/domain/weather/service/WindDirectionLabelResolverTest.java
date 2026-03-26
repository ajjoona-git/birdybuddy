package com.birdybuddy.domain.weather.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WindDirectionLabelResolverTest {

    private static final String CALM = "\uBB34\uD48D";
    private static final String NORTH = "\uBD81";
    private static final String NORTH_NORTHEAST = "\uBD81\uBD81\uB3D9";
    private static final String NORTHEAST = "\uBD81\uB3D9";
    private static final String EAST_NORTHEAST = "\uB3D9\uBD81\uB3D9";
    private static final String EAST = "\uB3D9";
    private static final String EAST_SOUTHEAST = "\uB3D9\uB0A8\uB3D9";
    private static final String SOUTHEAST = "\uB0A8\uB3D9";
    private static final String SOUTH_SOUTHEAST = "\uB0A8\uB0A8\uB3D9";
    private static final String SOUTH = "\uB0A8";
    private static final String SOUTH_SOUTHWEST = "\uB0A8\uB0A8\uC11C";
    private static final String SOUTHWEST = "\uB0A8\uC11C";
    private static final String WEST_SOUTHWEST = "\uC11C\uB0A8\uC11C";
    private static final String WEST = "\uC11C";
    private static final String WEST_NORTHWEST = "\uC11C\uBD81\uC11C";
    private static final String NORTHWEST = "\uBD81\uC11C";
    private static final String NORTH_NORTHWEST = "\uBD81\uBD81\uC11C";

    @Test
    void returnsCalmWhenDirectionIsNull() {
        assertThat(WindDirectionLabelResolver.resolve((Integer) null)).isEqualTo(CALM);
        assertThat(WindDirectionLabelResolver.resolve((Double) null)).isEqualTo(CALM);
    }

    @Test
    void returnsCalmWhenDirectionIsInvalid() {
        assertThat(WindDirectionLabelResolver.resolve(Double.NaN)).isEqualTo(CALM);
        assertThat(WindDirectionLabelResolver.resolve(Double.POSITIVE_INFINITY)).isEqualTo(CALM);
    }

    @Test
    void resolvesAllSixteenCompassLabels() {
        assertThat(WindDirectionLabelResolver.resolve(0)).isEqualTo(NORTH);
        assertThat(WindDirectionLabelResolver.resolve(23)).isEqualTo(NORTH_NORTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(45)).isEqualTo(NORTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(68)).isEqualTo(EAST_NORTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(90)).isEqualTo(EAST);
        assertThat(WindDirectionLabelResolver.resolve(113)).isEqualTo(EAST_SOUTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(135)).isEqualTo(SOUTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(158)).isEqualTo(SOUTH_SOUTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(180)).isEqualTo(SOUTH);
        assertThat(WindDirectionLabelResolver.resolve(203)).isEqualTo(SOUTH_SOUTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(225)).isEqualTo(SOUTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(248)).isEqualTo(WEST_SOUTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(270)).isEqualTo(WEST);
        assertThat(WindDirectionLabelResolver.resolve(293)).isEqualTo(WEST_NORTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(315)).isEqualTo(NORTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(338)).isEqualTo(NORTH_NORTHWEST);
    }

    @Test
    void normalizesOutOfRangeValues() {
        assertThat(WindDirectionLabelResolver.resolve(360)).isEqualTo(NORTH);
        assertThat(WindDirectionLabelResolver.resolve(-45)).isEqualTo(NORTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(721.0)).isEqualTo(NORTH);
    }

    @Test
    void handlesBoundaryValuesUsingSixteenPointCompassRule() {
        assertThat(WindDirectionLabelResolver.resolve(11.24)).isEqualTo(NORTH);
        assertThat(WindDirectionLabelResolver.resolve(11.25)).isEqualTo(NORTH_NORTHEAST);
        assertThat(WindDirectionLabelResolver.resolve(348.74)).isEqualTo(NORTH_NORTHWEST);
        assertThat(WindDirectionLabelResolver.resolve(348.75)).isEqualTo(NORTH);
    }
}
