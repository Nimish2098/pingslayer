
package com.nimish.pingslayer.service;

import com.nimish.pingslayer.model.dto.AnalyticsResponse;
import com.nimish.pingslayer.repository.CheckResultRepository;
import com.nimish.pingslayer.repository.EndpointRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

  private final CheckResultRepository checkResultRepository;
  private final EndpointRepository endpointRepository;

  public AnalyticsResponse getAnalytics(Long endpointId, String period) {

    // 1. Verify that the endpoint exists
    if (!endpointRepository.existsById(endpointId)) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Endpoint not found"
      );
    }

    // 2. Convert period to duration
    Duration duration = switch (period) {
      case "24h" -> Duration.ofHours(24);
      case "7d" -> Duration.ofDays(7);
      case "30d" -> Duration.ofDays(30);
      default -> throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid period. Supported periods: 24h, 7d, 30d"
      );
    };

    // 3. Calculate the start time
    Instant startTime = Instant.now().minus(duration);

    // 4. Execute analytics query
    Object[] row = checkResultRepository.getResponseTimeAnalytics(
        endpointId,
        startTime
    );

    // 5. Convert database results into API response
    return new AnalyticsResponse(
        endpointId,
        period,
        ((Number) row[0]).longValue(),
        ((Number) row[1]).longValue(),
        ((Number) row[2]).longValue(),
        toDouble(row[3]),
        toLong(row[4]),
        toLong(row[5]),
        toDouble(row[6])
    );
  }

  private Double toDouble(Object value) {
    return value == null ? null : ((Number) value).doubleValue();
  }

  private Long toLong(Object value) {
    return value == null ? null : ((Number) value).longValue();
  }
}
