package com.birdybuddy.domain.cctv.dto;

public record CctvDetectionResponse(
        Long detectionId,
        Integer bboxX,
        Integer bboxY,
        Integer bboxW,
        Integer bboxH
) {
}
