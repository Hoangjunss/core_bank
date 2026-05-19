package com.core.accountservice.infrastructure.persistence.repository;

import com.core.accountservice.infrastructure.persistence.entity.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxJpaRepository extends JpaRepository<OutboxMessage, Long> {
    List<OutboxMessage> findTop100ByStatusOrderByCreatedAtAsc(String status);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE OutboxMessage o SET o.status = :newStatus WHERE o.id = :id AND o.status = :oldStatus")
    int updateStatus(Long id, String oldStatus, String newStatus);
}
