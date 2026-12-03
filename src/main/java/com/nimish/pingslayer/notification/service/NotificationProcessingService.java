package com.nimish.pingslayer.notification.service;


import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationStatus;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class NotificationProcessingService {

  private static final int MAX_ATTEMPTS = 6;

  private final NotificationRepository repository;
  private final NotificationDeliveryService deliveryService;

  public NotificationProcessingService(
      NotificationRepository repository,
      NotificationDeliveryService deliveryService) {
    this.repository = repository;
    this.deliveryService = deliveryService;
  }

  public void process(Long notificationId) {

    Notification notification =
        repository.findById(notificationId)
                  .orElse(null);

    if (notification == null
        || notification.getStatus()
           != NotificationStatus.PROCESSING) {
      return;
    }

    notification.incrementAttempts();
    repository.save(notification);

    try {
      deliveryService.send(notification);

      notification.markSent();

    } catch (Exception ex) {

      String error = truncate(
          ex.getMessage() == null
          ? ex.getClass().getSimpleName()
          : ex.getMessage(),
          2000
      );

      if (notification.getAttempts() >= MAX_ATTEMPTS) {

        notification.markFailed(error);

      } else {

        Instant retryAt = Instant.now().plusSeconds(
            retryDelaySeconds(notification.getAttempts())
        );

        notification.markPending(retryAt, error);
      }
    }

    repository.save(notification);
  }

  private long retryDelaySeconds(int attempt) {

    // attempt 1 = 30 sec
    // attempt 2 = 60 sec
    // attempt 3 = 120 sec
    // attempt 4 = 240 sec
    // attempt 5 = 480 sec

    long base = 30L * (1L << (attempt - 1));

    // Add jitter to reduce simultaneous retries.
    long jitter = ThreadLocalRandom.current()
                                   .nextLong(0, Math.max(2, base / 4));

    return base + jitter;
  }

  private String truncate(String value, int maxLength) {

    if (value == null) {
      return null;
    }

    return value.length() <= maxLength
           ? value
           : value.substring(0, maxLength);
  }
}
