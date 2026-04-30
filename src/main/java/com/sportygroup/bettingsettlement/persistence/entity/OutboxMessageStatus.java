package com.sportygroup.bettingsettlement.persistence.entity;

public enum OutboxMessageStatus {
    PENDING,
    PROCESSING,
    SENT,
    FAILED
}
