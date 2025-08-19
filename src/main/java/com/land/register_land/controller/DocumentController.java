package com.land.register_land.controller;

import com.land.register_land.dto.DocumentDTO;
import com.land.register_land.model.Users; // ADD THIS IMPORT
import com.land.register_land.service.CertificateService;
import com.land.register_land.service.DocumentService;
import com.land.register_land.service.LandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails; // ADD THIS IMPORT
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    @Autowired
    private DocumentService documentService;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private LandService landService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public List<DocumentDTO> getAllDocuments() {
        return documentService.getAllDocuments();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @documentService.getDocumentById(#id).get().ownerid == authentication.principal.ownerid)")
    public ResponseEntity<DocumentDTO> getDocumentById(@PathVariable Integer id) {
        Optional<DocumentDTO> document = documentService.getDocumentById(id);
        return document.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/land/{landid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @landService.getLandById(#landid).get().ownerid == authentication.principal.ownerid)")
    public List<DocumentDTO> getDocumentsByLandId(@PathVariable Integer landid) {
        return documentService.getDocumentsByLandId(landid);
    }

    @GetMapping("/owner/{ownerid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and #ownerid == authentication.principal.ownerid)")
    public List<DocumentDTO> getDocumentsByOwnerId(@PathVariable Integer ownerid) {
        return documentService.getDocumentsByOwnerId(ownerid);
    }

    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<DocumentDTO> createDocument(@RequestBody DocumentDTO documentDTO, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            return ResponseEntity.ok(documentService.createDocument(documentDTO, performedByUserId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Void> deleteDocument(@PathVariable Integer id, Authentication authentication) {
        Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
        if (documentService.deleteDocument(id, performedByUserId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("/generate-certificate/{landid}")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<String> generateCertificate(@PathVariable Integer landid, Authentication authentication) {
        try {
            Integer performedByUserId = ((Users) authentication.getPrincipal()).getUserid();
            String filePath = certificateService.generateCertificate(landid);
            DocumentDTO documentDTO = new DocumentDTO();
            documentDTO.setFilePath(filePath);
            documentDTO.setLandid(landid);
            documentDTO.setOwnerid(landService.getLandById(landid).get().getOwner().getOwnerid());
            documentDTO.setCreatedAt(LocalDateTime.now());
            documentService.createDocument(documentDTO, performedByUserId);
            return ResponseEntity.ok(filePath);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error generating certificate: " + e.getMessage());
        }
    }

    @GetMapping("/download/{documentid}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('OWNER') and @documentService.getDocumentById(#documentid).get().ownerid == authentication.principal.ownerid)")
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