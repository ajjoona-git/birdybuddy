package com.birdybuddy.domain.radar.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "long_term_radar_heatmap")
@Getter
public class RadarHeatmapAgg {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_type")
    private String periodType;

    @Column(name = "agg_start")
    private LocalDateTime aggStart;

    @Column(name = "agg_end")
    private LocalDateTime aggEnd;

    @Column(name = "altitude_filter")
    private Integer altitudeFilter;

    @Column(name = "grid_x")
    private Integer gridX;

    @Column(name = "grid_y")
    private Integer gridY;

    @Column(name = "center_lat")
    private BigDecimal centerLat;

    @Column(name = "center_lon")
    private BigDecimal centerLon;

    @Column(name = "min_lat")
    private BigDecimal minLat;

    @Column(name = "min_lon")
    private BigDecimal minLon;

    @Column(name = "max_lat")
    private BigDecimal maxLat;

    @Column(name = "max_lon")
    private BigDecimal maxLon;

    @Column(name = "bird_count")
    private Integer birdCount;
}
