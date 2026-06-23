package com.example.inventory.dto;

import com.example.inventory.entity.SalesOrder;
import java.time.Instant;
import java.util.List;

public record SalesOrderResponse(
        Long id,
        String customerName,
        Instant createdAt,
        List<LineResponse> lines
) {
    public static SalesOrderResponse from(SalesOrder order) {
        return new SalesOrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getCreatedAt(),
                order.getLines().stream()
                        .map(line -> new LineResponse(
                                line.getFinishedGood().getId(),
                                line.getFinishedGood().getSku(),
                                line.getFinishedGood().getName(),
                                line.getQuantity()
                        ))
                        .toList()
        );
    }

    public record LineResponse(Long finishedGoodId, String sku, String name, int quantity) {
    }
}
