package com.birdybuddy.domain.cctv.dto;

import com.birdybuddy.domain.cctv.entity.AngleInsight;
import lombok.Getter;

@Getter
public class AngleInsightResponse {
    private final Integer cctvId;
    private final Integer ingestCount;
    private final Integer totalCount;
    private final Double offsetX;
    private final Double offsetY;

    public AngleInsightResponse(AngleInsight e) {
        this.cctvId      = e.getCameraId();
        this.ingestCount = e.getIngestCount();
        this.totalCount  = e.getTotalCount();
        this.offsetX     = e.getOffsetX();
        this.offsetY     = e.getOffsetY();
    }
}
