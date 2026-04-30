package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.domain.OutboxEventType;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageStatus;
import com.sportygroup.bettingsettlement.persistence.repository.OutboxMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.kafka.listener.auto-startup=false",
                "spring.task.scheduling.enabled=false"
        })
@ActiveProfiles("test")
class SettlementTriggerServiceTest {

    @Autowired
    private SettlementTriggerService settlementTriggerService;

    @Autowired
    private OutboxMessageRepository outboxMessageRepository;

    @BeforeEach
    void cleanUp() {
        outboxMessageRepository.deleteAll();
    }

    @Test
    void shouldCreateSettlementRequestsForBetsMatchingEventId() {
        EventOutcomeMessage message = new EventOutcomeMessage(
                1001L,
                "Real Madrid vs Barca",
                10L
        );

        int created = settlementTriggerService.createSettlementRequests(message);

        List<OutboxMessageEntity> outboxMessages = outboxMessageRepository.findAll();

        assertThat(created).isEqualTo(3);
        assertThat(outboxMessages).hasSize(3);

        assertThat(outboxMessages)
                .allSatisfy(outboxMessage -> {
                    assertThat(outboxMessage.getEventType())
                            .isEqualTo(OutboxEventType.BET_SETTLEMENT_REQUESTED);
                    assertThat(outboxMessage.getDestination())
                            .isEqualTo("bet-settlements");
                    assertThat(outboxMessage.getStatus())
                            .isEqualTo(OutboxMessageStatus.PENDING);
                    assertThat(outboxMessage.getPayload())
                            .contains("\"eventId\":1001");
                });
    }

    @Test
    void shouldNotCreateDuplicateSettlementRequestsForSameEventOutcome() {
        EventOutcomeMessage message = new EventOutcomeMessage(
                1001L,
                "Real Madrid vs Barca",
                10L
        );

        int firstCreated = settlementTriggerService.createSettlementRequests(message);
        int secondCreated = settlementTriggerService.createSettlementRequests(message);

        List<OutboxMessageEntity> outboxMessages = outboxMessageRepository.findAll();

        assertThat(firstCreated).isEqualTo(3);
        assertThat(secondCreated).isZero();
        assertThat(outboxMessages).hasSize(3);
    }

    @Test
    void shouldNotCreateSettlementRequestsWhenNoBetsMatchEventId() {
        EventOutcomeMessage message = new EventOutcomeMessage(
                9999L,
                "Unknown Event",
                10L
        );

        int created = settlementTriggerService.createSettlementRequests(message);

        assertThat(created).isZero();
        assertThat(outboxMessageRepository.findAll()).isEmpty();
    }
}