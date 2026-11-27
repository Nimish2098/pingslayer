package com.nimish.pingslayer.model.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AvailabilityResponse {

  private Long endpointId;
  private String period;

  private long totalChecks;
  private long successfulChecks;
  private long failedChecks;

  private Double uptimePercentage;
  private Double downtimePercentage;

  private Long estimatedDowntimeSeconds;

  private String currentStatus;
}
