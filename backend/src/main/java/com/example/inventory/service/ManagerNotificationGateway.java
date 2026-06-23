package com.example.inventory.service;

import com.example.inventory.entity.FinishedGood;

public interface ManagerNotificationGateway {
    void sendLowStockAlert(FinishedGood good, String message);
}
