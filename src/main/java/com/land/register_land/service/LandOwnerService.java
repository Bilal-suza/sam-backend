package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.LandOwner;
import com.land.register_land.repository.AuditLogRepository;
import com.land.register_land.repository.LandOwnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LandOwnerService {

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<LandOwner> getAllOwners() {
        return landOwnerRepository.findAll();
    }

    public Optional<LandOwner> getOwnerById(Integer id) {
        return landOwnerRepository.findById(id);
    }

    public LandOwner createOwner(LandOwner owner, Integer performedByUserId) {
        owner.setRegisterdate(LocalDateTime.now());
        LandOwner savedOwner = landOwnerRepository.save(owner);
        logAudit("land_owner", savedOwner.getOwnerid(), AuditLog.Action.insert, performedByUserId, null, savedOwner);
        return savedOwner;
    }

    public Optional<LandOwner> updateOwner(Integer id, LandOwner ownerDetails, Integer performedByUserId) {
        Optional<LandOwner> ownerOpt = landOwnerRepository.findById(id);
        if (ownerOpt.isPresent()) {
            LandOwner owner = ownerOpt.get();
            String oldData = toJson(owner);
            owner.setZanID(ownerDetails.getZanID());
            owner.setFullnames(ownerDetails.getFullnames());
            owner.setGender(ownerDetails.getGender());
            owner.setEmail(ownerDetails.getEmail());
            owner.setPhonenumber(ownerDetails.getPhonenumber());
            owner.setRegion(ownerDetails.getRegion());
            owner.setDistrict(ownerDetails.getDistrict());
            owner.setShehia(ownerDetails.getShehia());
            owner.setKinnames(ownerDetails.getKinnames());
            owner.setKinphonenumber(ownerDetails.getKinphonenumber());
            owner.setKinaddress(ownerDetails.getKinaddress());
            owner.setRegisteredBy(ownerDetails.getRegisteredBy());
            owner.setOwnertype(ownerDetails.getOwnertype());
            LandOwner updatedOwner = landOwnerRepository.save(owner);
            logAudit("land_owner", id, AuditLog.Action.update, performedByUserId, oldData, updatedOwner);
            return Optional.of(updatedOwner);
        }
        return Optional.empty();
    }

    public boolean deleteOwner(Integer id, Integer performedByUserId) {
        Optional<LandOwner> ownerOpt = landOwnerRepository.findById(id);
        if (ownerOpt.isPresent()) {
            String oldData = toJson(ownerOpt.get());
            landOwnerRepository.deleteById(id);
            logAudit("land_owner", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public Optional<LandOwner> getOwnerByZanID(String zanID) {
        return Optional.ofNullable(landOwnerRepository.findByZanID(zanID));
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