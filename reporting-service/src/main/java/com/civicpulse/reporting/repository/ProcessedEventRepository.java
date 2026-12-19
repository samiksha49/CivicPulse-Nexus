
package com.civicpulse.reporting.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.civicpulse.reporting.entity.ProcessedEvent;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, UUID> {

    boolean existsByEventTopicAndEventId(
        String eventTopic,
        String eventId
    );
}
