package com.nimish.pingslayer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailNotificationService {

  private final JavaMailSender mailSender;
  private final String recipient;

  public EmailNotificationService(
      JavaMailSender mailSender,
      @Value("${pingslayer.alerts.email-recipient:}")
      String recipient
  ) {
    this.mailSender = mailSender;
    this.recipient = recipient;
  }

  public void sendEmail(String subject, String body) {

    if (recipient == null || recipient.isBlank()) {
      log.warn("Alert recipient not configured. Email skipped.");
      return;
    }

    try {

      SimpleMailMessage message = new SimpleMailMessage();

      message.setTo(recipient);
      message.setSubject(subject);
      message.setText(body);

      mailSender.send(message);

      log.info("Email alert sent successfully to {}", recipient);

    } catch (Exception e) {

      log.error("Failed to send email alert", e);
    }
  }
}