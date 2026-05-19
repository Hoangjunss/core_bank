package com.core.userservice.infrastructure.persistence.repository;

import com.core.userservice.infrastructure.persistence.entity.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxJpaRepository extends JpaRepository<OutboxMessage, Long> {
    List<OutboxMessage> findTop100ByStatusOrderByCreatedAtAsc(String status);
}
