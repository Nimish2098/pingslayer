package com.nimish.pingslayer.model.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class HistoryDataPoint {

  private Instant timestamp;
  private long totalChecks;
  private long successfulChecks;
  private long failedChecks;
  private Double averageResponseTimeMs;
  private Long minResponseTimeMs;
  private Long maxResponseTimeMs;
}