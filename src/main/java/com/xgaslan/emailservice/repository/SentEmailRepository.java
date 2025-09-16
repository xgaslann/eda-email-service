package com.xgaslan.emailservice.repository;

import com.xgaslan.emailservice.entity.SentEmail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentEmailRepository extends JpaRepository<SentEmail, Long> {
    boolean existsByOrderId(String orderId);
}