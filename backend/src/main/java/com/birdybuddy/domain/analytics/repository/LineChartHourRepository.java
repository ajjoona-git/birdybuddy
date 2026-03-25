package com.birdybuddy.domain.analytics.repository;

import com.birdybuddy.domain.analytics.entity.LineChartHour;
import com.birdybuddy.domain.analytics.entity.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineChartHourRepository extends JpaRepository<LineChartHour, Long> {
    List<LineChartHour> findBySensorTypeOrderByYearAscMonthAscDayAscHourAsc(SensorType sensorType);
}
