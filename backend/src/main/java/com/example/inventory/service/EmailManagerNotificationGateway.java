package com.example.inventory.service;

import com.example.inventory.entity.FinishedGood;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailManagerNotificationGateway implements ManagerNotificationGateway {
    private static final Logger log = LoggerFactory.getLogger(EmailManagerNotificationGateway.class);

    @Override
    public void sendLowStockAlert(FinishedGood good, String message) {
        // Replace this with JavaMailSender for SMTP delivery in production.
        log.info("EMAIL low-stock alert for SKU {}: {}", good.getSku(), message);
    }
}
