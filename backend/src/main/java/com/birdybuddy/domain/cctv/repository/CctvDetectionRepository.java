package com.birdybuddy.domain.cctv.repository;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CctvDetectionRepository extends JpaRepository<CctvDetection, Long> {
    List<CctvDetection> findByIngestId(Long ingestId);
}
