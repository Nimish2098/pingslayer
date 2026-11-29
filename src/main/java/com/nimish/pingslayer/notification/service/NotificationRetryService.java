package com.nimish.pingslayer.notification.service;

import com.nimish.pingslayer.notification.dto.NotificationResponse;
import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationStatus;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationRetryService {

  private final NotificationRepository repository;

  public NotificationRetryService(
      NotificationRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public NotificationResponse retry(Long id) {

    Notification notification = repository.findById(id)
                                          .orElseThrow(() -> new ResponseStatusException(
                                              HttpStatus.NOT_FOUND,
                                              "Notification not found"
                                          ));

    if (notification.getStatus() != NotificationStatus.FAILED) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Only FAILED notifications can be retried"
      );
    }

    notification.retryManually();

    repository.save(notification);

    return NotificationResponse.from(notification);
  }
}
