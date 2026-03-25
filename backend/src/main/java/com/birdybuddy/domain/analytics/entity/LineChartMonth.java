package com.birdybuddy.domain.analytics.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "line_chart_month")
@Getter
public class LineChartMonth {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer year;
    private Integer month;

    @Column(name = "bird_count")
    private Integer birdCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "sensor_type")
    private SensorType sensorType;
}
