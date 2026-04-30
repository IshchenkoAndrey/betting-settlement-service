package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.domain.AggregateType;
import com.sportygroup.bettingsettlement.domain.OutboxEventType;
import com.sportygroup.bettingsettlement.domain.port.BetSettlementMessagePublisher;
import com.sportygroup.bettingsettlement.infrastructure.rocketmq.message.BetSettlementMessage;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageStatus;
import com.sportygroup.bettingsettlement.persistence.repository.OutboxMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.kafka.listener.auto-startup=false",
                "spring.task.scheduling.enabled=false"
        }
)
@ActiveProfiles("test")
class OutboxPublisherServiceTest {

    @Autowired
    private OutboxPublisherService outboxPublisherService;

    @Autowired
    private OutboxMessageRepository outboxMessageRepository;

    @MockitoBean
    private BetSettlementMessagePublisher betSettlementMessagePublisher;

    @BeforeEach
    void cleanUp() {
        outboxMessageRepository.deleteAll();
        reset(betSettlementMessagePublisher);
    }

    @Test
    void shouldPublishPendingOutboxMessageAndMarkItAsSent() {
        OutboxMessageEntity entity = outboxMessageRepository.save(
                createOutboxMessage(validPayload())
        );

        int published = outboxPublisherService.publishPendingMessages(10);

        OutboxMessageEntity updated = outboxMessageRepository.findById(entity.getId())
                .orElseThrow();

        assertThat(published).isEqualTo(1);
        assertThat(updated.getStatus()).isEqualTo(OutboxMessageStatus.SENT);
        assertThat(updated.getSentAt()).isNotNull();
        assertThat(updated.getRetryCount()).isZero();

        verify(betSettlementMessagePublisher, times(1))
                .publish(any(BetSettlementMessage.class));
    }

    @Test
    void shouldRetryFailedMessageWhenPayloadCannotBeDeserialized() {
        OutboxMessageEntity entity = outboxMessageRepository.save(
                createOutboxMessage("{ invalid-json }")
        );

        int published = outboxPublisherService.publishPendingMessages(10);

        OutboxMessageEntity updated = outboxMessageRepository.findById(entity.getId())
                .orElseThrow();

        assertThat(published).isZero();
        assertThat(updated.getStatus()).isEqualTo(OutboxMessageStatus.PENDING);
        assertThat(updated.getRetryCount()).isEqualTo(1);
        assertThat(updated.getNextRetryAt()).isNotNull();
        assertThat(updated.getLastError()).isNotBlank();

        verifyNoInteractions(betSettlementMessagePublisher);
    }

    @Test
    void shouldMarkMessageAsFailedAfterThreeFailedAttempts() {
        OutboxMessageEntity entity = createOutboxMessage("{ invalid-json }");
        entity.setRetryCount(2);

        OutboxMessageEntity saved = outboxMessageRepository.save(entity);

        int published = outboxPublisherService.publishPendingMessages(10);

        OutboxMessageEntity updated = outboxMessageRepository.findById(saved.getId())
                .orElseThrow();

        assertThat(published).isZero();
        assertThat(updated.getStatus()).isEqualTo(OutboxMessageStatus.FAILED);
        assertThat(updated.getRetryCount()).isEqualTo(3);
        assertThat(updated.getLastError()).isNotBlank();

        verifyNoInteractions(betSettlementMessagePublisher);
    }

    @Test
    void shouldNotPublishMessageBeforeNextRetryAt() {
        OutboxMessageEntity entity = createOutboxMessage(validPayload());
        entity.setNextRetryAt(Instant.now().plusSeconds(60));

        outboxMessageRepository.save(entity);

        int published = outboxPublisherService.publishPendingMessages(10);

        assertThat(published).isZero();

        verifyNoInteractions(betSettlementMessagePublisher);
    }

    private OutboxMessageEntity createOutboxMessage(String payload) {
        return createOutboxMessage("1", payload);
    }

    private OutboxMessageEntity createOutboxMessage(String aggregateId, String payload) {
        return OutboxMessageEntity.builder()
                .eventType(OutboxEventType.BET_SETTLEMENT_REQUESTED)
                .aggregateType(AggregateType.BET)
                .aggregateId(aggregateId)
                .destination("bet-settlements")
                .messageKey(aggregateId)
                .payload(payload)
                .status(OutboxMessageStatus.PENDING)
                .retryCount(0)
                .build();
    }

    @Test
    void shouldRespectBatchSize() {
        outboxMessageRepository.save(createOutboxMessage("1", validPayload()));
        outboxMessageRepository.save(createOutboxMessage("2", validPayload()));
        outboxMessageRepository.save(createOutboxMessage("3", validPayload()));

        int published = outboxPublisherService.publishPendingMessages(2);

        assertThat(published).isEqualTo(2);

        verify(betSettlementMessagePublisher, times(2))
                .publish(any());
    }

    private String validPayload() {
        return """
                {
                  "betId": 1,
                  "userId": 101,
                  "eventId": 1001,
                  "eventMarketId": 501,
                  "eventWinnerId": 10,
                  "actualWinnerId": 10,
                  "betAmount": 25.00,
                  "isWinningBet": true
                }
                """;
    }


}