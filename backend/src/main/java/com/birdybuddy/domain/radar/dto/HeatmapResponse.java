package com.birdybuddy.domain.radar.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class HeatmapResponse {
    private String period;
    private int height;
    private List<HeatmapBird> birds;

    @Getter
    @Builder
    public static class HeatmapBird {
        private int x;
        private int y;
        private int count;
    }
}
