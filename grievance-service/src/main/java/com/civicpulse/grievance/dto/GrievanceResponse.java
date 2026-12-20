
package com.civicpulse.grievance.dto;

import com.civicpulse.grievance.entity.*;
import java.time.*;

public record GrievanceResponse(
    Long id,
    String grievanceNumber,
    Long citizenId,
    String citizenCode,
    String citizenName,
    Integer wardNumber,
    String category,
    String severity,
    String title,
    String description,
    String location,
    String departmentName,
    String assignedOfficer,
    String status,
    int escalationLevel,
    int slaHours,
    LocalDateTime slaDueAt,
    boolean slaBreached,
    String slaStatus,
    double hoursRemaining,
    String resolutionNotes,
    LocalDateTime createdAt
) {
    public static GrievanceResponse from(Grievance g) {

        LocalDateTime now = LocalDateTime.now();

        boolean completed =
            g.getStatus() == GrievanceStatus.RESOLVED ||
            g.getStatus() == GrievanceStatus.CLOSED;

        double hoursRemaining = 0;

        if (g.getSlaDueAt() != null) {
            if (completed) {
                hoursRemaining = g.getResolvedAt() != null
                    ? Duration.between(
                        g.getResolvedAt(),
                        g.getSlaDueAt()
                    ).toMinutes() / 60.0
                    : 0;
            } else {
                hoursRemaining = Duration.between(
                    now,
                    g.getSlaDueAt()
                ).toMinutes() / 60.0;
            }
        }

        String slaStatus;

        if (completed) {
            slaStatus = g.isSlaBreached()
                ? "BREACHED"
                : "WITHIN_SLA";
        } else if (g.isSlaBreached() || hoursRemaining < 0) {
            slaStatus = "BREACHED";
        } else if (hoursRemaining < 6) {
            slaStatus = "DUE_SOON";
        } else {
            slaStatus = "WITHIN_SLA";
        }

        return new GrievanceResponse(
            g.getId(),
            g.getGrievanceNumber(),
            g.getCitizenId(),
            g.getCitizenCode(),
            g.getCitizenName(),
            g.getWardNumber(),
            g.getCategory().name(),
            g.getSeverity().name(),
            g.getTitle(),
            g.getDescription(),
            g.getLocation(),
            g.getDepartmentName(),
            g.getAssignedOfficer(),
            g.getStatus().name(),
            g.getEscalationLevel(),
            g.getSlaHours(),
            g.getSlaDueAt(),
            g.isSlaBreached(),
            slaStatus,
            Math.round(hoursRemaining * 10.0) / 10.0,
            g.getResolutionNotes(),
            g.getCreatedAt()
        );
    }
}
