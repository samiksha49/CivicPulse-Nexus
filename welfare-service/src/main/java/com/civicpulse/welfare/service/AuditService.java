package com.civicpulse.welfare.service;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final JdbcClient jdbc;

    public AuditService(JdbcClient jdbc) { this.jdbc = jdbc; }

    // Audit rows are append-only: this service exposes INSERT and no update/delete operation.
    public void log(String actor, String action, String entity, Object entityId, String details) {
        jdbc.sql("INSERT INTO audit_log(actor, action, entity, entity_id, details) VALUES (:actor, :action, :entity, :entityId, :details)")
            .param("actor", actor)
            .param("action", action)
            .param("entity", entity)
            .param("entityId", String.valueOf(entityId))
            .param("details", details)
            .update();
    }
}
