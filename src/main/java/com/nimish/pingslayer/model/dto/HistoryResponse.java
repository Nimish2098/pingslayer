package com.nimish.pingslayer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class HistoryResponse {

  private Long endpointId;
  private String period;
  private String bucket;
  private List<HistoryDataPoint> dataPoints;
}