package com.land.register_land.controller;

import com.land.register_land.dto.AuditLogDTO;
import com.land.register_land.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {
    @Autowired
    private AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<AuditLogDTO> getAllAuditLogs() {
        return auditLogService.getAllAuditLogs();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<AuditLogDTO> getAuditLogById(@PathVariable Integer id) {
        Optional<AuditLogDTO> auditLog = auditLogService.getAuditLogById(id);
        return auditLog.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/table/{tableName}/record/{recordId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<AuditLogDTO> getAuditLogsByTableAndRecord(@PathVariable String tableName, @PathVariable Integer recordId) {
        return auditLogService.getAuditLogsByTableAndRecord(tableName, recordId);
    }

    @GetMapping("/user/{userid}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('STAFF') and #userid == authentication.principal.userid)")
    public List<AuditLogDTO> getAuditLogsByUser(@PathVariable Integer userid, Authentication authentication) {
        return auditLogService.getAuditLogsByUserId(userid);
    }
}