package com.sportygroup.bettingsettlement.persistence.entity;

import com.sportygroup.bettingsettlement.domain.AggregateType;
import com.sportygroup.bettingsettlement.domain.OutboxEventType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(
        name = "outbox_messages",
        indexes = {
                @Index(name = "idx_outbox_messages_status_created_at", columnList = "status, created_at"),
                @Index(name = "idx_outbox_messages_aggregate_id", columnList = "aggregate_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_outbox_messages_event_type_aggregate_id",
                        columnNames = {"event_type", "aggregate_id"})
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private OutboxEventType eventType;

    // helps with tracing and debugging e.g. betId, settlementId, eventId
    @Column(nullable = false, length = 100)
    private String aggregateId;

    //e.g. BET, SETTLEMENT, etc. helps with filtering and processing messages
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private AggregateType aggregateType;

    //Destination topic/queue name e.g. bet-settlements
    @Column(nullable = false, length = 150)
    private String destination;

    // JSON payload of the event that will be sent to RocketMQ
    @Lob
    @Column(nullable = false)
    private String payload;

    //message key for downstream ordering / idempotency, e.g. userId, eventId, etc.
    @Column(length = 100)
    private String messageKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OutboxMessageStatus status;

    @Column(nullable = false)
    private int retryCount;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant nextRetryAt;

    private Instant sentAt;

    @Column(length = 1000)
    private String lastError;

    @Version
    private Long version;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
             status = OutboxMessageStatus.PENDING;
        }
    }

}
