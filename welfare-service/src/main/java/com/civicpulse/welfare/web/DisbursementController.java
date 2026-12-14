package com.civicpulse.welfare.web;

import com.civicpulse.welfare.domain.Disbursement;
import com.civicpulse.welfare.dto.*;
import com.civicpulse.welfare.service.DisbursementService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/welfare/disbursements")
@RequiredArgsConstructor
public class DisbursementController {
    private final DisbursementService service;

    @PostMapping("/compliance") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public ComplianceResult compliance(@Valid @RequestBody DisbursementRequest request) { return service.check(request); }

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','OFFICER')") @ResponseStatus(HttpStatus.CREATED)
    public Disbursement create(@Valid @RequestBody DisbursementRequest request, Authentication auth) {
        return service.create(request, auth.getName());
    }

    @PutMapping("/{id}/approve") @PreAuthorize("hasRole('COMMISSIONER')")
    public Disbursement approve(@PathVariable Long id, Authentication auth) { return service.approve(id, auth.getName()); }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<Disbursement> list(@RequestParam Long schemeId) { return service.list(schemeId); }
}
