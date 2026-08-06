package com.airbnbclone.controller;

import com.airbnbclone.dto.PropertyHistoryResponse;
import com.airbnbclone.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @PreAuthorize("hasAnyRole('ADMIN','HOST')")
    @GetMapping("/{propertyId}")
    public List<PropertyHistoryResponse> getPropertyHistory(@PathVariable Long propertyId){
        return auditService.getPropertyHistory(propertyId);
    }
}
