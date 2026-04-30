package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.api.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.domain.port.EventOutcomePublisher;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class EventOutcomeServiceTest {

    private final EventOutcomePublisher publisher = mock(EventOutcomePublisher.class);

    private final EventOutcomeService service =
            new EventOutcomeService(publisher);

    @Test
    void shouldMapRequestToMessageAndPublish() {
        EventOutcomeRequest request = new EventOutcomeRequest(
                1001L,
                "Real Madrid vs Barca",
                10L
        );

        service.publish(request);

        verify(publisher).publish(argThat(message ->
                message.eventId().equals(1001L)
                        && message.eventName().equals("Real Madrid vs Barca")
                        && message.eventWinnerId().equals(10L)
        ));
    }
}