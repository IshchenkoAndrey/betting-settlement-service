package com.sportygroup.bettingsettlement.api;

import com.sportygroup.bettingsettlement.api.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.api.dto.EventOutcomeResponse;
import com.sportygroup.bettingsettlement.api.dto.EventOutcomeStatus;
import com.sportygroup.bettingsettlement.application.EventOutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeService eventOutcomeService;

    @PostMapping("/event-outcomes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EventOutcomeResponse recordEventOutcome(@RequestBody @Valid EventOutcomeRequest eventOutcomeRequest) {
        eventOutcomeService.publish(eventOutcomeRequest);
        return new EventOutcomeResponse(eventOutcomeRequest.eventId(), EventOutcomeStatus.PUBLISHED);
    }
}
