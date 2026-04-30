package com.sportygroup.bettingsettlement.persistence.repository;

import com.sportygroup.bettingsettlement.persistence.entity.BetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<BetEntity, Long> {
    List<BetEntity> findByEventId(Long eventId);
}
