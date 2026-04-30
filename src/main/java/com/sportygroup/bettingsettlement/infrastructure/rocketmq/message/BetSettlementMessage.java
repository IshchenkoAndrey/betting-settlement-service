package com.sportygroup.bettingsettlement.infrastructure.rocketmq.message;

import java.math.BigDecimal;

public record BetSettlementMessage(
        Long betId,
        Long userId,
        Long eventId,
        Long eventMarketId,
        Long eventWinnerId,
        Long actualWinnerId,
        BigDecimal betAmount,
        boolean isWinningBet
) {
}
