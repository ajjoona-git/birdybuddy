package com.birdybuddy.domain.cctv.repository;

import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CctvFrameIngestRepository extends JpaRepository<CctvFrameIngest, Long> {
    @Query("""
            select ingest
            from CctvFrameIngest ingest
            where ingest.cameraId = :cameraId
            order by ingest.ingestedAt desc, ingest.ingestId desc
            """)
    List<CctvFrameIngest> findRecentByCameraId(@Param("cameraId") Integer cameraId, Pageable pageable);

    long countByCameraIdAndIngestedAtGreaterThanEqual(Integer cameraId, LocalDateTime since);

    Optional<CctvFrameIngest> findFirstByCameraIdAndIngestedAtAndS3Path(
            Integer cameraId,
            LocalDateTime ingestedAt,
            String s3Path
    );
}
