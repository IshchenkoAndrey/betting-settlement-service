package com.sportygroup.bettingsettlement.infrastructure.rocketmq;

import com.sportygroup.bettingsettlement.domain.port.BetSettlementMessagePublisher;
import com.sportygroup.bettingsettlement.infrastructure.rocketmq.message.BetSettlementMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LoggingSettlementMessagePublisher implements BetSettlementMessagePublisher {

    @Override
    public void publish(BetSettlementMessage message) {
        log.info("RocketMQ message published for betId: {}", message.betId());
    }

}
