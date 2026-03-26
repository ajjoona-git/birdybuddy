package com.birdybuddy.domain.radar.repository;

import com.birdybuddy.domain.radar.entity.RadarHeatmapAgg;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RadarHeatmapAggRepository extends JpaRepository<RadarHeatmapAgg, Long> {
    List<RadarHeatmapAgg> findByPeriodTypeAndAltitudeFilter(String periodType, Integer altitudeFilter);
}
