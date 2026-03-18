package com.birdybuddy.domain.cctv.service;

import com.birdybuddy.domain.cctv.repository.CctvDetectionRepository;
import com.birdybuddy.domain.cctv.repository.CctvFrameIngestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CctvService {

    private final CctvFrameIngestRepository ingestRepository;
    private final CctvDetectionRepository detectionRepository;

    // TODO: short/logs, short/map, long/trends, long/angle 쿼리 구현
}
