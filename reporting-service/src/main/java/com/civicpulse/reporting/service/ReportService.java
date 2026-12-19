
package com.civicpulse.reporting.service;

import com.civicpulse.reporting.dto.*;
import com.civicpulse.reporting.entity.*;
import com.civicpulse.reporting.repository.*;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

    private final DashboardMetricRepository metrics;
    private final DepartmentStatRepository departments;
    private final FeedbackRepository feedback;
    private final JdbcTemplate jdbc;

    public ReportService(
            DashboardMetricRepository m,
            DepartmentStatRepository d,
            FeedbackRepository f,
            JdbcTemplate jdbc) {
        this.metrics = m;
        this.departments = d;
        this.feedback = f;
        this.jdbc = jdbc;
    }

    private static final String RESOLVED_SQL =
        "status IN ('RESOLVED', 'CLOSED')";

    public KpiSummary summary() {

        long filed = jdbc.queryForObject(
            "SELECT COUNT(*) FROM grievances", Long.class);

        long resolved = jdbc.queryForObject(
            "SELECT COUNT(*) FROM grievances WHERE " + RESOLVED_SQL,
            Long.class);

        long escalated = jdbc.queryForObject(
            "SELECT COUNT(*) FROM grievances WHERE escalation_level > 0",
            Long.class);

        long within = jdbc.queryForObject(
            "SELECT COUNT(*) FROM grievances WHERE "
            + RESOLVED_SQL + " AND sla_breached = false",
            Long.class);

        Double avgRating = feedback.averageRating();

        BigDecimal satisfaction = avgRating == null
            ? BigDecimal.ZERO
            : BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP);

        BigDecimal averageHours = jdbc.queryForObject(
            "SELECT COALESCE(AVG(EXTRACT(EPOCH FROM "
            + "(resolved_at - created_at))/3600), 0) "
            + "FROM grievances WHERE " + RESOLVED_SQL
            + " AND resolved_at IS NOT NULL",
            (rs, row) -> BigDecimal.valueOf(rs.getDouble(1))
                .setScale(1, RoundingMode.HALF_UP));

        return new KpiSummary(
            satisfaction,
            KpiCalculator.percent(within, resolved),
            total(MetricNames.REVENUE),
            total(MetricNames.WELFARE),
            filed,
            resolved,
            escalated,
            KpiCalculator.percent(resolved, filed),
            averageHours,
            total(MetricNames.APPLICATIONS).longValue(),
            total(MetricNames.CERTIFICATES).longValue()
        );
    }

    public List<DepartmentPerformance> departments() {

        String sql =
            "SELECT department_name, "
            + "COUNT(*) FILTER (WHERE " + RESOLVED_SQL + ") AS resolved, "
            + "COUNT(*) FILTER (WHERE " + RESOLVED_SQL
            + " AND sla_breached = false) AS within_sla, "
            + "COALESCE(AVG(EXTRACT(EPOCH FROM "
            + "(resolved_at - created_at))/3600) "
            + "FILTER (WHERE " + RESOLVED_SQL
            + " AND resolved_at IS NOT NULL), 0) AS average_hours "
            + "FROM grievances "
            + "WHERE department_name IS NOT NULL "
            + "GROUP BY department_name "
            + "ORDER BY department_name";

        return jdbc.query(sql, (rs, row) -> {

            long resolved = rs.getLong("resolved");
            long withinSla = rs.getLong("within_sla");

            return new DepartmentPerformance(
                rs.getString("department_name"),
                resolved,
                KpiCalculator.percent(withinSla, resolved),
                BigDecimal.valueOf(rs.getDouble("average_hours"))
                    .setScale(1, RoundingMode.HALF_UP)
            );
        });
    }

    public List<DailyPoint> trend(int days) {

        if (days < 1 || days > 90) {
            throw new IllegalArgumentException("days must be 1 to 90");
        }

        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(days - 1L);

        String sql =
            "SELECT DATE(created_at) AS report_day, COUNT(*) AS filed "
            + "FROM grievances WHERE created_at >= ? "
            + "AND created_at < ? GROUP BY DATE(created_at)";

        Map<LocalDate, Long> filed = new HashMap<>();

        jdbc.query(sql, rs -> {
            filed.put(
                rs.getDate("report_day").toLocalDate(),
                rs.getLong("filed")
            );
        }, Date.valueOf(start), Date.valueOf(today.plusDays(1)));

        String resolvedSql =
            "SELECT DATE(resolved_at) AS report_day, COUNT(*) AS resolved "
            + "FROM grievances WHERE " + RESOLVED_SQL
            + " AND resolved_at >= ? AND resolved_at < ? "
            + "GROUP BY DATE(resolved_at)";

        Map<LocalDate, Long> resolved = new HashMap<>();

        jdbc.query(resolvedSql, rs -> {
            resolved.put(
                rs.getDate("report_day").toLocalDate(),
                rs.getLong("resolved")
            );
        }, Date.valueOf(start), Date.valueOf(today.plusDays(1)));

        return start.datesUntil(today.plusDays(1))
            .map(day -> new DailyPoint(
                day,
                filed.getOrDefault(day, 0L),
                resolved.getOrDefault(day, 0L)
            ))
            .toList();
    }

    public List<DashboardMetric> today() {
        return metrics.findByRecordedOn(LocalDate.now());
    }

    public Feedback addFeedback(FeedbackRequest request) {
        return feedback.save(
            new Feedback(
                request.citizenId(),
                request.rating(),
                request.remarks()
            )
        );
    }

    public String exportCsv() {

        StringBuilder csv =
            new StringBuilder("Department,Resolved,SLA %,Average hours\n");

        for (DepartmentPerformance d : departments()) {
            csv.append(csv(d.department())).append(',')
                .append(d.resolved()).append(',')
                .append(d.slaPercent()).append(',')
                .append(d.averageHours()).append('\n');
        }

        return csv.toString();
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private BigDecimal total(String name) {
        BigDecimal sum = metrics.sumByName(name);
        return sum == null ? BigDecimal.ZERO : sum;
    }
}
