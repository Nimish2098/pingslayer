package com.nimish.pingslayer.notification.service;


import com.nimish.pingslayer.notification.model.Notification;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationDeliveryService {

  private final JavaMailSender mailSender;

  public NotificationDeliveryService(
      JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void send(Notification notification) {

    if (notification.getRecipient() == null
        || notification.getRecipient().isBlank()) {
      throw new IllegalStateException(
          "Email recipient is not configured"
      );
    }

    SimpleMailMessage message = new SimpleMailMessage();

    message.setTo(notification.getRecipient());
    message.setSubject(notification.getSubject());
    message.setText(notification.getBody());

    mailSender.send(message);
  }
}
