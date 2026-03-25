package com.birdybuddy.domain.analytics.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TrendsResponse {
    private String sensortype;
    private String granularity;
    private int fixedSize;
    private RangeDto range;
    private List<TrendsDataItem> data;

    @Getter
    @Builder
    public static class RangeDto {
        private String from;
        private String to;
    }
}
