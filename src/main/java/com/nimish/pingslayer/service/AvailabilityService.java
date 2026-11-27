package com.nimish.pingslayer.service;


import com.nimish.pingslayer.model.dto.AvailabilityResponse;
import com.nimish.pingslayer.model.MonitoredEndpoint;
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
public class AvailabilityService {

  private final CheckResultRepository checkResultRepository;
  private final EndpointRepository endpointRepository;

  public AvailabilityResponse getAvailability(Long endpointId, String period) {

    // 1. Fetch endpoint
    MonitoredEndpoint endpoint = endpointRepository.findById(endpointId)
                                                   .orElseThrow(() -> new ResponseStatusException(
                                                       HttpStatus.NOT_FOUND,
                                                       "Endpoint not found"
                                                   ));

    // 2. Validate and map period
    Duration duration = switch (period) {
      case "24h" -> Duration.ofHours(24);
      case "7d" -> Duration.ofDays(7);
      case "30d" -> Duration.ofDays(30);
      default -> throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid period. Supported periods: 24h, 7d, 30d"
      );
    };

    // 3. Calculate start time
    Instant startTime = Instant.now().minus(duration);

    // 4. Query database
    var stats = checkResultRepository.getAvailabilityAnalytics(endpointId, startTime);

    long totalChecks = stats.getTotalChecks() != null ? stats.getTotalChecks() : 0L;
    long successfulChecks = stats.getSuccessfulChecks() != null ? stats.getSuccessfulChecks() : 0L;
    long failedChecks = stats.getFailedChecks() != null ? stats.getFailedChecks() : 0L;
    // 5. Handle endpoints with no history
    if (totalChecks == 0) {
      return new AvailabilityResponse(
          endpointId,
          period,
          0,
          0,
          0,
          null,
          null,
          0L,
          "NO_DATA"
      );
    }

    // 6. Calculate availability percentages
    double uptimePercentage =
        (successfulChecks * 100.0) / totalChecks;

    double downtimePercentage =
        (failedChecks * 100.0) / totalChecks;

    // 7. Estimate downtime using polling interval
    long estimatedDowntimeSeconds =
        failedChecks * endpoint.getIntervalSeconds();

    // 8. Current endpoint status
    String currentStatus = endpoint.getStatus() == null
                           ? "UNKNOWN"
                           : endpoint.getStatus().name();

    return new AvailabilityResponse(
        endpointId,
        period,
          totalChecks,
        successfulChecks,
        failedChecks,
        uptimePercentage,
        downtimePercentage,
        estimatedDowntimeSeconds,
        currentStatus
    );
  }
}
