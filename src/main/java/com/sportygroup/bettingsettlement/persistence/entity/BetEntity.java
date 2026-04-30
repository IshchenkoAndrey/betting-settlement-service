package com.sportygroup.bettingsettlement.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "bets",
        indexes = {
                @Index(name = "idx_bets_event_id", columnList = "eventId")
        })
@Entity
public class BetEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long betId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private Long eventMarketId;

    @Column(nullable = false)
    private Long eventWinnerId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal betAmount;

}
