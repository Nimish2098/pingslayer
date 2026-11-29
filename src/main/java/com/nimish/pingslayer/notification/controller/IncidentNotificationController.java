package com.nimish.pingslayer.notification.controller;



import com.nimish.pingslayer.notification.dto.NotificationResponse;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidents/{incidentId}/notifications")
public class IncidentNotificationController {

  private final NotificationRepository repository;

  public IncidentNotificationController(
      NotificationRepository repository) {
    this.repository = repository;
  }

  @GetMapping
  public List<NotificationResponse> getIncidentNotifications(
      @PathVariable Long incidentId) {

    return repository
        .findByIncidentIdOrderByCreatedAtAsc(incidentId)
        .stream()
        .map(NotificationResponse::from)
        .toList();
  }
}
