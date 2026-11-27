package com.nimish.pingslayer.controller;


import com.nimish.pingslayer.model.dto.AvailabilityResponse;
import com.nimish.pingslayer.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class AvailabilityController {

  private final AvailabilityService availabilityService;

  @GetMapping("/{id}/availability")
  public AvailabilityResponse getAvailability(
      @PathVariable Long id,
      @RequestParam(defaultValue = "24h") String period
  ) {
    return availabilityService.getAvailability(id, period);
  }
}
