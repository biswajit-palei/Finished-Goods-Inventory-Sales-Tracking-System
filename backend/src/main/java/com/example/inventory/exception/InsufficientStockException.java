package com.example.inventory.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long finishedGoodId) {
        super("Insufficient stock for finished good id " + finishedGoodId);
    }
}
