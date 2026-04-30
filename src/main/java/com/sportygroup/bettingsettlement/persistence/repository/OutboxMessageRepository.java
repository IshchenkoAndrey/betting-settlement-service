package com.sportygroup.bettingsettlement.persistence.repository;

import com.sportygroup.bettingsettlement.domain.OutboxEventType;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageEntity;
import com.sportygroup.bettingsettlement.persistence.entity.OutboxMessageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessageEntity, String> {

    //Production note: use SELECT FOR UPDATE SKIP LOCKED or equivalent mechanism
    //to avoid multiple consumers processing the same messages concurrently
    @Query("""
       select m
       from OutboxMessageEntity m
       where m.status = :status
         and (m.nextRetryAt is null or m.nextRetryAt <= :now)
       order by m.createdAt asc
       """)
    List<OutboxMessageEntity> findReadyToPublish(
            OutboxMessageStatus status,
            Instant now,
            Pageable pageable
    );

    boolean existsByEventTypeAndAggregateId(OutboxEventType eventType, String aggregateId);
}


