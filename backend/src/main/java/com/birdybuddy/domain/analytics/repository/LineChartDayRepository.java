package com.birdybuddy.domain.analytics.repository;

import com.birdybuddy.domain.analytics.entity.LineChartDay;
import com.birdybuddy.domain.analytics.entity.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineChartDayRepository extends JpaRepository<LineChartDay, Long> {
    List<LineChartDay> findBySensorTypeOrderByYearAscMonthAscDayAsc(SensorType sensorType);
}
