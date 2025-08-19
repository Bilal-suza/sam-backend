package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "land")
public class Land {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer landid;

    @Column(unique = true, nullable = false)
    private String landnumber;

    @Column(nullable = false)
    private String landuse;

    @Column(nullable = false)
    private LocalDateTime registerdate;

    @ManyToOne
    @JoinColumn(name = "registeredby", nullable = false)
    private Staff registeredBy;

    @ManyToOne
    @JoinColumn(name = "ownerid", nullable = false)
    @JsonIgnore
    private LandOwner owner;

    @OneToOne(mappedBy = "land")
    @JsonIgnore
    private LandLocation location;

    @OneToMany(mappedBy = "land")
    @JsonIgnore
    private List<Document> documents;

    @OneToMany(mappedBy = "land")
    @JsonIgnore
    private List<LandHistory> histories;

    // Getters and Setters
    public Integer getLandid() { return landid; }
    public void setLandid(Integer landid) { this.landid = landid; }
    public String getLandnumber() { return landnumber; }
    public void setLandnumber(String landnumber) { this.landnumber = landnumber; }
    public String getLanduse() { return landuse; }
    public void setLanduse(String landuse) { this.landuse = landuse; }
    public LocalDateTime getRegisterdate() { return registerdate; }
    public void setRegisterdate(LocalDateTime registerdate) { this.registerdate = registerdate; }
    public Staff getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(Staff registeredBy) { this.registeredBy = registeredBy; }
    public LandOwner getOwner() { return owner; }
    public void setOwner(LandOwner owner) { this.owner = owner; }
    public LandLocation getLocation() { return location; }
    public void setLocation(LandLocation location) { this.location = location; }
    public List<Document> getDocuments() { return documents; }
    public void setDocuments(List<Document> documents) { this.documents = documents; }
    public List<LandHistory> getHistories() { return histories; }
    public void setHistories(List<LandHistory> histories) { this.histories = histories; }
    public Integer getOwnerid() { return owner != null ? owner.getOwnerid() : null; } // ADD THIS
}