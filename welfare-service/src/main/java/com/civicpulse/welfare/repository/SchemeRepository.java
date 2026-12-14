package com.civicpulse.welfare.repository;

import com.civicpulse.welfare.domain.WelfareScheme;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchemeRepository extends JpaRepository<WelfareScheme, Long> {
    boolean existsByCode(String code);
    List<WelfareScheme> findByDepartment(String department);
}
