package com.birdybuddy.domain.cctv.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "angle_insight")
@Getter
public class AngleInsight {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "camera_id")
    private Integer cameraId;

    @Column(name = "ingest_count")
    private Integer ingestCount;

    @Column(name = "total_count")
    private Integer totalCount;

    @Column(name = "offset_x")
    private Double offsetX;

    @Column(name = "offset_y")
    private Double offsetY;
}
