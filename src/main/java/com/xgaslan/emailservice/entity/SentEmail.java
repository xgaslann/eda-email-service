package com.xgaslan.emailservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sent_emails")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SentEmail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String orderId;

    private String emailType;

    private LocalDateTime sentAt;
}
