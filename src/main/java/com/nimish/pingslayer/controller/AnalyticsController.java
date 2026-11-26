
package com.nimish.pingslayer.controller;

import com.nimish.pingslayer.model.dto.AnalyticsResponse;
import com.nimish.pingslayer.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class AnalyticsController {

  private final AnalyticsService analyticsService;

  @GetMapping("/{id}/analytics")
  public AnalyticsResponse getAnalytics(
      @PathVariable Long id,
      @RequestParam(defaultValue = "24h") String period
  ) {
    return analyticsService.getAnalytics(id, period);
  }
}
