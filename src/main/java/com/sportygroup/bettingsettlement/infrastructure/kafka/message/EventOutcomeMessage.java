package com.sportygroup.bettingsettlement.infrastructure.kafka.message;

public record EventOutcomeMessage(Long eventId, String eventName, Long eventWinnerId) {
}
