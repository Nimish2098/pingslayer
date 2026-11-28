package com.nimish.pingslayer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class IncidentResponse {

  private Long id;
  private Long endpointId;
  private String status;
  private Instant startedAt;
  private Instant resolvedAt;
  private Long durationSeconds;
  private String cause;
}