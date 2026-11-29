package com.nimish.pingslayer.notification.controller;

import com.nimish.pingslayer.notification.dto.NotificationResponse;
import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationStatus;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import com.nimish.pingslayer.notification.service.NotificationRetryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

  private final NotificationRepository repository;
  private final NotificationRetryService retryService;

  public NotificationController(
      NotificationRepository repository,NotificationRetryService retryService) {
    this.repository = repository;
    this.retryService = retryService;
  }

  @GetMapping
  public List<NotificationResponse> getNotifications(
      @RequestParam(required = false)
      NotificationStatus status) {

    List<Notification> notifications;

    if (status == null) {
      notifications = repository.findAllByOrderByCreatedAtDesc();
    } else {
      notifications = repository.findByStatusOrderByCreatedAtAsc(
          status
      );
    }

    return notifications.stream()
                        .map(NotificationResponse::from)
                        .toList();
  }

  @GetMapping("/{id}")
  public NotificationResponse getNotification(
      @PathVariable Long id) {

    Notification notification = repository.findById(id)
                                          .orElseThrow(() -> new ResponseStatusException(
                                              HttpStatus.NOT_FOUND,
                                              "Notification not found"
                                          ));

    return NotificationResponse.from(notification);
  }

  @PostMapping("/{id}/retry")
  public NotificationResponse retry(@PathVariable Long id) {
    return retryService.retry(id);
  }
}
