package com.nimish.pingslayer.controller;


import com.nimish.pingslayer.model.dto.IncidentResponse;
import com.nimish.pingslayer.repository.EndpointRepository;
import com.nimish.pingslayer.service.IncidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
public class EndpointIncidentController {

  private final IncidentService incidentService;
  private final EndpointRepository endpointRepository;

  @GetMapping("/{id}/incidents")
  public List<IncidentResponse> getEndpointIncidents(
      @PathVariable Long id
  ) {

    if (!endpointRepository.existsById(id)) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Endpoint not found"
      );
    }

    return incidentService.getEndpointIncidents(id);
  }
}