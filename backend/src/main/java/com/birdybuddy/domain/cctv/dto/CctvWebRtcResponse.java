package com.birdybuddy.domain.cctv.dto;

public record CctvWebRtcResponse(
        Integer cctvId,
        String cameraName,
        String streamPath,
        String sourceStreamUrl,
        String whepUrl
) {
}
