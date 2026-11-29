package com.nimish.pingslayer.notification.dto;



import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationEventType;
import com.nimish.pingslayer.notification.model.NotificationStatus;

import java.time.Instant;

public record NotificationResponse(
    Long id,
    Long incidentId,
    Long endpointId,
    NotificationEventType eventType,
    String recipient,
    String subject,
    NotificationStatus status,
    int attempts,
    Instant createdAt,
    Instant updatedAt,
    Instant nextAttemptAt,
    Instant sentAt,
    String lastError
) {
  public static NotificationResponse from(Notification n) {
    return new NotificationResponse(
        n.getId(),
        n.getIncidentId(),
        n.getEndpointId(),
        n.getEventType(),
        n.getRecipient(),
        n.getSubject(),
        n.getStatus(),
        n.getAttempts(),
        n.getCreatedAt(),
        n.getUpdatedAt(),
        n.getNextAttemptAt(),
        n.getSentAt(),
        n.getLastError()
    );
  }
}
