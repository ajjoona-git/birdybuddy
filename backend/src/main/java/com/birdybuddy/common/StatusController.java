package com.birdybuddy.common;

import com.birdybuddy.domain.weather.dto.ShortStatusResponse;
import com.birdybuddy.domain.weather.service.ShortStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StatusController {

    private final ShortStatusService shortStatusService;

    // GET /api/short/status
    @GetMapping("/api/short/status")
    public ApiResponse<ShortStatusResponse> getStatus() {
        return ApiResponse.ok(shortStatusService.getStatus());
    }
}
