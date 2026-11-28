package com.nimish.pingslayer.service;


import com.nimish.pingslayer.model.dto.IncidentResponse;
import com.nimish.pingslayer.model.Incident;
import com.nimish.pingslayer.model.IncidentStatus;
import com.nimish.pingslayer.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {

  private final IncidentRepository incidentRepository;

  /**
   * Processes the result of a health check.
   *
   * Failure:
   * - Opens an incident if none exists.
   * - Updates the cause if one is already open.
   *
   * Success:
   * - Resolves an existing open incident.
   * - Does nothing if no incident exists.
   */
  @Transactional
  public void processCheck(
      Long endpointId,
      boolean success,
      String error
  ) {

    var existingIncident = incidentRepository
        .findByEndpointIdAndStatus(
            endpointId,
            IncidentStatus.OPEN
        );

    if (!success) {

      if (existingIncident.isPresent()) {

        Incident incident = existingIncident.get();

        incident.setCause(normalizeCause(error));

        incidentRepository.save(incident);

        return;
      }

      Incident incident = new Incident();

      incident.setEndpointId(endpointId);
      incident.setStatus(IncidentStatus.OPEN);
      incident.setStartedAt(Instant.now());
      incident.setCause(normalizeCause(error));

      incidentRepository.save(incident);

      return;
    }

    if (existingIncident.isPresent()) {

      Incident incident = existingIncident.get();

      Instant resolvedAt = Instant.now();

      incident.setStatus(IncidentStatus.RESOLVED);
      incident.setResolvedAt(resolvedAt);

      long durationSeconds = Duration.between(
          incident.getStartedAt(),
          resolvedAt
      ).getSeconds();

      incident.setDurationSeconds(
          Math.max(durationSeconds, 0)
      );

      incidentRepository.save(incident);
    }
  }

  @Transactional(readOnly = true)
  public List<IncidentResponse> getAllIncidents() {

    return incidentRepository.findAllByOrderByStartedAtDesc()
                             .stream()
                             .map(this::mapToResponse)
                             .toList();
  }

  @Transactional(readOnly = true)
  public List<IncidentResponse> getOpenIncidents() {

    return incidentRepository
        .findByStatusOrderByStartedAtDesc(
            IncidentStatus.OPEN
        )
        .stream()
        .map(this::mapToResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public IncidentResponse getIncident(Long incidentId) {

    Incident incident = incidentRepository.findById(incidentId)
                                          .orElseThrow(() -> new ResponseStatusException(
                                              HttpStatus.NOT_FOUND,
                                              "Incident not found"
                                          ));

    return mapToResponse(incident);
  }

  @Transactional(readOnly = true)
  public List<IncidentResponse> getEndpointIncidents(
      Long endpointId
  ) {

    return incidentRepository
        .findByEndpointIdOrderByStartedAtDesc(endpointId)
        .stream()
        .map(this::mapToResponse)
        .toList();
  }

  private IncidentResponse mapToResponse(Incident incident) {

    Long duration = incident.getDurationSeconds();

    if (incident.getStatus() == IncidentStatus.OPEN) {

      duration = Duration.between(
          incident.getStartedAt(),
          Instant.now()
      ).getSeconds();

      duration = Math.max(duration, 0);
    }

    return new IncidentResponse(
        incident.getId(),
        incident.getEndpointId(),
        incident.getStatus().name(),
        incident.getStartedAt(),
        incident.getResolvedAt(),
        duration,
        incident.getCause()
    );
  }

  private String normalizeCause(String error) {

    if (error == null || error.isBlank()) {
      return "Health check failed";
    }

    if (error.length() > 1000) {
      return error.substring(0, 1000);
    }

    return error;
  }
}