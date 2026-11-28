package com.nimish.pingslayer.service;


import com.nimish.pingslayer.model.MonitoredEndpoint;
import com.nimish.pingslayer.model.dto.IncidentResponse;
import com.nimish.pingslayer.model.Incident;
import com.nimish.pingslayer.model.IncidentStatus;
import com.nimish.pingslayer.repository.EndpointRepository;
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
  private final EmailNotificationService emailNotificationService;
  private final EndpointRepository endpointRepository;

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

      Incident savedIncident = incidentRepository.save(incident);

      notifyIncidentOpened(savedIncident);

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

      Incident savedIncident = incidentRepository.save(incident);

      notifyIncidentResolved(savedIncident);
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

  private void notifyIncidentOpened(Incident incident) {

    MonitoredEndpoint endpoint = endpointRepository
        .findById(incident.getEndpointId())
        .orElse(null);

    if (endpoint == null) {
      return;
    }

    String subject = "[PingSlayer] INCIDENT DETECTED - "
                     + endpoint.getName();

    String body = """
            PINGSLAYER - INCIDENT DETECTED

            An endpoint has become unavailable.

            Endpoint: %s
            URL: %s
            Status: DOWN
            Cause: %s
            Started At: %s

            PingSlayer monitoring system.
            """.formatted(
        endpoint.getName(),
        endpoint.getUrl(),
        incident.getCause(),
        incident.getStartedAt()
    );

    emailNotificationService.sendEmail(subject, body);
  }
  private void notifyIncidentResolved(Incident incident) {

    MonitoredEndpoint endpoint = endpointRepository
        .findById(incident.getEndpointId())
        .orElse(null);

    if (endpoint == null) {
      return;
    }

    String subject = "[PingSlayer] INCIDENT RESOLVED - "
                     + endpoint.getName();

    String body = """
            PINGSLAYER - INCIDENT RESOLVED

            Your monitored endpoint has recovered.

            Endpoint: %s
            URL: %s
            Status: UP
            Started At: %s
            Resolved At: %s
            Outage Duration: %s

            The endpoint is responding again.

            PingSlayer monitoring system.
            """.formatted(
        endpoint.getName(),
        endpoint.getUrl(),
        incident.getStartedAt(),
        incident.getResolvedAt(),
        formatDuration(incident.getDurationSeconds())
    );

    emailNotificationService.sendEmail(subject, body);
  }

  private String formatDuration(Long seconds) {

    if (seconds == null || seconds < 0) {
      return "Unknown";
    }

    long hours = seconds / 3600;
    long minutes = (seconds % 3600) / 60;
    long remainingSeconds = seconds % 60;

    if (hours > 0) {
      return "%d hours %d minutes".formatted(hours, minutes);
    }

    if (minutes > 0) {
      return "%d minutes %d seconds".formatted(
          minutes,
          remainingSeconds
      );
    }

    return "%d seconds".formatted(remainingSeconds);
  }
}