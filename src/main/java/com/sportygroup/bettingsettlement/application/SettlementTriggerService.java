package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.domain.AggregateType;
import com.sportygroup.bettingsettlement.domain.OutboxEventType;
import com.sportygroup.bettingsettlement.infrastructure.kafka.message.EventOutcomeMessage;
import com.sportygroup.bettingsettlement.infrastructure.rocketmq.message.BetSettlementMessage;
import com.sportygroup.bettingsettlement.persistence.entity.BetEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageStatus;
import com.sportygroup.bettingsettlement.persistence.repository.BetRepository;
import com.sportygroup.bettingsettlement.persistence.repository.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SettlementTriggerService {

    @Value("${app.outbox.destination-topic}")
    private String destination;

    private final BetRepository betRepository;
    private final OutboxMessageRepository outboxMessageRepository;
    private final JsonMapper jsonMapper;

    @Transactional
    public int createSettlementRequests(EventOutcomeMessage eventOutcomeMessage) {
        List<BetEntity> bets = betRepository.findByEventId(eventOutcomeMessage.eventId());

        int createdMessagesCount = 0;

        for (BetEntity bet : bets) {
            BetSettlementMessage message = new BetSettlementMessage(
                    bet.getBetId(),
                    bet.getUserId(),
                    bet.getEventId(),
                    bet.getEventMarketId(),
                    bet.getEventWinnerId(),
                    eventOutcomeMessage.eventWinnerId(),
                    bet.getBetAmount(),
                    bet.getEventWinnerId().equals(eventOutcomeMessage.eventWinnerId())
            );

            try {
                String aggregateId = String.valueOf(bet.getBetId());

                if (outboxMessageRepository.existsByEventTypeAndAggregateId(OutboxEventType.BET_SETTLEMENT_REQUESTED, aggregateId)) {
                    continue;
                }
                OutboxMessageEntity outboxMessage = OutboxMessageEntity.builder()
                        .eventType(OutboxEventType.BET_SETTLEMENT_REQUESTED)
                        .aggregateId(aggregateId)
                        .destination(destination)
                        .messageKey(String.valueOf(bet.getBetId()))
                        .status(OutboxMessageStatus.PENDING)
                        .aggregateType(AggregateType.BET)
                        .retryCount(0)
                        .payload(toJson(message))
                        .build();

                outboxMessageRepository.save(outboxMessage);
                createdMessagesCount++;

            } catch (Exception e) {
                throw new IllegalStateException("Failed to create outbox message for bet settlement", e);
            }
        }
        return createdMessagesCount;
    }

    private String toJson(BetSettlementMessage message) {
        try {
            return jsonMapper.writeValueAsString(message);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize BetSettlementMessage", e);
        }
    }
}
