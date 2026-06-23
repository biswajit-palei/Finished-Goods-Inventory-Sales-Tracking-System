package com.example.inventory.service;

import com.example.inventory.entity.FinishedGood;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MobileManagerNotificationGateway implements ManagerNotificationGateway {
    private static final Logger log = LoggerFactory.getLogger(MobileManagerNotificationGateway.class);

    @Override
    public void sendLowStockAlert(FinishedGood good, String message) {
        // Replace this with Twilio SMS, Firebase Cloud Messaging, or an app push provider.
        log.info("MOBILE low-stock alert for SKU {}: {}", good.getSku(), message);
    }
}
