package com.birdybuddy.domain.analytics.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TrendsDataItem {
    private String key;
    private String label;
    private int count;
}
