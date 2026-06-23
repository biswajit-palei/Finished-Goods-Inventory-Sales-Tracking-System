package com.example.inventory.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class ManagerNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long finishedGoodId;

    private String message;

    private Instant createdAt = Instant.now();

    private boolean acknowledged;

    protected ManagerNotification() {
    }

    public ManagerNotification(Long finishedGoodId, String message) {
        this.finishedGoodId = finishedGoodId;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public Long getFinishedGoodId() {
        return finishedGoodId;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
    }
}
