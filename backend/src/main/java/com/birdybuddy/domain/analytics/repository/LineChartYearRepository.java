package com.birdybuddy.domain.analytics.repository;

import com.birdybuddy.domain.analytics.entity.LineChartYear;
import com.birdybuddy.domain.analytics.entity.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineChartYearRepository extends JpaRepository<LineChartYear, Long> {
    List<LineChartYear> findBySensorTypeOrderByYearAsc(SensorType sensorType);
}
