package com.birdybuddy.domain.cctv.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cctv_frame_ingest")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CctvFrameIngest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ingest_id")
    private Long ingestId;

    @Column(name = "camera_id")
    private Integer cameraId;

    @Column(name = "ingested_at")
    private LocalDateTime ingestedAt;

    @Column(name = "s3_path", length = 512)
    private String s3Path;

    @Column(name = "frame_width")
    private Integer frameWidth;

    @Column(name = "frame_height")
    private Integer frameHeight;

    @Column(name = "model_version", length = 50)
    private String modelVersion;
}
