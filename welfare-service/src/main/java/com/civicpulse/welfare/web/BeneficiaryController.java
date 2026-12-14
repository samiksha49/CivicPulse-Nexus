package com.civicpulse.welfare.web;

import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.service.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/welfare/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {
    private final BeneficiaryService service;

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public Page<Beneficiary> search(@RequestParam Long schemeId,
        @RequestParam(required = false) BeneficiaryStatus status,
        @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.search(schemeId, status, pageable);
    }

    @PutMapping("/{id}/activate") @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    public Beneficiary activate(@PathVariable Long id, Authentication auth) {
        return service.changeStatus(id, BeneficiaryStatus.ACTIVE, auth.getName());
    }

    @PutMapping("/{id}/suspend") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER')")
    public Beneficiary suspend(@PathVariable Long id, Authentication auth) {
        return service.changeStatus(id, BeneficiaryStatus.SUSPENDED, auth.getName());
    }
}
