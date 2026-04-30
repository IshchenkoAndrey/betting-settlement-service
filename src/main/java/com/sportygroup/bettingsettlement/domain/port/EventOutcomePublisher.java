package com.sportygroup.bettingsettlement.domain.port;

import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;

public interface EventOutcomePublisher {
    void publish(EventOutcomeMessage eventOutcomeMessage);
}
