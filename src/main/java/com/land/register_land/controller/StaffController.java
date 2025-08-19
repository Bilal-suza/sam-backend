package com.land.register_land.controller;

import com.land.register_land.dto.StaffDTO;
import com.land.register_land.service.DocumentService;
import com.land.register_land.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/staff")
public class StaffController {
    @Autowired
    private StaffService staffService;

    @Autowired
    private DocumentService documentService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<StaffDTO> getAllStaff() {
        return staffService.getAllStaff();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('STAFF') and #id == authentication.principal.staffid)")
    public ResponseEntity<StaffDTO> getStaffById(@PathVariable Integer id) {
        Optional<StaffDTO> staff = staffService.getStaffById(id);
        return staff.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffDTO> createStaff(@RequestBody StaffDTO staffDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(staffService.createStaff(staffDTO, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffDTO> updateStaff(@PathVariable Integer id, @RequestBody StaffDTO staffDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Optional<StaffDTO> updatedStaff = staffService.updateStaff(id, staffDTO, performedByUserId);
            return updatedStaff.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStaff(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (staffService.deleteStaff(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffDTO> getStaffByEmployeeId(@PathVariable String employeeId) {
        Optional<StaffDTO> staff = staffService.getStaffByEmployeeId(employeeId);
        return staff.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/download-certificate/{documentid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable Integer documentid, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            Resource resource = documentService.downloadCertificate(documentid, performedByUserId);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"certificate_" + documentid + ".pdf\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .body(resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}