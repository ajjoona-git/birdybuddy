package com.birdybuddy.domain.analytics.service;

import com.birdybuddy.domain.analytics.dto.TrendsDataItem;
import com.birdybuddy.domain.analytics.dto.TrendsResponse;
import com.birdybuddy.domain.analytics.entity.SensorType;
import com.birdybuddy.domain.analytics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LineChartService {

    private final LineChartYearRepository  yearRepo;
    private final LineChartMonthRepository monthRepo;
    private final LineChartDayRepository   dayRepo;
    private final LineChartHourRepository  hourRepo;

    public TrendsResponse getTrends(String period, SensorType sensorType) {
        return switch (period.toUpperCase()) {
            case "YEAR"  -> buildYear(sensorType);
            case "MONTH" -> buildMonth(sensorType);
            case "DAY"   -> buildDay(sensorType);
            case "HOUR"  -> buildHour(sensorType);
            default -> throw new IllegalArgumentException("지원하지 않는 period: " + period);
        };
    }

    private TrendsResponse buildYear(SensorType sensorType) {
        List<TrendsDataItem> data = yearRepo
            .findBySensorTypeOrderByYearAsc(sensorType)
            .stream()
            .map(r -> TrendsDataItem.builder()
                .key(String.valueOf(r.getYear()))
                .label(String.valueOf(r.getYear()))
                .count(r.getBirdCount())
                .build())
            .toList();
        return build(sensorType, "year", data.size(), data);
    }

    private TrendsResponse buildMonth(SensorType sensorType) {
        List<TrendsDataItem> data = monthRepo
            .findBySensorTypeOrderByYearAscMonthAsc(sensorType)
            .stream()
            .map(r -> TrendsDataItem.builder()
                .key(String.format("%d-%02d", r.getYear(), r.getMonth()))
                .label(String.format("%02d", r.getMonth()))
                .count(r.getBirdCount())
                .build())
            .toList();
        return build(sensorType, "month", 12, data);
    }

    private TrendsResponse buildDay(SensorType sensorType) {
        List<TrendsDataItem> data = dayRepo
            .findBySensorTypeOrderByYearAscMonthAscDayAsc(sensorType)
            .stream()
            .map(r -> TrendsDataItem.builder()
                .key(String.format("%d-%02d-%02d", r.getYear(), r.getMonth(), r.getDay()))
                .label(String.format("%02d-%02d", r.getMonth(), r.getDay()))
                .count(r.getBirdCount())
                .build())
            .toList();
        return build(sensorType, "day", 30, data);
    }

    private TrendsResponse buildHour(SensorType sensorType) {
        Map<String, Integer> counts = hourRepo
            .findBySensorTypeOrderByYearAscMonthAscDayAscHourAsc(sensorType)
            .stream()
            .collect(Collectors.toMap(
                r -> String.format("%d-%02d-%02dT%02d", r.getYear(), r.getMonth(), r.getDay(), r.getHour()),
                r -> r.getBirdCount()
            ));

        LocalDateTime end   = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime start = end.minusHours(23);
        List<TrendsDataItem> data = new ArrayList<>(24);
        for (LocalDateTime cursor = start; !cursor.isAfter(end); cursor = cursor.plusHours(1)) {
            String key = String.format("%d-%02d-%02dT%02d",
                    cursor.getYear(), cursor.getMonthValue(), cursor.getDayOfMonth(), cursor.getHour());
            data.add(TrendsDataItem.builder()
                .key(key)
                .label(String.format("%02d:00", cursor.getHour()))
                .count(counts.getOrDefault(key, 0))
                .build());
        }
        return build(sensorType, "hour", 24, data);
    }

    private TrendsResponse build(SensorType sensorType, String granularity, int fixedSize, List<TrendsDataItem> data) {
        String from = data.isEmpty() ? "" : data.get(0).getKey();
        String to   = data.isEmpty() ? "" : data.get(data.size() - 1).getKey();
        return TrendsResponse.builder()
            .sensortype(sensorType.name().toLowerCase())
            .granularity(granularity)
            .fixedSize(fixedSize)
            .range(TrendsResponse.RangeDto.builder().from(from).to(to).build())
            .data(data)
            .build();
    }
}
