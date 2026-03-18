package com.birdybuddy.domain.cctv.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "cctv_detection")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CctvDetection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detection_id")
    private Long detectionId;

    @Column(name = "ingest_id")
    private Long ingestId;

    @Column(name = "object_class", length = 50)
    private String objectClass;

    @Column(precision = 5, scale = 2)
    private BigDecimal confidence;

    @Column(name = "bbox_x")
    private Integer bboxX;

    @Column(name = "bbox_y")
    private Integer bboxY;

    @Column(name = "bbox_w")
    private Integer bboxW;

    @Column(name = "bbox_h")
    private Integer bboxH;
}
