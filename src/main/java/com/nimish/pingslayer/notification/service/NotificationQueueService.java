package com.nimish.pingslayer.notification.service;

import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationEventType;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class NotificationQueueService {

  private final NotificationRepository notificationRepository;

  @Value("${pingslayer.alerts.email-recipient:}")
  private String recipient;

  public NotificationQueueService(
      NotificationRepository notificationRepository) {
    this.notificationRepository = notificationRepository;
  }

  public void queueNotification(
      Long incidentId,
      Long endpointId,
      NotificationEventType eventType,
      String subject,
      String body) {

    if (recipient == null || recipient.isBlank()) {
      return;
    }

    Notification notification = new Notification();

    notification.setIncidentId(incidentId);
    notification.setEndpointId(endpointId);
    notification.setEventType(eventType);
    notification.setRecipient(recipient);
    notification.setSubject(subject);
    notification.setBody(body);

    notificationRepository.save(notification);
  }
}
