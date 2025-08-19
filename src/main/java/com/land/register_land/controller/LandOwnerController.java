package com.land.register_land.controller;

import com.land.register_land.dto.LandOwnerDTO;
import com.land.register_land.service.LandOwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/owners")
public class LandOwnerController {
    @Autowired
    private LandOwnerService landOwnerService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<LandOwnerDTO> getAllOwners() {
        return landOwnerService.getAllOwners();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and #id == authentication.principal.ownerid)")
    public ResponseEntity<LandOwnerDTO> getOwnerById(@PathVariable Integer id) {
        Optional<LandOwnerDTO> owner = landOwnerService.getOwnerById(id);
        return owner.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<LandOwnerDTO> createOwner(@RequestBody LandOwnerDTO ownerDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(landOwnerService.createOwner(ownerDTO, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LandOwnerDTO> updateOwner(@PathVariable Integer id, @RequestBody LandOwnerDTO ownerDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Optional<LandOwnerDTO> updatedOwner = landOwnerService.updateOwner(id, ownerDTO, performedByUserId);
            return updatedOwner.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Void> deleteOwner(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (landOwnerService.deleteOwner(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/zanid/{zanID}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<LandOwnerDTO> getOwnerByZanID(@PathVariable String zanID) {
        Optional<LandOwnerDTO> owner = landOwnerService.getOwnerByZanID(zanID);
        return owner.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}