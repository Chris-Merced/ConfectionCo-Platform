package com.chrismerced.projects.confectionco.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chrismerced.projects.confectionco.dtos.AuditLogDTO;
import com.chrismerced.projects.confectionco.services.AuditLogService;

@RestController
@RequestMapping("api/admin/audit-log")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLogDTO>> getRecent(@RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(auditLogService.getRecent(limit));
    }
}
