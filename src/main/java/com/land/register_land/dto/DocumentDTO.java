package com.land.register_land.dto;

import com.land.register_land.model.Document;
import com.land.register_land.model.Land;
import com.land.register_land.model.LandOwner;

import java.time.LocalDateTime;

public class DocumentDTO {
    private Integer documentid;
    private Integer landid;
    private Integer ownerid;
    private String filePath;
    private LocalDateTime createdAt;

    public DocumentDTO() {
    }

    public Integer getDocumentid() { return documentid; }
    public void setDocumentid(Integer documentid) { this.documentid = documentid; }
    public Integer getLandid() { return landid; }
    public void setLandid(Integer landid) { this.landid = landid; }
    public Integer getOwnerid() { return ownerid; }
    public void setOwnerid(Integer ownerid) { this.ownerid = ownerid; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static DocumentDTO fromEntity(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocumentid(document.getDocumentid());
        dto.setLandid(document.getLand().getLandid());
        dto.setOwnerid(document.getOwner().getOwnerid());
        dto.setFilePath(document.getFilePath());
        dto.setCreatedAt(document.getCreatedAt());
        return dto;
    }

    public Document toEntity(Land land, LandOwner owner) {
        Document document = new Document();
        document.setDocumentid(this.documentid);
        document.setLand(land);
        document.setOwner(owner);
        document.setFilePath(this.filePath);
        document.setCreatedAt(this.createdAt);
        return document;
    }
}