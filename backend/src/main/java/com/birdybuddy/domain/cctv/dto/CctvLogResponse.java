package com.birdybuddy.domain.cctv.dto;

import java.util.List;

public record CctvLogResponse(
        Integer cameraId,
        Long ingestId,
        String ingestedAt,
        String s3Path,
        Integer frameWidth,
        Integer frameHeight,
        List<CctvDetectionResponse> detections
) {
}
