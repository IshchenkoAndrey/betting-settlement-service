package com.sportygroup.bettingsettlement.infrastructure.kafka;

import com.sportygroup.bettingsettlement.application.SettlementTriggerService;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventOutcomeConsumer {

    private final SettlementTriggerService settlementTriggerService;

    @KafkaListener(
            topics = "${app.kafka.topic.event-outcomes}",
            groupId = "${app.kafka.consumer.group-id}"
    )
    public void consume(EventOutcomeMessage message, Acknowledgment acknowledgment) {
        int createdRequestsCount = settlementTriggerService.createSettlementRequests(message);
        log.info("Created {} settlement requests for eventId: {}", createdRequestsCount, message.eventId());

        acknowledgment.acknowledge();
    }
}
