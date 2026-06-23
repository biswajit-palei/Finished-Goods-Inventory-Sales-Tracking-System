package com.example.inventory.event;

import java.util.Set;

public record SaleCompletedEvent(Long salesOrderId, Set<Long> finishedGoodIds) {
}
