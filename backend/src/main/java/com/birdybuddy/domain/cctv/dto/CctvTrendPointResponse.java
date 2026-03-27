package com.birdybuddy.domain.cctv.dto;

public record CctvTrendPointResponse(
        String key,
        String label,
        Long count
) {
}
