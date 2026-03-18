package com.birdybuddy.domain.cctv.controller;

import com.birdybuddy.common.ApiResponse;
import com.birdybuddy.domain.cctv.service.CctvService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CctvController {

    private final CctvService cctvService;

    // GET /api/cctv/short/logs?cctvId={id}&limit={n}
    @GetMapping("/api/cctv/short/logs")
    public ApiResponse<?> getLogs(
            @RequestParam Integer cctvId,
            @RequestParam(defaultValue = "20") int limit
    ) {
        // TODO
        return ApiResponse.ok(null);
    }

    // GET /api/cctv/short/map
    @GetMapping("/api/cctv/short/map")
    public ApiResponse<?> getMap() {
        // TODO
        return ApiResponse.ok(null);
    }

    // GET /api/cctv/long/trends?period={YEAR|MONTH|DAY|HOUR}
    @GetMapping("/api/cctv/long/trends")
    public ApiResponse<?> getTrends(@RequestParam String period) {
        // TODO
        return ApiResponse.ok(null);
    }

    // GET /api/cctv/long/angle
    @GetMapping("/api/cctv/long/angle")
    public ApiResponse<?> getAngle() {
        // TODO
        return ApiResponse.ok(null);
    }
}
