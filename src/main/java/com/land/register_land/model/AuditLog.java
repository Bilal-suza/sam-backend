package com.land.register_land.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer auditid;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Column(name = "record_id", nullable = false)
    private Integer recordId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Action action;

    @ManyToOne
    @JoinColumn(name = "performed_by", nullable = false)
    private Users performedBy;

    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;

    @Column(columnDefinition = "TEXT")
    private String oldData;

    @Column(columnDefinition = "TEXT")
    private String newData;

    public enum Action {
        insert, update, delete
    }

    // Getters and Setters
    public Integer getAuditid() { return auditid; }
    public void setAuditid(Integer auditid) { this.auditid = auditid; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }
    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }
    public Users getPerformedBy() { return performedBy; }
    public void setPerformedBy(Users performedBy) { this.performedBy = performedBy; }
    public LocalDateTime getActionDate() { return actionDate; }
    public void setActionDate(LocalDateTime actionDate) { this.actionDate = actionDate; }
    public String getOldData() { return oldData; }
    public void setOldData(String oldData) { this.oldData = oldData; }
    public String getNewData() { return newData; }
    public void setNewData(String newData) { this.newData = newData; }
}