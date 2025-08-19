package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer documentid;

    @ManyToOne
    @JoinColumn(name = "landid", nullable = false)
    @JsonIgnore
    private Land land;

    @ManyToOne
    @JoinColumn(name = "ownerid", nullable = false)
    @JsonIgnore
    private LandOwner owner;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Getters and Setters
    public Integer getDocumentid() { return documentid; }
    public void setDocumentid(Integer documentid) { this.documentid = documentid; }
    public Land getLand() { return land; }
    public void setLand(Land land) { this.land = land; }
    public LandOwner getOwner() { return owner; }
    public void setOwner(LandOwner owner) { this.owner = owner; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}