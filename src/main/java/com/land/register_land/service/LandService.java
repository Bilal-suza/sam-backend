package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.dto.LandDTO;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.Land;
import com.land.register_land.model.LandHistory;
import com.land.register_land.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LandService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private LandRepository landRepository;

    @Autowired
    private LandHistoryRepository landHistoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<LandDTO> getAllLands() {
        return landRepository.findAll().stream()
                .map(LandDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<LandDTO> getLandById(Integer id) {
        return landRepository.findById(id).map(LandDTO::fromEntity);
    }

    public List<LandDTO> getLandsByOwnerId(Integer ownerId) {
        return landRepository.findByOwnerOwnerid(ownerId).stream()
                .map(LandDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public LandDTO createLand(LandDTO landDTO, Integer performedByUserId) {
        Staff registeredBy = staffRepository.findById(landDTO.getRegisteredById())
                .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + landDTO.getRegisteredById()));
        LandOwner owner = landOwnerRepository.findById(landDTO.getOwnerid())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + landDTO.getOwnerid()));
        Land land = landDTO.toEntity(registeredBy, owner);
        land.setRegisterdate(LocalDateTime.now());
        Land savedLand = landRepository.save(land);
        logAudit("land", savedLand.getLandid(), AuditLog.Action.insert, performedByUserId, null, savedLand);
        return LandDTO.fromEntity(savedLand);
    }

    public Optional<LandDTO> updateLand(Integer id, LandDTO landDTO, Integer performedByUserId) {
        Optional<Land> landOpt = landRepository.findById(id);
        if (landOpt.isPresent()) {
            Land land = landOpt.get();
            String oldData = toJson(land);
            Staff registeredBy = staffRepository.findById(landDTO.getRegisteredById())
                    .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + landDTO.getRegisteredById()));
            LandOwner owner = landOwnerRepository.findById(landDTO.getOwnerid())
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + landDTO.getOwnerid()));
            land.setLandnumber(landDTO.getLandnumber());
            land.setLanduse(landDTO.getLanduse());
            land.setRegisteredBy(registeredBy);
            land.setOwner(owner);
            Land updatedLand = landRepository.save(land);
            logAudit("land", id, AuditLog.Action.update, performedByUserId, oldData, updatedLand);
            return Optional.of(LandDTO.fromEntity(updatedLand));
        }
        return Optional.empty();
    }

    public boolean deleteLand(Integer id, Integer performedByUserId) {
        Optional<Land> landOpt = landRepository.findById(id);
        if (landOpt.isPresent()) {
            String oldData = toJson(landOpt.get());
            landRepository.deleteById(id);
            logAudit("land", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public Optional<LandDTO> getLandByLandnumber(String landnumber) {
        return Optional.ofNullable(landRepository.findByLandnumber(landnumber)).map(LandDTO::fromEntity);
    }

    public void transferLand(Integer landId, Integer newOwnerId, Integer registeredById, Integer performedByUserId) {
        Optional<Land> landOpt = landRepository.findById(landId);
        if (landOpt.isPresent()) {
            Land land = landOpt.get();
            String oldData = toJson(land);
            LandHistory history = new LandHistory();
            history.setLand(land);
            history.setOldOwner(land.getOwner());
            history.setNewOwner(landOwnerRepository.findById(newOwnerId)
                    .orElseThrow(() -> new IllegalArgumentException("New owner not found: " + newOwnerId)));
            history.setTransferDate(LocalDateTime.now());
            history.setRegisteredBy(staffRepository.findById(registeredById)
                    .orElseThrow(() -> new IllegalArgumentException("Staff not found: " + registeredById)));
            landHistoryRepository.save(history);
            land.setOwner(history.getNewOwner());
            Land updatedLand = landRepository.save(land);
            logAudit("land", landId, AuditLog.Action.update, performedByUserId, oldData, updatedLand);
            logAudit("land_history", history.getHistoryid(), AuditLog.Action.insert, performedByUserId, null, history);
        } else {
            throw new IllegalArgumentException("Land not found: " + landId);
        }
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