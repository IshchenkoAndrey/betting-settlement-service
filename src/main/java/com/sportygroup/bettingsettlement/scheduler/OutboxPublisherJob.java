package com.sportygroup.bettingsettlement.scheduler;

import com.sportygroup.bettingsettlement.application.OutboxPublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherJob {
    @Value("${app.outbox.batch-size:10}")
    private int batchSize;

    private final OutboxPublisherService outboxPublisherService;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:500}")
    public void publishPendingMessages() {
        int publishedCount = outboxPublisherService.publishPendingMessages(batchSize);

        if (publishedCount > 0) {
            log.info("OutboxPublisherJob: Published {} messages", publishedCount);
        }
    }
}
