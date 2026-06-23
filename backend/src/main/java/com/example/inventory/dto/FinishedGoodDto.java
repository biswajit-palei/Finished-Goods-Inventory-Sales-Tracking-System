package com.example.inventory.dto;

import com.example.inventory.entity.FinishedGood;

public record FinishedGoodDto(
        Long id,
        String sku,
        String name,
        int availableStock,
        int reorderThreshold,
        boolean lowStockFlag
) {
    public static FinishedGoodDto from(FinishedGood good) {
        return new FinishedGoodDto(
                good.getId(),
                good.getSku(),
                good.getName(),
                good.getAvailableStock(),
                good.getReorderThreshold(),
                good.isLowStockFlag()
        );
    }
}
