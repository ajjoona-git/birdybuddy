package com.birdybuddy.domain.metarprobe.controller;

import com.birdybuddy.common.ApiResponse;
import com.birdybuddy.domain.metarprobe.dto.MetarProbeResponse;
import com.birdybuddy.domain.metarprobe.service.MetarProbeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MetarProbeController {

    private final MetarProbeService metarProbeService;

    // GET /api/metar/probe?icao=RKSI&dataType=JSON&pageNo=1&numOfRows=1
    @GetMapping("/api/metar/probe")
    public ApiResponse<MetarProbeResponse> probe(
            @RequestParam(defaultValue = "RKSI") String icao,
            @RequestParam(defaultValue = "JSON") String dataType,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "1") Integer numOfRows
    ) {
        return ApiResponse.ok(metarProbeService.fetch(icao, dataType, pageNo, numOfRows));
    }
}
