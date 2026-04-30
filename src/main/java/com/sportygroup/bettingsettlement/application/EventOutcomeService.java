package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.api.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.domain.port.EventOutcomePublisher;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventOutcomeService {

    public final EventOutcomePublisher eventOutcomePublisher;

    public void publish(EventOutcomeRequest request) {
        var message  = new EventOutcomeMessage(request.eventId(),
                request.eventName(),
                request.eventWinnerId());

        eventOutcomePublisher.publish(message);
    }
}
