package com.birdybuddy.domain.cctv.controller;

import com.birdybuddy.common.ApiResponse;
import com.birdybuddy.domain.cctv.service.CctvWebRtcService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CctvWebRtcController {

    private final CctvWebRtcService cctvWebRtcService;

    // GET /api/cctv/webrtc?cctvId={id}
    @GetMapping("/api/cctv/webrtc")
    public ApiResponse<?> getStream(@RequestParam Integer cctvId) {
        return ApiResponse.ok(cctvWebRtcService.getStream(cctvId));
    }
}
