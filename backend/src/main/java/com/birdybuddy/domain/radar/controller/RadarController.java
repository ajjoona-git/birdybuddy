package com.birdybuddy.domain.radar.controller;

import com.birdybuddy.common.ApiResponse;
import com.birdybuddy.domain.analytics.entity.SensorType;
import com.birdybuddy.domain.analytics.service.LineChartService;
import com.birdybuddy.domain.radar.service.RadarLongService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RadarController {

    private final LineChartService lineChartService;
    private final RadarLongService radarLongService;

    // GET /api/radar/long/trends?period={YEAR|MONTH|DAY|HOUR}
    @GetMapping("/api/radar/long/trends")
    public ApiResponse<?> getTrends(@RequestParam String period) {
        return ApiResponse.ok(lineChartService.getTrends(period, SensorType.RADAR));
    }

    // GET /api/radar/long/heatmap?period={type}&height={d}
    @GetMapping("/api/radar/long/heatmap")
    public ApiResponse<?> getHeatmap(
            @RequestParam String period,
            @RequestParam Integer height
    ) {
        return ApiResponse.ok(radarLongService.getHeatmap(period, height));
    }
}
