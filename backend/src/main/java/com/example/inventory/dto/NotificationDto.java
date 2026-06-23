package com.example.inventory.dto;

import com.example.inventory.entity.ManagerNotification;
import java.time.Instant;

public record NotificationDto(
        Long id,
        Long finishedGoodId,
        String message,
        Instant createdAt,
        boolean acknowledged
) {
    public static NotificationDto from(ManagerNotification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getFinishedGoodId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isAcknowledged()
        );
    }
}
