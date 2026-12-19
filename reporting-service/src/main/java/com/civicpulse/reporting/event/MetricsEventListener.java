
package com.civicpulse.reporting.event;

import com.civicpulse.reporting.service.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class MetricsEventListener {

    private final MetricsService metrics;
    private final JsonMapper json;

    public MetricsEventListener(MetricsService metrics, JsonMapper json) {
        this.metrics = metrics;
        this.json = json;
    }

    @KafkaListener(topics = "grievance-filed")
    public void onFiled(String id) {
        metrics.addEvent(
            "grievance-filed", id.trim(),
            MetricNames.FILED, BigDecimal.ONE
        );
    }

    @KafkaListener(topics = "grievance-escalated")
    public void onEscalated(String message) {
        String value = message.trim();

        // New format: grievanceId:escalationLevel
        // Old format: grievanceId
        String[] parts = value.split(":", 2);
        String eventId = parts.length == 2
            ? parts[0].trim() + ":" + parts[1].trim()
            : value;

        metrics.addEvent(
            "grievance-escalated",
            eventId,
            MetricNames.ESCALATED,
            BigDecimal.ONE
        );
    }

    // Format: grievanceId:department:withinSla:hours
    @KafkaListener(topics = "grievance-resolved")
    public void onResolved(String message) {
        String[] p = message.trim().split(":", 4);

        if (p.length != 4) {
            throw new IllegalArgumentException(
                "Invalid grievance-resolved event"
            );
        }

        metrics.recordResolution(
            p[0].trim(),
            p[1],
            Boolean.parseBoolean(p[2]),
            Long.parseLong(p[3])
        );
    }

    @KafkaListener(topics = "application-submitted")
    public void onApplication(String id) {
        metrics.addEvent(
            "application-submitted", id.trim(),
            MetricNames.APPLICATIONS, BigDecimal.ONE
        );
    }

    // Format: certificateNumber:fee
    @KafkaListener(topics = "certificate-issued")
    public void onCertificate(String message) {
        int i = message.lastIndexOf(':');

        if (i < 0) {
            throw new IllegalArgumentException(
                "Invalid certificate-issued event"
            );
        }

        String certificateNumber = message.substring(0, i).trim();
        BigDecimal fee = new BigDecimal(
            message.substring(i + 1).trim()
        );

        metrics.recordCertificate(certificateNumber, fee);
    }

    @KafkaListener(topics = "welfare.disbursement.paid")
    public void onWelfare(String message) {
        Map<?, ?> event = json.readValue(message, Map.class);

        Object amount = event.get("amount");
        Object reference = event.get("reference");

        if (amount == null || reference == null) {
            throw new IllegalArgumentException(
                "Invalid welfare disbursement event"
            );
        }

        metrics.addEvent(
            "welfare.disbursement.paid",
            reference.toString(),
            MetricNames.WELFARE,
            new BigDecimal(amount.toString())
        );
    }
}
