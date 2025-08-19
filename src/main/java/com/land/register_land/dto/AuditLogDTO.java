package com.land.register_land.dto;

import com.land.register_land.model.AuditLog;
import com.land.register_land.model.Users;

import java.time.LocalDateTime;

public class AuditLogDTO {
    private Integer auditid;
    private String tableName;
    private Integer recordId;
    private AuditLog.Action action;
    private Integer performedByUserId;
    private LocalDateTime actionDate;
    private String oldData;
    private String newData;

    public AuditLogDTO() {
    }

    public Integer getAuditid() { return auditid; }
    public void setAuditid(Integer auditid) { this.auditid = auditid; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }
    public AuditLog.Action getAction() { return action; }
    public void setAction(AuditLog.Action action) { this.action = action; }
    public Integer getPerformedByUserId() { return performedByUserId; }
    public void setPerformedByUserId(Integer performedByUserId) { this.performedByUserId = performedByUserId; }
    public LocalDateTime getActionDate() { return actionDate; }
    public void setActionDate(LocalDateTime actionDate) { this.actionDate = actionDate; }
    public String getOldData() { return oldData; }
    public void setOldData(String oldData) { this.oldData = oldData; }
    public String getNewData() { return newData; }
    public void setNewData(String newData) { this.newData = newData; }

    public static AuditLogDTO fromEntity(AuditLog auditLog) {
        AuditLogDTO dto = new AuditLogDTO();
        dto.setAuditid(auditLog.getAuditid());
        dto.setTableName(auditLog.getTableName());
        dto.setRecordId(auditLog.getRecordId());
        dto.setAction(auditLog.getAction());
        dto.setPerformedByUserId(auditLog.getPerformedBy().getUserid());
        dto.setActionDate(auditLog.getActionDate());
        dto.setOldData(auditLog.getOldData());
        dto.setNewData(auditLog.getNewData());
        return dto;
    }
}