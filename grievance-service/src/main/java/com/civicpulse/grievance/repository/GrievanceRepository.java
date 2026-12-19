package com.civicpulse.grievance.repository;
import com.civicpulse.grievance.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;
public interface GrievanceRepository extends JpaRepository<Grievance,Long> {
 List<Grievance> findAllByOrderByCreatedAtDesc();
 List<Grievance> findByStatusOrderByCreatedAtDesc(GrievanceStatus status);
 List<Grievance> findByStatusInAndSlaDueAtBefore(List<GrievanceStatus> statuses,LocalDateTime now);
 long countByStatus(GrievanceStatus status);
 long countByCreatedAtAfter(LocalDateTime time);
 long countByStatusIn(List<GrievanceStatus> statuses);
 long countByStatusInAndSlaBreachedTrue(List<GrievanceStatus> statuses);
}
