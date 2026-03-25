package com.birdybuddy.domain.radar.service;

import com.birdybuddy.domain.radar.dto.HeatmapResponse;
import com.birdybuddy.domain.radar.repository.RadarHeatmapAggRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RadarLongService {

    private final RadarHeatmapAggRepository heatmapRepo;

    public HeatmapResponse getHeatmap(String period, Integer height) {
        List<HeatmapResponse.HeatmapBird> birds = heatmapRepo
            .findByPeriodTypeAndAltitudeFilter(period.toUpperCase(), height)
            .stream()
            .map(r -> HeatmapResponse.HeatmapBird.builder()
                .x(r.getGridX())
                .y(r.getGridY())
                .count(r.getBirdCount())
                .build())
            .toList();

        return HeatmapResponse.builder()
            .period(period.toUpperCase())
            .height(height)
            .birds(birds)
            .build();
    }
}
