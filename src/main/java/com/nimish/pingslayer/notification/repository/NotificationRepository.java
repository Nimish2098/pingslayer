package com.nimish.pingslayer.notification.repository;


import com.nimish.pingslayer.notification.model.Notification;
import com.nimish.pingslayer.notification.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository
    extends JpaRepository<Notification, Long> {

  List<Notification> findByIncidentIdOrderByCreatedAtAsc(
      Long incidentId
  );

  List<Notification> findAllByOrderByCreatedAtDesc();

  List<Notification> findByStatusOrderByCreatedAtAsc(
      NotificationStatus status
  );

  @Modifying
  @Query(value = """
        UPDATE notification
        SET status = 'PENDING',
            claimed_at = NULL,
            next_attempt_at = NOW(),
            updated_at = NOW()
        WHERE status = 'PROCESSING'
          AND claimed_at < NOW() - INTERVAL '5 minutes'
        """, nativeQuery = true)
  int recoverStaleNotifications();

  @Query(value = """
        SELECT *
        FROM notification
        WHERE status = 'PENDING'
          AND next_attempt_at <= NOW()
        ORDER BY next_attempt_at ASC, created_at ASC
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
  List<Notification> findPendingForClaim(
      @Param("batchSize") int batchSize
  );


}

