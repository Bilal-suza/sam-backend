package com.land.register_land.controller;

import com.land.register_land.dto.LandDTO;
import com.land.register_land.model.Users; // ADD THIS IMPORT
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
@RequestMapping("/api/lands")
public class LandController {
    @Autowired
    private LandService landService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<LandDTO> getAllLands() {
        return landService.getAllLands();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landService.getLandById(#id).get().ownerid == authentication.principal.ownerid)")
    public ResponseEntity<LandDTO> getLandById(@PathVariable Integer id) {
        Optional<LandDTO> land = landService.getLandById(id);
        return land.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/owner/{ownerid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and #ownerid == authentication.principal.ownerid)")
    public List<LandDTO> getLandsByOwner(@PathVariable Integer ownerid) {
        return landService.getLandsByOwnerId(ownerid);
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LandDTO> createLand(@RequestBody LandDTO landDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(landService.createLand(landDTO, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LandDTO> updateLand(@PathVariable Integer id, @RequestBody LandDTO landDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Optional<LandDTO> updatedLand = landService.updateLand(id, landDTO, performedByUserId);
            return updatedLand.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Void> deleteLand(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (landService.deleteLand(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/landnumber/{landnumber}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LandDTO> getLandByLandnumber(@PathVariable String landnumber) {
        Optional<LandDTO> land = landService.getLandByLandnumber(landnumber);
        return land.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/transfer/{landid}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<Void> transferLand(@PathVariable Integer landid, @RequestParam Integer newOwnerId, @RequestParam Integer registeredById, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            landService.transferLand(landid, newOwnerId, registeredById, performedByUserId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}