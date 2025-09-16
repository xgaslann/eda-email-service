package com.xgaslan.emailservice.kafka;

import com.xgaslan.emailservice.constants.KafkaConstants;
import com.xgaslan.emailservice.dto.Order;
import com.xgaslan.emailservice.dto.OrderEvent;
import com.xgaslan.emailservice.entity.SentEmail;
import com.xgaslan.emailservice.repository.SentEmailRepository;
import com.xgaslan.emailservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderConsumerService {

    private final SentEmailRepository sentEmailRepository;

    private final EmailService emailService;

    @KafkaListener(
            id = "orderConsumerClient",
            topics = KafkaConstants.ORDER_TOPIC_NAME,
            groupId = KafkaConstants.GROUP_ID,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeMessage(OrderEvent event) {
        try {
            log.info("Processing email for order: {}", event.getOrder().getId());
            sendOrderConfirmationEmail(event.getOrder());

        } catch (Exception e) {
            log.warn("Email failed for order: {}, but that's acceptable",
                    event.getOrder().getId(), e);
        }
    }

    private void sendOrderConfirmationEmail(Order order) {
        try {
            if (isEmailAlreadySent(order.getId())) {
                log.info("Email already sent for order: {}, skipping", order.getId());
                return;
            }

            String emailContent = buildEmailContent(order);

            log.info("Sending email to customer for order: {}", order.getId());
            log.info("Email content: Order {} confirmed. Quantity: {}, Total: ${}",
                    order.getName(), order.getQuantity(), order.getPrice() * order.getQuantity());

            String customerEmail = "gorkemaslan73@gmail.com";
             emailService.send(customerEmail, "Order Confirmation", emailContent);

            markEmailAsSent(order.getId());

            log.info("Email sent successfully for order: {}", order.getId());

        } catch (Exception e) {
            log.error("Failed to send email for order: {}", order.getId(), e);
            throw e;
        }
    }

    private boolean isEmailAlreadySent(String orderId) {
        return sentEmailRepository.existsByOrderId(orderId);
    }

    private void markEmailAsSent(String orderId) {
        SentEmail sentEmail = SentEmail.builder()
                .orderId(orderId)
                .sentAt(LocalDateTime.now())
                .emailType("ORDER_CONFIRMATION")
                .build();

        sentEmailRepository.save(sentEmail);
        log.debug("Marked email as sent for order: {}", orderId);
    }

    private String buildEmailContent(Order order) {
        return String.format(
                """
                        Dear Customer,
                        
                        Your order has been confirmed!
                        
                        Order Details:
                        Product: %s
                        Quantity: %d
                        Unit Price: $%.2f
                        Total: $%.2f
                        
                        Thank you for your order!
                        
                        Best regards,
                        Your Store Team""",

                order.getName(),
                order.getQuantity(),
                order.getPrice(),
                order.getPrice() * order.getQuantity()
        );
    }
}
