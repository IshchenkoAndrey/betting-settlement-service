package com.sportygroup.bettingsettlement.domain.port;

import com.sportygroup.bettingsettlement.infrastructure.rocketmq.message.BetSettlementMessage;

public interface BetSettlementMessagePublisher {
    void publish(BetSettlementMessage betSettlementMessage);
}
