package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.LandLocation;
import com.land.register_land.repository.AuditLogRepository;
import com.land.register_land.repository.LandLocationRepository;
import org.geolatte.geom.G2D;
import org.geolatte.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LandLocationService {

    @Autowired
    private LandLocationRepository landLocationRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<LandLocation> getAllLocations() {
        return landLocationRepository.findAll();
    }

    public Optional<LandLocation> getLocationById(Integer id) {
        return landLocationRepository.findById(id);
    }

    public Optional<LandLocation> getLocationByLandId(Integer landId) {
        return Optional.ofNullable(landLocationRepository.findByLandLandid(landId));
    }

    public LandLocation createLocation(LandLocation location, Double longitude, Double latitude, Integer performedByUserId) {
        location.setCoordinates(longitude, latitude); // Set GIS coordinates
        LandLocation savedLocation = landLocationRepository.save(location);
        logAudit("land_location", savedLocation.getLocationid(), AuditLog.Action.insert, performedByUserId, null, savedLocation);
        return savedLocation;
    }

    public Optional<LandLocation> updateLocation(Integer id, LandLocation locationDetails, Double longitude, Double latitude, Integer performedByUserId) {
        Optional<LandLocation> locationOpt = landLocationRepository.findById(id);
        if (locationOpt.isPresent()) {
            LandLocation location = locationOpt.get();
            String oldData = toJson(location);
            location.setLand(locationDetails.getLand());
            location.setSize(locationDetails.getSize());
            location.setRegion(locationDetails.getRegion());
            location.setDistrict(locationDetails.getDistrict());
            location.setShehia(locationDetails.getShehia());
            location.setPlotNumber(locationDetails.getPlotNumber());
            location.setCoordinates(longitude, latitude);
            LandLocation updatedLocation = landLocationRepository.save(location);
            logAudit("land_location", id, AuditLog.Action.update, performedByUserId, oldData, updatedLocation);
            return Optional.of(updatedLocation);
        }
        return Optional.empty();
    }

    public boolean deleteLocation(Integer id, Integer performedByUserId) {
        Optional<LandLocation> locationOpt = landLocationRepository.findById(id);
        if (locationOpt.isPresent()) {
            String oldData = toJson(locationOpt.get());
            landLocationRepository.deleteById(id);
            logAudit("land_location", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public List<LandLocation> getLocationsWithinRadius(Double longitude, Double latitude, Double radius) {
        return landLocationRepository.findWithinRadius(longitude, latitude, radius);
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