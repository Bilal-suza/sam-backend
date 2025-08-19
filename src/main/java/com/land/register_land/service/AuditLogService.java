package com.land.register_land.service;

import com.land.register_land.dto.AuditLogDTO;
import com.land.register_land.model.AuditLog;
import com.land.register_land.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public List<AuditLogDTO> getAllAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(AuditLogDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<AuditLogDTO> getAuditLogById(Integer id) {
        return auditLogRepository.findById(id).map(AuditLogDTO::fromEntity);
    }

    public List<AuditLogDTO> getAuditLogsByTableAndRecord(String tableName, Integer recordId) {
        return auditLogRepository.findByTableNameAndRecordId(tableName, recordId).stream()
                .map(AuditLogDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<AuditLogDTO> getAuditLogsByUserId(Integer userId) {
        return auditLogRepository.findByPerformedByUserid(userId).stream()
                .map(AuditLogDTO::fromEntity)
                .collect(Collectors.toList());
    }
}