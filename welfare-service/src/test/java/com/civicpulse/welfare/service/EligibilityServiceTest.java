package com.civicpulse.welfare.service;

import static org.junit.jupiter.api.Assertions.*;
import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.dto.CitizenDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EligibilityServiceTest {
    private final EligibilityService service = new EligibilityService();
    private WelfareScheme scheme() {
        WelfareScheme s = new WelfareScheme();
        s.setStatus(SchemeStatus.ACTIVE); s.setMinAge(18); s.setMaxAge(70);
        s.setMaxAnnualIncome(new BigDecimal("15000"));
        s.setStartDate(LocalDate.of(2026, 4, 1)); s.setEndDate(LocalDate.of(2027, 3, 31));
        return s;
    }
    @Test void eligibleCitizenPasses() {
        var citizen = new CitizenDto(1L, "Ramesh Kumar", LocalDate.of(1985, 5, 10), 12);
        var result = service.check(scheme(), citizen, new BigDecimal("12000"), LocalDate.of(2026, 11, 10));
        assertTrue(result.eligible()); assertTrue(result.reasons().isEmpty());
    }
    @Test void tooYoungIsRejected() {
        var citizen = new CitizenDto(2L, "Young", LocalDate.of(2015, 1, 1), 3);
        var result = service.check(scheme(), citizen, new BigDecimal("10000"), LocalDate.of(2026, 11, 10));
        assertFalse(result.eligible()); assertTrue(result.reasons().stream().anyMatch(x -> x.startsWith("Age ")));
    }
    @Test void tooOldIsRejected() {
        var citizen = new CitizenDto(3L, "Old", LocalDate.of(1940, 1, 1), 3);
        var result = service.check(scheme(), citizen, new BigDecimal("10000"), LocalDate.of(2026, 11, 10));
        assertFalse(result.eligible()); assertTrue(result.reasons().stream().anyMatch(x -> x.startsWith("Age ")));
    }
    @Test void tooRichIsRejected() {
        var citizen = new CitizenDto(4L, "Rich", LocalDate.of(1985, 1, 1), 3);
        var result = service.check(scheme(), citizen, new BigDecimal("20000"), LocalDate.of(2026, 11, 10));
        assertFalse(result.eligible()); assertTrue(result.reasons().stream().anyMatch(x -> x.startsWith("Income ")));
    }
}
