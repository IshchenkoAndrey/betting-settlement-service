package com.sportygroup.bettingsettlement.infrastructure.kafka;

import com.sportygroup.bettingsettlement.application.SettlementTriggerService;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.Acknowledgment;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class KafkaEventOutcomeConsumerTest {

    private final SettlementTriggerService settlementTriggerService =
            mock(SettlementTriggerService.class);

    private final KafkaEventOutcomeConsumer consumer =
            new KafkaEventOutcomeConsumer(settlementTriggerService);

    @Test
    void shouldCreateSettlementRequestsAndAcknowledgeMessage() {
        EventOutcomeMessage message =
                new EventOutcomeMessage(1001L, "Real Madrid vs Barca", 10L);

        Acknowledgment acknowledgment = mock(Acknowledgment.class);

        when(settlementTriggerService.createSettlementRequests(message))
                .thenReturn(3);

        consumer.consume(message, acknowledgment);

        verify(settlementTriggerService).createSettlementRequests(message);
        verify(acknowledgment).acknowledge();
    }

    @Test
    void shouldNotAcknowledgeMessageWhenSettlementFails() {
        EventOutcomeMessage message =
                new EventOutcomeMessage(1001L, "Real Madrid vs Barca", 10L);

        Acknowledgment acknowledgment = mock(Acknowledgment.class);

        when(settlementTriggerService.createSettlementRequests(message))
                .thenThrow(new IllegalStateException("DB error"));

        assertThatThrownBy(() -> consumer.consume(message, acknowledgment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("DB error");

        verify(settlementTriggerService).createSettlementRequests(message);
        verify(acknowledgment, never()).acknowledge();
    }
}