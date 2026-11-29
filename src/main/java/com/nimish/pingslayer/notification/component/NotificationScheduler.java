package com.nimish.pingslayer.notification.component;

import com.nimish.pingslayer.notification.service.NotificationClaimService;
import com.nimish.pingslayer.notification.service.NotificationProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationScheduler {

  private static final Logger log =
      LoggerFactory.getLogger(NotificationScheduler.class);

  private static final int BATCH_SIZE = 20;

  private final NotificationClaimService claimService;
  private final NotificationProcessingService processingService;

  public NotificationScheduler(
      NotificationClaimService claimService,
      NotificationProcessingService processingService) {
    this.claimService = claimService;
    this.processingService = processingService;
  }

  @Scheduled(fixedDelay = 5000)
  public void processNotifications() {

    List<Long> ids = claimService.claimBatch(BATCH_SIZE);

    for (Long id : ids) {
      try {
        processingService.process(id);
      } catch (Exception ex) {
        log.error(
            "Unexpected error processing notification {}",
            id,
            ex
        );
      }
    }
  }
}
