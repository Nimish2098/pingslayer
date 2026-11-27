package com.nimish.pingslayer.service;

import com.nimish.pingslayer.model.dto.HistoryDataPoint;
import com.nimish.pingslayer.model.dto.HistoryResponse;
import com.nimish.pingslayer.repository.CheckResultRepository;
import com.nimish.pingslayer.repository.EndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

  private final CheckResultRepository checkResultRepository;
  private final EndpointRepository endpointRepository;

  public HistoryResponse getHistory(
      Long endpointId,
      String period,
      String bucket
  ) {

    if (!endpointRepository.existsById(endpointId)) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Endpoint not found"
      );
    }

    Duration periodDuration = getPeriodDuration(period);
    validateBucket(period, bucket);

    Instant startTime = Instant.now().minus(periodDuration);

    List<Object[]> rows = checkResultRepository.getTimeSeriesHistory(
        endpointId,
        startTime,
        bucket
    );

    List<HistoryDataPoint> dataPoints = new ArrayList<>();

    for (Object[] row : rows) {

      Instant timestamp = convertTimestamp(row[0]);

      long totalChecks = ((Number) row[1]).longValue();
      long successfulChecks = ((Number) row[2]).longValue();
      long failedChecks = ((Number) row[3]).longValue();

      Double averageResponseTime = row[4] == null
                                   ? null
                                   : ((Number) row[4]).doubleValue();

      Long minResponseTime = row[5] == null
                             ? null
                             : ((Number) row[5]).longValue();

      Long maxResponseTime = row[6] == null
                             ? null
                             : ((Number) row[6]).longValue();

      dataPoints.add(new HistoryDataPoint(
          timestamp,
          totalChecks,
          successfulChecks,
          failedChecks,
          averageResponseTime,
          minResponseTime,
          maxResponseTime
      ));
    }

    return new HistoryResponse(
        endpointId,
        period,
        bucket,
        dataPoints
    );
  }

  private Duration getPeriodDuration(String period) {

    return switch (period) {
      case "24h" -> Duration.ofHours(24);
      case "7d" -> Duration.ofDays(7);
      case "30d" -> Duration.ofDays(30);
      default -> throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid period. Supported periods: 24h, 7d, 30d"
      );
    };
  }

  private void validateBucket(String period, String bucket) {

    boolean valid = switch (period) {

      case "24h" -> List.of("1m", "5m", "15m").contains(bucket);

      case "7d" -> List.of("15m", "1h", "6h").contains(bucket);

      case "30d" -> List.of("1h", "6h", "1d").contains(bucket);

      default -> false;
    };

    if (!valid) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid bucket for period " + period
      );
    }
  }

  private Instant convertTimestamp(Object value) {

    if (value instanceof Timestamp timestamp) {
      return timestamp.toInstant();
    }

    if (value instanceof Instant instant) {
      return instant;
    }

    if (value instanceof OffsetDateTime offsetDateTime) {
      return offsetDateTime.toInstant();
    }

    throw new IllegalStateException(
        "Unexpected timestamp type: " + value.getClass().getName()
    );
  }
}