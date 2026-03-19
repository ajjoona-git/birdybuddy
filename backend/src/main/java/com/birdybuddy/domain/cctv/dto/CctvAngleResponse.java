package com.birdybuddy.domain.cctv.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CctvAngleResponse(
        Integer cctvId,
        Integer ingestCount,
        Integer totalCount,
        @JsonProperty("offset_x")
        Double offsetX,
        @JsonProperty("offset_y")
        Double offsetY
) {
}
