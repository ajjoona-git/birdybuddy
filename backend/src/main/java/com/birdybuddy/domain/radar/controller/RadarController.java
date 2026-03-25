package com.birdybuddy.domain.radar.controller;

import com.birdybuddy.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RadarController {

    // GET /api/radar/long/trends?period={YEAR|MONTH|DAY|HOUR}
    @GetMapping("/api/radar/long/trends")
    public ApiResponse<?> getTrends(@RequestParam String period) {
        // TODO
        return ApiResponse.ok(null);
    }

    // GET /api/long/paths?period={type}&height={d}
    @GetMapping("/api/long/paths")
    public ApiResponse<?> getHeatmap(
            @RequestParam String period,
            @RequestParam Integer height
    ) {
        // TODO
        return ApiResponse.ok(null);
    }
}
