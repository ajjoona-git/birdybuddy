package com.birdybuddy.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class StatusController {

    // GET /api/short/status
    @GetMapping("/api/short/status")
    public ApiResponse<?> getStatus() {
        // TODO: 날씨 API 연동
        return ApiResponse.ok(Map.of("serverTime", LocalDateTime.now().toString()));
    }
}
