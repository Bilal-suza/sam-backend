package com.land.register_land.repository;

import com.land.register_land.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {
    List<AuditLog> findByTableNameAndRecordId(String tableName, Integer recordId);
    List<AuditLog> findByPerformedByUserid(Integer userid);
}