package com.civicpulse.reporting.repository;
import com.civicpulse.reporting.entity.DashboardMetric;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
public interface DashboardMetricRepository extends JpaRepository<DashboardMetric,UUID> {
    Optional<DashboardMetric> findByMetricNameAndRecordedOn(String name,LocalDate day);
    List<DashboardMetric> findByRecordedOn(LocalDate day);
    List<DashboardMetric> findByRecordedOnBetween(LocalDate from,LocalDate to);
    @Query("select sum(m.metricValue) from DashboardMetric m where m.metricName=:name")
    BigDecimal sumByName(@Param("name") String name);
}
