package com.land.register_land.controller;

import com.land.register_land.dto.LandLocationDTO;
import com.land.register_land.service.LandLocationService;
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
@RequestMapping("/api/locations")
public class LandLocationController {
    @Autowired
    private LandLocationService landLocationService;

    @Autowired
    private LandService landService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<LandLocationDTO> getAllLocations() {
        return landLocationService.getAllLocations();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landLocationService.getLocationById(#id).get().landid == @landService.getLandById(@landLocationService.getLocationById(#id).get().landid).get().ownerid == authentication.principal.ownerid)")
    public ResponseEntity<LandLocationDTO> getLocationById(@PathVariable Integer id) {
        Optional<LandLocationDTO> location = landLocationService.getLocationById(id);
        return location.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/land/{landid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landService.getLandById(#landid).get().ownerid == authentication.principal.ownerid)")
    public ResponseEntity<LandLocationDTO> getLocationByLandId(@PathVariable Integer landid) {
        Optional<LandLocationDTO> location = landLocationService.getLocationByLandId(landid);
        return location.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LandLocationDTO> createLocation(@RequestBody LandLocationDTO locationDTO, @RequestParam Double longitude, @RequestParam Double latitude, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(landLocationService.createLocation(locationDTO, longitude, latitude, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LandLocationDTO> updateLocation(@PathVariable Integer id, @RequestBody LandLocationDTO locationDTO, @RequestParam Double longitude, @RequestParam Double latitude, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Optional<LandLocationDTO> updatedLocation = landLocationService.updateLocation(id, locationDTO, longitude, latitude, performedByUserId);
            return updatedLocation.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Void> deleteLocation(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (landLocationService.deleteLocation(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/nearby")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<LandLocationDTO> getLocationsWithinRadius(@RequestParam Double longitude, @RequestParam Double latitude, @RequestParam Double radius) {
        return landLocationService.getLocationsWithinRadius(longitude, latitude, radius);
    }
}