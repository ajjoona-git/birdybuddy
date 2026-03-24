package com.birdybuddy.domain.cctv.service;

import com.birdybuddy.config.StorageService;
import com.birdybuddy.domain.airport.entity.Airport;
import com.birdybuddy.domain.airport.entity.Camera;
import com.birdybuddy.domain.airport.repository.AirportRepository;
import com.birdybuddy.domain.airport.repository.CameraRepository;
import com.birdybuddy.domain.cctv.dto.CctvAngleResponse;
import com.birdybuddy.domain.cctv.dto.CctvDetectionResponse;
import com.birdybuddy.domain.cctv.dto.CctvLogResponse;
import com.birdybuddy.domain.cctv.dto.CctvMapItemResponse;
import com.birdybuddy.domain.cctv.dto.CctvMapResponse;
import com.birdybuddy.domain.cctv.dto.CctvTrendPointResponse;
import com.birdybuddy.domain.cctv.dto.CctvTrendsResponse;
import com.birdybuddy.domain.cctv.dto.TrendRangeResponse;
import com.birdybuddy.domain.cctv.entity.CctvDetection;
import com.birdybuddy.domain.cctv.entity.CctvFrameIngest;
import com.birdybuddy.domain.cctv.repository.CctvDetectionRepository;
import com.birdybuddy.domain.cctv.repository.CctvFrameIngestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CctvService {

    private static final String SENSOR_TYPE = "CCTV";
    private static final int MAX_LOG_LIMIT = 100;
    private static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter MONTH_KEY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DAY_KEY_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DAY_LABEL_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter HOUR_KEY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH");
    private static final DateTimeFormatter HOUR_LABEL_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final CctvFrameIngestRepository ingestRepository;
    private final CctvDetectionRepository detectionRepository;
    private final CameraRepository cameraRepository;
    private final AirportRepository airportRepository;
    private final StorageService storageService;
    private final JdbcTemplate jdbcTemplate;

    public List<CctvLogResponse> getLogs(Integer cctvId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, MAX_LOG_LIMIT));
        List<CctvFrameIngest> ingests = ingestRepository.findRecentByCameraId(cctvId, PageRequest.of(0, safeLimit));
        if (ingests.isEmpty()) {
            return List.of();
        }

        List<Long> ingestIds = ingests.stream()
                .map(CctvFrameIngest::getIngestId)
                .toList();
        Map<Long, List<CctvDetection>> detectionsByIngestId = detectionRepository.findAllByIngestIds(ingestIds).stream()
                .collect(Collectors.groupingBy(
                        CctvDetection::getIngestId,
                        HashMap::new,
                        Collectors.toList()
                ));

        return ingests.stream()
                .map(ingest -> toLogResponse(
                        ingest,
                        detectionsByIngestId.getOrDefault(ingest.getIngestId(), List.of())
                ))
                .toList();
    }

    public CctvMapResponse getMap() {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        List<Camera> cameras = cameraRepository.findAll(Sort.by(Sort.Direction.ASC, "cameraId")).stream()
                .filter(camera -> !Boolean.FALSE.equals(camera.getIsActive()))
                .toList();
        Map<Integer, ShortAggCounts> shortAggCounts = loadShortAggCounts();
        boolean useShortAgg = !shortAggCounts.isEmpty();

        Integer airportId = cameras.stream()
                .findFirst()
                .map(Camera::getAirportId)
                .orElseGet(() -> airportRepository.findAll(Sort.by(Sort.Direction.ASC, "airportId")).stream()
                        .findFirst()
                        .map(Airport::getAirportId)
                        .orElse(null));

        List<CctvMapItemResponse> cctvList = cameras.stream()
                .map(camera -> {
                    ShortAggCounts counts = useShortAgg
                            ? shortAggCounts.getOrDefault(camera.getCameraId(), ShortAggCounts.ZERO)
                            : loadRawShortAggCounts(camera.getCameraId(), since);

                    return new CctvMapItemResponse(
                            camera.getCameraId(),
                            toDouble(camera.getMapX()),
                            toDouble(camera.getMapY()),
                            camera.getHeadingDeg(),
                            camera.getFovDeg(),
                            counts.ingestCount(),
                            counts.totalCount()
                    );
                })
                .toList();

        return new CctvMapResponse(airportId, cctvList);
    }

    public CctvTrendsResponse getTrends(String period) {
        TrendPeriod trendPeriod = TrendPeriod.from(period);
        return switch (trendPeriod) {
            case YEAR -> buildYearlyTrends();
            case MONTH -> buildMonthlyTrends();
            case DAY -> buildDailyTrends();
            case HOUR -> buildHourlyTrends();
        };
    }

    public List<CctvAngleResponse> getAngle() {
        return loadOrDefault(
                "angle_insight",
                () -> jdbcTemplate.query(
                        """
                        select camera_id, total_frames, bird_count, offset_x, offset_y
                        from angle_insight
                        order by camera_id asc
                        """,
                        (rs, rowNum) -> new CctvAngleResponse(
                                rs.getInt("camera_id"),
                                rs.getInt("total_frames"),
                                rs.getInt("bird_count"),
                                getNullableDouble(rs, "offset_x"),
                                getNullableDouble(rs, "offset_y")
                        )
                ),
                List.of()
        );
    }

    public CctvLogResponse toLogResponse(CctvFrameIngest ingest, List<CctvDetection> detections) {
        return new CctvLogResponse(
                ingest.getCameraId(),
                ingest.getIngestId(),
                formatDateTime(ingest.getIngestedAt()),
                storageService.resolveUrl(ingest.getS3Path()),
                ingest.getFrameWidth(),
                ingest.getFrameHeight(),
                detections.stream()
                        .map(detection -> new CctvDetectionResponse(
                                detection.getDetectionId(),
                                detection.getBboxX(),
                                detection.getBboxY(),
                                detection.getBboxW(),
                                detection.getBboxH()
                        ))
                        .toList()
        );
    }

    private CctvTrendsResponse buildYearlyTrends() {
        Map<Integer, Long> counts = loadOrDefault(
                "line_chart_year",
                () -> {
                    Map<Integer, Long> loaded = new HashMap<>();
                    jdbcTemplate.query(
                            """
                            select year, bird_count
                            from line_chart_year
                            where sensor_type = ?
                            order by year asc
                            """,
                            ps -> ps.setString(1, SENSOR_TYPE),
                            (ResultSet rs) -> {
                                while (rs.next()) {
                                    loaded.put(rs.getInt("year"), rs.getLong("bird_count"));
                                }
                                return null;
                            }
                    );
                    return loaded;
                },
                Map.of()
        );

        if (counts.isEmpty()) {
            return new CctvTrendsResponse(
                    "cctv",
                    "year",
                    0,
                    new TrendRangeResponse(null, null),
                    List.of()
            );
        }

        List<Integer> years = counts.keySet().stream().sorted().toList();
        List<CctvTrendPointResponse> data = years.stream()
                .map(year -> new CctvTrendPointResponse(
                        Integer.toString(year),
                        Integer.toString(year),
                        counts.getOrDefault(year, 0L)
                ))
                .toList();

        return new CctvTrendsResponse(
                "cctv",
                "year",
                data.size(),
                new TrendRangeResponse(data.getFirst().key(), data.getLast().key()),
                data
        );
    }

    private CctvTrendsResponse buildMonthlyTrends() {
        Map<YearMonth, Long> counts = loadOrDefault(
                "line_chart_month",
                () -> {
                    Map<YearMonth, Long> loaded = new HashMap<>();
                    jdbcTemplate.query(
                            """
                            select year, month, bird_count
                            from line_chart_month
                            where sensor_type = ?
                            """,
                            ps -> ps.setString(1, SENSOR_TYPE),
                            (ResultSet rs) -> {
                                while (rs.next()) {
                                    loaded.put(
                                            YearMonth.of(rs.getInt("year"), rs.getInt("month")),
                                            rs.getLong("bird_count")
                                    );
                                }
                                return null;
                            }
                    );
                    return loaded;
                },
                Map.of()
        );

        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(11);
        List<CctvTrendPointResponse> data = new ArrayList<>(12);
        for (YearMonth cursor = start; !cursor.isAfter(end); cursor = cursor.plusMonths(1)) {
            String key = cursor.format(MONTH_KEY_FORMATTER);
            data.add(new CctvTrendPointResponse(
                    key,
                    key,
                    counts.getOrDefault(cursor, 0L)
            ));
        }

        return new CctvTrendsResponse(
                "cctv",
                "month",
                data.size(),
                new TrendRangeResponse(data.getFirst().key(), data.getLast().key()),
                data
        );
    }

    private CctvTrendsResponse buildDailyTrends() {
        Map<LocalDate, Long> counts = loadOrDefault(
                "line_chart_day",
                () -> {
                    Map<LocalDate, Long> loaded = new HashMap<>();
                    jdbcTemplate.query(
                            """
                            select year, month, day, bird_count
                            from line_chart_day
                            where sensor_type = ?
                            """,
                            ps -> ps.setString(1, SENSOR_TYPE),
                            (ResultSet rs) -> {
                                while (rs.next()) {
                                    loaded.put(
                                            LocalDate.of(rs.getInt("year"), rs.getInt("month"), rs.getInt("day")),
                                            rs.getLong("bird_count")
                                    );
                                }
                                return null;
                            }
                    );
                    return loaded;
                },
                Map.of()
        );

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(29);
        List<CctvTrendPointResponse> data = new ArrayList<>(30);
        for (LocalDate cursor = start; !cursor.isAfter(end); cursor = cursor.plusDays(1)) {
            data.add(new CctvTrendPointResponse(
                    cursor.format(DAY_KEY_FORMATTER),
                    cursor.format(DAY_LABEL_FORMATTER),
                    counts.getOrDefault(cursor, 0L)
            ));
        }

        return new CctvTrendsResponse(
                "cctv",
                "day",
                data.size(),
                new TrendRangeResponse(data.getFirst().key(), data.getLast().key()),
                data
        );
    }

    private CctvTrendsResponse buildHourlyTrends() {
        Map<LocalDateTime, Long> counts = loadOrDefault(
                "line_chart_hour",
                () -> {
                    Map<LocalDateTime, Long> loaded = new HashMap<>();
                    jdbcTemplate.query(
                            """
                            select year, month, day, hour, bird_count
                            from line_chart_hour
                            where sensor_type = ?
                            """,
                            ps -> ps.setString(1, SENSOR_TYPE),
                            (ResultSet rs) -> {
                                while (rs.next()) {
                                    loaded.put(
                                            LocalDateTime.of(
                                                    rs.getInt("year"),
                                                    rs.getInt("month"),
                                                    rs.getInt("day"),
                                                    rs.getInt("hour"),
                                                    0
                                            ),
                                            rs.getLong("bird_count")
                                    );
                                }
                                return null;
                            }
                    );
                    return loaded;
                },
                Map.of()
        );

        LocalDateTime end = LocalDateTime.now().truncatedTo(ChronoUnit.HOURS);
        LocalDateTime start = end.minusHours(23);
        List<CctvTrendPointResponse> data = new ArrayList<>(24);
        for (LocalDateTime cursor = start; !cursor.isAfter(end); cursor = cursor.plusHours(1)) {
            data.add(new CctvTrendPointResponse(
                    cursor.format(HOUR_KEY_FORMATTER),
                    cursor.format(HOUR_LABEL_FORMATTER),
                    counts.getOrDefault(cursor, 0L)
            ));
        }

        return new CctvTrendsResponse(
                "cctv",
                "hour",
                data.size(),
                new TrendRangeResponse(data.getFirst().key(), data.getLast().key()),
                data
        );
    }

    private String formatDateTime(LocalDateTime value) {
        if (value == null) {
            return null;
        }
        return value.truncatedTo(ChronoUnit.SECONDS).format(ISO_DATE_TIME);
    }

    private Double getNullableDouble(ResultSet rs, String columnName) throws SQLException {
        double value = rs.getDouble(columnName);
        return rs.wasNull() ? null : value;
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private ShortAggCounts loadRawShortAggCounts(Integer cameraId, LocalDateTime since) {
        return new ShortAggCounts(
                ingestRepository.countByCameraIdAndIngestedAtGreaterThanEqual(cameraId, since),
                detectionRepository.countRecentDetectionsByCameraId(cameraId, since)
        );
    }

    private Map<Integer, ShortAggCounts> loadShortAggCounts() {
        return loadOrDefault(
                "cctv_short_agg",
                () -> {
                    Map<Integer, ShortAggCounts> loaded = new HashMap<>();
                    jdbcTemplate.query(
                            """
                            select camera_id, ingest_count, total_count
                            from cctv_short_agg
                            order by camera_id asc
                            """,
                            (ResultSet rs) -> {
                                while (rs.next()) {
                                    loaded.put(
                                            rs.getInt("camera_id"),
                                            new ShortAggCounts(
                                                    rs.getLong("ingest_count"),
                                                    rs.getLong("total_count")
                                            )
                                    );
                                }
                                return null;
                            }
                    );
                    return loaded;
                },
                Map.of()
        );
    }

    private <T> T loadOrDefault(String sourceName, Supplier<T> loader, T fallback) {
        try {
            return loader.get();
        } catch (DataAccessException e) {
            log.warn("Skipping unavailable CCTV data source: {}", sourceName, e);
            return fallback;
        }
    }

    private record ShortAggCounts(long ingestCount, long totalCount) {
        private static final ShortAggCounts ZERO = new ShortAggCounts(0L, 0L);
    }

    private enum TrendPeriod {
        YEAR,
        MONTH,
        DAY,
        HOUR;

        private static TrendPeriod from(String value) {
            try {
                return TrendPeriod.valueOf(value.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new IllegalArgumentException("period must be one of YEAR, MONTH, DAY, HOUR");
            }
        }
    }
}
