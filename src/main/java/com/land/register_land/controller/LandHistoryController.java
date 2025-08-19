package com.land.register_land.controller;

import com.land.register_land.dto.LandHistoryDTO;
import com.land.register_land.service.LandHistoryService;
import com.land.register_land.service.LandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/land-history")
public class LandHistoryController {
    @Autowired
    private LandHistoryService landHistoryService;

    @Autowired
    private LandService landService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<LandHistoryDTO> getAllLandHistory() {
        return landHistoryService.getAllLandHistory();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landHistoryService.getLandHistoryById(#id).get().landid == @landService.getLandById(@landHistoryService.getLandHistoryById(#id).get().landid).get().ownerid == authentication.principal.ownerid)")
    public ResponseEntity<LandHistoryDTO> getLandHistoryById(@PathVariable Integer id) {
        Optional<LandHistoryDTO> history = landHistoryService.getLandHistoryById(id);
        return history.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/land/{landid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landService.getLandById(#landid).get().ownerid == authentication.principal.ownerid)")
    public List<LandHistoryDTO> getLandHistoryByLandId(@PathVariable Integer landid) {
        return landHistoryService.getLandHistoryByLandId(landid);
    }

    @GetMapping("/owner/{ownerid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and #ownerid == authentication.principal.ownerid)")
    public List<LandHistoryDTO> getLandHistoryByOwner(@PathVariable Integer ownerid) {
        return landHistoryService.getLandHistoryByOwnerId(ownerid);
    }
}