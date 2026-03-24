package com.birdybuddy.domain.cctv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CctvTrendsResponse(
        @JsonProperty("sensortype")
        String sensorType,
        String granularity,
        Integer fixedSize,
        TrendRangeResponse range,
        List<CctvTrendPointResponse> data
) {
}
