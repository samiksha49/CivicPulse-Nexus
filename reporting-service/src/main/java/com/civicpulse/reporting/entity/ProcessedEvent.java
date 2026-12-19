
package com.civicpulse.reporting.entity;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
@Entity
@Table(
    name = "processed_events",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"event_topic", "event_id"}
    )
)
public class ProcessedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private java.util.UUID id;

    @Column(name = "event_topic", nullable = false)
    private String eventTopic;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    protected ProcessedEvent() {}

    public ProcessedEvent(String eventTopic, String eventId) {
        this.eventTopic = eventTopic;
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }
}
