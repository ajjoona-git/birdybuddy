package com.birdybuddy.domain.cctv.repository;

import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CctvFrameIngestRepository extends JpaRepository<CctvFrameIngest, Long> {
    List<CctvFrameIngest> findByCameraIdOrderByIngestedAtDesc(Integer cameraId);
}
