package com.land.register_land.service;

import com.land.register_land.dto.LandHistoryDTO;
import com.land.register_land.model.LandHistory;
import com.land.register_land.repository.LandHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LandHistoryService {

    @Autowired
    private LandHistoryRepository landHistoryRepository;

    public List<LandHistoryDTO> getAllLandHistory() {
        return landHistoryRepository.findAll().stream()
                .map(LandHistoryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<LandHistoryDTO> getLandHistoryById(Integer id) {
        return landHistoryRepository.findById(id).map(LandHistoryDTO::fromEntity);
    }

    public List<LandHistoryDTO> getLandHistoryByLandId(Integer landId) {
        return landHistoryRepository.findByLandLandid(landId).stream()
                .map(LandHistoryDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LandHistoryDTO> getLandHistoryByOwnerId(Integer ownerId) {
        return landHistoryRepository.findByOldOwnerOwneridOrNewOwnerOwnerid(ownerId, ownerId).stream()
                .map(LandHistoryDTO::fromEntity)
                .collect(Collectors.toList());
    }
}