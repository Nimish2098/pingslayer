package com.nimish.pingslayer.notification.service;

import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationClaimService {

  private final NotificationRepository repository;

  public NotificationClaimService(NotificationRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public List<Long> claimBatch(int batchSize) {

    repository.recoverStaleNotifications();

    List<Notification> notifications =
        repository.findPendingForClaim(batchSize);

    notifications.forEach(Notification::markProcessing);

    repository.saveAll(notifications);

    return notifications.stream()
                        .map(Notification::getId)
                        .toList();
  }
}
