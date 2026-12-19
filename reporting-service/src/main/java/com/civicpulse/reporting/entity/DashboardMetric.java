package com.civicpulse.reporting.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name="dashboard_metrics", uniqueConstraints=@UniqueConstraint(columnNames={"metric_name","recorded_on"}))
public class DashboardMetric {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="metric_name",nullable=false) private String metricName;
    @Column(name="metric_value",nullable=false,precision=19,scale=2) private BigDecimal metricValue=BigDecimal.ZERO;
    @Column(name="recorded_on",nullable=false) private LocalDate recordedOn;
    protected DashboardMetric() {}
    public DashboardMetric(String metricName, LocalDate recordedOn) { this.metricName=metricName; this.recordedOn=recordedOn; }
    public void add(BigDecimal amount) { metricValue=metricValue.add(amount); }
    public UUID getId(){return id;} public String getMetricName(){return metricName;}
    public BigDecimal getMetricValue(){return metricValue;} public LocalDate getRecordedOn(){return recordedOn;}
}
