package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.Staff;
import com.land.register_land.repository.AuditLogRepository;
import com.land.register_land.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class StaffService {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public Optional<Staff> getStaffById(Integer id) {
        return staffRepository.findById(id);
    }

    public Staff createStaff(Staff staff, Integer performedByUserId) {
        Staff savedStaff = staffRepository.save(staff);
        logAudit("staff", savedStaff.getStaffid(), AuditLog.Action.insert, performedByUserId, null, savedStaff);
        return savedStaff;
    }

    public Optional<Staff> updateStaff(Integer id, Staff staffDetails, Integer performedByUserId) {
        Optional<Staff> staffOpt = staffRepository.findById(id);
        if (staffOpt.isPresent()) {
            Staff staff = staffOpt.get();
            String oldData = toJson(staff);
            staff.setEmployeeId(staffDetails.getEmployeeId());
            staff.setFullnames(staffDetails.getFullnames());
            staff.setEmail(staffDetails.getEmail());
            staff.setPhonenumber(staffDetails.getPhonenumber());
            staff.setGender(staffDetails.getGender());
            staff.setDepartment(staffDetails.getDepartment());
            staff.setUser(staffDetails.getUser());
            Staff updatedStaff = staffRepository.save(staff);
            logAudit("staff", id, AuditLog.Action.update, performedByUserId, oldData, updatedStaff);
            return Optional.of(updatedStaff);
        }
        return Optional.empty();
    }

    public boolean deleteStaff(Integer id, Integer performedByUserId) {
        Optional<Staff> staffOpt = staffRepository.findById(id);
        if (staffOpt.isPresent()) {
            String oldData = toJson(staffOpt.get());
            staffRepository.deleteById(id);
            logAudit("staff", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public Optional<Staff> getStaffByEmployeeId(String employeeId) {
        return Optional.ofNullable(staffRepository.findByEmployeeId(employeeId));
    }

    private void logAudit(String tableName, Integer recordId, AuditLog.Action action, Integer performedByUserId, String oldData, Object newData) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTableName(tableName);
        auditLog.setRecordId(recordId);
        auditLog.setAction(action);
        auditLog.setPerformedBy(usersRepository.findById(performedByUserId)
                .orElseThrow(() -> new AccessDeniedException("Invalid user ID: " + performedByUserId)));
        auditLog.setActionDate(LocalDateTime.now());
        auditLog.setOldData(oldData);
        auditLog.setNewData(newData != null ? toJson(newData) : null);
        auditLogRepository.save(auditLog);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}