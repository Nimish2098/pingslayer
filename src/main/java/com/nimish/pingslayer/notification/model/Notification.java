package com.nimish.pingslayer.notification.model;


import jakarta.persistence.*;
import lombok.Setter;

import java.time.Instant;

@Entity
@Setter
@Table(
    name = "notification",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_notification_incident_event",
            columnNames = {"incident_id", "event_type"}
        )
    }
)
public class Notification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "incident_id", nullable = false)
  private Long incidentId;

  @Column(name = "endpoint_id", nullable = false)
  private Long endpointId;

  @Enumerated(EnumType.STRING)
  @Column(name = "event_type", nullable = false)
  private NotificationEventType eventType;

  @Column(nullable = false)
  private String recipient;

  @Column(nullable = false, length = 500)
  private String subject;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String body;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private NotificationStatus status = NotificationStatus.PENDING;

  @Column(nullable = false)
  private int attempts = 0;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "next_attempt_at", nullable = false)
  private Instant nextAttemptAt;

  @Column(name = "claimed_at")
  private Instant claimedAt;

  @Column(name = "sent_at")
  private Instant sentAt;

  @Column(name = "last_error", columnDefinition = "TEXT")
  private String lastError;

  @PrePersist
  void onCreate() {
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
    nextAttemptAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }

  public void markProcessing() {
    status = NotificationStatus.PROCESSING;
    claimedAt = Instant.now();
  }

  public void markSent() {
    status = NotificationStatus.SENT;
    sentAt = Instant.now();
    claimedAt = null;
    lastError = null;
  }

  public void markPending(Instant retryAt, String error) {
    status = NotificationStatus.PENDING;
    nextAttemptAt = retryAt;
    claimedAt = null;
    lastError = error;
  }

  public void markFailed(String error) {
    status = NotificationStatus.FAILED;
    claimedAt = null;
    lastError = error;
  }
  public void retryManually() {
    status = NotificationStatus.PENDING;
    attempts = 0;
    nextAttemptAt = Instant.now();
    claimedAt = null;
    sentAt = null;
    lastError = null;
  }
  public void incrementAttempts() {
    attempts++;
  }

  public Long getId() {
    return id;
  }

  public Long getIncidentId() {
    return incidentId;
  }

  public Long getEndpointId() {
    return endpointId;
  }

  public NotificationEventType getEventType() {
    return eventType;
  }

  public String getRecipient() {
    return recipient;
  }

  public String getSubject() {
    return subject;
  }

  public String getBody() {
    return body;
  }

  public NotificationStatus getStatus() {
    return status;
  }

  public int getAttempts() {
    return attempts;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public Instant getNextAttemptAt() {
    return nextAttemptAt;
  }

  public Instant getClaimedAt() {
    return claimedAt;
  }

  public Instant getSentAt() {
    return sentAt;
  }

  public String getLastError() {
    return lastError;
  }

}


