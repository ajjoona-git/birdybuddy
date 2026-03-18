package com.birdybuddy.domain.airport.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "camera")
@Getter
@NoArgsConstructor
public class Camera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "camera_id")
    private Integer cameraId;

    @Column(name = "airport_id")
    private Integer airportId;

    @Column(length = 100)
    private String name;

    @Column(name = "stream_url", length = 255)
    private String streamUrl;

    @Column(precision = 10, scale = 6)
    private BigDecimal lat;

    @Column(precision = 10, scale = 6)
    private BigDecimal lon;

    @Column(name = "map_x", precision = 10, scale = 2)
    private BigDecimal mapX;

    @Column(name = "map_y", precision = 10, scale = 2)
    private BigDecimal mapY;

    @Column(name = "heading_deg")
    private Integer headingDeg;

    @Column(name = "fov_deg")
    private Integer fovDeg;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
