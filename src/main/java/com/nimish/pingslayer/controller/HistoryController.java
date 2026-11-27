package com.nimish.pingslayer.controller;

import com.nimish.pingslayer.model.dto.HistoryResponse;
import com.nimish.pingslayer.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class HistoryController {

  private final HistoryService historyService;

  @GetMapping("/{id}/history")
  public HistoryResponse getHistory(
      @PathVariable Long id,
      @RequestParam(defaultValue = "24h") String period,
      @RequestParam(defaultValue = "5m") String bucket
  ) {
    return historyService.getHistory(id, period, bucket);
  }
}