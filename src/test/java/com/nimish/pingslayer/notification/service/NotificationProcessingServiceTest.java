package com.nimish.pingslayer.notification.service;

import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationStatus;
import com.nimish.pingslayer.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationProcessingServiceTest {

  private NotificationRepository repository;
  private TestDeliveryService deliveryService;
  private NotificationProcessingService processingService;

  @BeforeEach
  void setUp() {
    repository = Mockito.mock(NotificationRepository.class);
    deliveryService = new TestDeliveryService();
    processingService = new NotificationProcessingService(
        repository,
        deliveryService
    );
  }

  @Test
  void persistsAttemptBeforeSendingAndPersistsSentResult() {
    Notification notification = processingNotification();
    java.util.List<String> events = new java.util.ArrayList<>();
    when(repository.findById(1L)).thenReturn(Optional.of(notification));
    Mockito.doAnswer(invocation -> {
      events.add("save");
      Notification saved = invocation.getArgument(0);
      assertEquals(1, saved.getAttempts());
      assertEquals(NotificationStatus.PROCESSING, saved.getStatus());
      return saved;
    }).doAnswer(invocation -> {
      events.add("save");
      return invocation.getArgument(0);
    })
      .when(repository).save(any(Notification.class));
    deliveryService.onSend = delivered -> events.add("send");

    processingService.process(1L);

    assertEquals(java.util.List.of("save", "send", "save"), events.subList(0, 3));
    verify(repository, Mockito.times(2)).save(notification);
    assertEquals(1, deliveryService.sendCount);
    assertEquals(NotificationStatus.SENT, notification.getStatus());
  }

  @Test
  void ignoresNotificationThatIsNotProcessing() {
    Notification notification = new Notification();

    when(repository.findById(1L)).thenReturn(Optional.of(notification));

    processingService.process(1L);

    assertEquals(0, deliveryService.sendCount);
    verify(repository, never()).save(any());
  }

  @Test
  void persistsPendingResultAfterDeliveryFailure() {
    Notification notification = processingNotification();
    when(repository.findById(1L)).thenReturn(Optional.of(notification));
    deliveryService.failure = new IllegalStateException("mail unavailable");

    processingService.process(1L);

    assertEquals(NotificationStatus.PENDING, notification.getStatus());
    assertEquals("mail unavailable", notification.getLastError());
  }

  @Test
  void persistsFailedResultAfterFinalAttemptFailure() {
    Notification notification = processingNotification();
    for (int i = 0; i < 5; i++) {
      notification.incrementAttempts();
    }
    notification.setStatus(NotificationStatus.PROCESSING);
    when(repository.findById(1L)).thenReturn(Optional.of(notification));
    deliveryService.failure = new IllegalStateException("mail unavailable");

    processingService.process(1L);

    assertEquals(NotificationStatus.FAILED, notification.getStatus());
  }

  private Notification processingNotification() {
    Notification notification = new Notification();
    notification.markProcessing();
    return notification;
  }

  private static class TestDeliveryService extends NotificationDeliveryService {
    int sendCount;
    RuntimeException failure;
    java.util.function.Consumer<Notification> onSend;

    TestDeliveryService() {
      super(null);
    }

    @Override
    public void send(Notification notification) {
      sendCount++;
      if (onSend != null) {
        onSend.accept(notification);
      }
      if (failure != null) {
        throw failure;
      }
    }
  }
}
