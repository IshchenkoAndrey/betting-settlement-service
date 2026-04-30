package com.sportygroup.bettingsettlement.infrastructure.kafka;

import com.sportygroup.bettingsettlement.domain.port.EventOutcomePublisher;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventOutcomeProducer implements EventOutcomePublisher {

    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;

    @Value("${app.kafka.topic.event-outcomes}")
    private String eventOutcomesTopic;

    @Override
    public void publish(EventOutcomeMessage eventOutcomeMessage) {
        kafkaTemplate.send(eventOutcomesTopic,
                eventOutcomeMessage.eventId().toString(),
                eventOutcomeMessage
        ).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish event outcome for eventId: {}", eventOutcomeMessage.eventId(), ex);
            } else {
                log.info("Successfully published event outcome for eventId: {}", eventOutcomeMessage.eventId());
            }
        });
    }
}
