package com.birdybuddy.domain.analytics.repository;

import com.birdybuddy.domain.analytics.entity.LineChartMonth;
import com.birdybuddy.domain.analytics.entity.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineChartMonthRepository extends JpaRepository<LineChartMonth, Long> {
    List<LineChartMonth> findBySensorTypeOrderByYearAscMonthAsc(SensorType sensorType);
}
