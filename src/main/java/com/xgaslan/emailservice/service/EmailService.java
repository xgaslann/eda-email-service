package com.xgaslan.emailservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void send(String toEmail, String subject, String content) {
        try {
            // Email gönderme simulation
            log.info("Sending email to: {}", toEmail);
            log.info("Subject: {}", subject);
            log.info("Content: {}", content);

            // Gerçek email gönderimi burada yapılacak
            // Örnek implementasyonlar aşağıda

            // Simulation delay
            Thread.sleep(100);

            log.info("Email sent successfully to: {}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send email to: {}", toEmail, e);
            throw new RuntimeException("Email sending failed", e);
        }
    }
}