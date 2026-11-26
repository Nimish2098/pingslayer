package com.nimish.pingslayer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AnalyticsResponse {

  private Long endpointId;
  private String period;

  private long totalChecks;
  private long successfulChecks;
  private long failedChecks;

  private Double averageResponseTimeMs;
  private Long minResponseTimeMs;
  private Long maxResponseTimeMs;
  private Double p95ResponseTimeMs;
}