package com.sportygroup.bettingsettlement.application;

import com.sportygroup.bettingsettlement.domain.port.BetSettlementMessagePublisher;
import com.sportygroup.bettingsettlement.infrastructure.rocketmq.message.BetSettlementMessage;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageStatus;
import com.sportygroup.bettingsettlement.persistence.repository.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherService {

    private final OutboxMessageRepository outboxMessageRepository;
    private final BetSettlementMessagePublisher betSettlementMessagePublisher;
    private final JsonMapper jsonMapper;

    @Transactional
    public int publishPendingMessages(int batchSize) {
        List<OutboxMessageEntity> pendingMessages =
                outboxMessageRepository.findReadyToPublish(
                        OutboxMessageStatus.PENDING,
                        Instant.now(),
                        PageRequest.of(0, batchSize)
                );

        int published = 0;

        for (OutboxMessageEntity entity : pendingMessages) {
            try {
                BetSettlementMessage message = jsonMapper.readValue(entity.getPayload(), BetSettlementMessage.class);
                betSettlementMessagePublisher.publish(message);
                entity.setStatus(OutboxMessageStatus.SENT);
                entity.setSentAt(Instant.now());
                outboxMessageRepository.save(entity);
                published++;
            } catch (Exception e) {
                int nextRetryCount = entity.getRetryCount() + 1;
                entity.setRetryCount(nextRetryCount);
                entity.setLastError(e.getMessage());

                if (nextRetryCount >= 3) {
                    entity.setStatus(OutboxMessageStatus.FAILED);
                } else {
                    entity.setStatus(OutboxMessageStatus.PENDING);
                    entity.setNextRetryAt(Instant.now().plusSeconds(nextRetryCount * 10L));
                }

                outboxMessageRepository.save(entity);
                log.error("Failed to publish outbox message with id {}: {}", entity.getId(), e.getMessage());
            }
        }

        return published;
    }
}
