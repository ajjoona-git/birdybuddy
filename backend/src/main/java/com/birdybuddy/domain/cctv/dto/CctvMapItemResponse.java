package com.birdybuddy.domain.cctv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CctvMapItemResponse(
        @JsonProperty("cameraId")
        Integer cameraId,
        Double mapX,
        Double mapY,
        Integer headingDeg,
        Integer fovDeg,
        Long ingestCount,
        Long totalCount
) {
}
