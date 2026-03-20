package com.birdybuddy.domain.cctv.repository;

import com.birdybuddy.domain.cctv.entity.CctvDetection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CctvDetectionRepository extends JpaRepository<CctvDetection, Long> {
    List<CctvDetection> findByIngestId(Long ingestId);

    List<CctvDetection> findByIngestIdOrderByDetectionIdAsc(Long ingestId);

    @Query("""
            select detection
            from CctvDetection detection
            where detection.ingestId in :ingestIds
            order by detection.ingestId asc, detection.detectionId asc
            """)
    List<CctvDetection> findAllByIngestIds(@Param("ingestIds") Collection<Long> ingestIds);

    @Query(
            value = """
                    select count(*)
                    from cctv_detection detection
                    join cctv_frame_ingest ingest on detection.ingest_id = ingest.ingest_id
                    where ingest.camera_id = :cameraId
                      and ingest.ingested_at >= :since
                    """,
            nativeQuery = true
    )
    long countRecentDetectionsByCameraId(@Param("cameraId") Integer cameraId, @Param("since") LocalDateTime since);
}
