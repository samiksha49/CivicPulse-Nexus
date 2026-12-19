
package com.civicpulse.reporting.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.civicpulse.reporting.entity.DashboardMetric;
import com.civicpulse.reporting.entity.DepartmentStat;
import com.civicpulse.reporting.entity.ProcessedEvent;
import com.civicpulse.reporting.repository.DashboardMetricRepository;
import com.civicpulse.reporting.repository.DepartmentStatRepository;
import com.civicpulse.reporting.repository.ProcessedEventRepository;

@Service
public class MetricsService {

    private final DashboardMetricRepository metrics;
    private final DepartmentStatRepository departments;
    private final ProcessedEventRepository processedEvents;

    public MetricsService(
            DashboardMetricRepository metrics,
            DepartmentStatRepository departments,
            ProcessedEventRepository processedEvents) {
        this.metrics = metrics;
        this.departments = departments;
        this.processedEvents = processedEvents;
    }

    private boolean markProcessed(String topic, String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID is required");
        }

        if (processedEvents.existsByEventTopicAndEventId(topic, eventId)) {
            return false;
        }

        // A concurrent duplicate may cause a unique-constraint exception.
        // Let the transaction roll back; Kafka can retry it safely.
        processedEvents.saveAndFlush(
            new ProcessedEvent(topic, eventId)
        );

        return true;
    }

    private void addMetric(String name, BigDecimal amount) {
        LocalDate today = LocalDate.now();

        DashboardMetric row = metrics
            .findByMetricNameAndRecordedOn(name, today)
            .orElseGet(() -> new DashboardMetric(name, today));

        row.add(amount);
        metrics.save(row);
    }

    @Transactional
    public void add(String name, BigDecimal amount) {
        addMetric(name, amount);
    }

    @Transactional
    public void addEvent(
            String topic,
            String eventId,
            String metricName,
            BigDecimal amount) {

        if (!markProcessed(topic, eventId)) {
            return;
        }

        addMetric(metricName, amount);
    }

    @Transactional
    public void recordResolution(
            String eventId,
            String department,
            boolean withinSla,
            long hours) {

        if (!markProcessed("grievance-resolved", eventId)) {
            return;
        }

        addMetric(MetricNames.RESOLVED, BigDecimal.ONE);

        String safe = (department == null || department.isBlank())
            ? "Unassigned"
            : department.trim();

        DepartmentStat stat = departments.findById(safe)
            .orElseGet(() -> new DepartmentStat(safe));

        stat.addResolution(withinSla, hours);
        departments.save(stat);
    }

    @Transactional
    public void recordCertificate(String eventId, BigDecimal fee) {
        if (!markProcessed("certificate-issued", eventId)) {
            return;
        }

        addMetric(MetricNames.CERTIFICATES, BigDecimal.ONE);
        addMetric(MetricNames.REVENUE, fee);
    }
}
