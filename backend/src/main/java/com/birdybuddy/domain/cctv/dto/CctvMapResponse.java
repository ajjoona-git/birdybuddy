package com.birdybuddy.domain.cctv.dto;

import java.util.List;

public record CctvMapResponse(
        Integer airportId,
        List<CctvMapItemResponse> cctvList
) {
}
