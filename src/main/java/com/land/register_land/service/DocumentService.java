package com.land.register_land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.land.register_land.dto.DocumentDTO;
import com.land.register_land.model.AuditLog;
import com.land.register_land.model.Document;
import com.land.register_land.model.Land;
import com.land.register_land.model.LandOwner;
import com.land.register_land.repository.AuditLogRepository;
import com.land.register_land.repository.DocumentRepository;
import com.land.register_land.repository.LandRepository;
import com.land.register_land.repository.LandOwnerRepository;
import com.land.register_land.repository.UsersRepository; // ADD THIS IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.io.File; // ADD THIS IMPORT
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private LandRepository landRepository;

    @Autowired
    private LandOwnerRepository landOwnerRepository;

    @Autowired
    private UsersRepository usersRepository; // ADD THIS

    @Autowired
    private ObjectMapper objectMapper;

    public List<DocumentDTO> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(DocumentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<DocumentDTO> getDocumentById(Integer id) {
        return documentRepository.findById(id).map(DocumentDTO::fromEntity);
    }

    public List<DocumentDTO> getDocumentsByLandId(Integer landId) {
        return documentRepository.findByLandLandid(landId).stream()
                .map(DocumentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public List<DocumentDTO> getDocumentsByOwnerId(Integer ownerId) {
        return documentRepository.findByOwnerOwnerid(ownerId).stream()
                .map(DocumentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public DocumentDTO createDocument(DocumentDTO documentDTO, Integer performedByUserId) {
        Land land = landRepository.findById(documentDTO.getLandid())
                .orElseThrow(() -> new IllegalArgumentException("Land not found: " + documentDTO.getLandid()));
        LandOwner owner = landOwnerRepository.findById(documentDTO.getOwnerid())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + documentDTO.getOwnerid()));
        Document document = documentDTO.toEntity(land, owner);
        document.setCreatedAt(LocalDateTime.now());
        Document savedDocument = documentRepository.save(document);
        logAudit("documents", savedDocument.getDocumentid(), AuditLog.Action.insert, performedByUserId, null, savedDocument);
        return DocumentDTO.fromEntity(savedDocument);
    }

    public boolean deleteDocument(Integer id, Integer performedByUserId) {
        Optional<Document> documentOpt = documentRepository.findById(id);
        if (documentOpt.isPresent()) {
            String oldData = toJson(documentOpt.get());
            documentRepository.deleteById(id);
            logAudit("documents", id, AuditLog.Action.delete, performedByUserId, oldData, null);
            return true;
        }
        return false;
    }

    public Resource downloadCertificate(Integer documentId, Integer performedByUserId) {
        Optional<Document> documentOpt = documentRepository.findById(documentId);
        if (documentOpt.isPresent()) {
            Document document = documentOpt.get();
            File file = new File(document.getFilePath());
            if (file.exists()) {
                logAudit("documents", documentId, AuditLog.Action.update, performedByUserId, null, "Downloaded certificate: " + document.getFilePath());
                return new FileSystemResource(file);
            }
            throw new IllegalArgumentException("Certificate file not found: " + document.getFilePath());
        }
        throw new IllegalArgumentException("Document not found: " + documentId);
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