package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "land_history")
public class LandHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer historyid;

    @ManyToOne
    @JoinColumn(name = "landid", nullable = false)
    @JsonIgnore
    private Land land;

    @ManyToOne
    @JoinColumn(name = "old_ownerid")
    @JsonIgnore
    private LandOwner oldOwner;

    @ManyToOne
    @JoinColumn(name = "new_ownerid")
    @JsonIgnore
    private LandOwner newOwner;

    @Column(name = "transfer_date", nullable = false)
    private LocalDateTime transferDate;

    @ManyToOne
    @JoinColumn(name = "registered_by", nullable = false)
    private Staff registeredBy;

    // Getters and Setters
    public Integer getHistoryid() { return historyid; }
    public void setHistoryid(Integer historyid) { this.historyid = historyid; }
    public Land getLand() { return land; }
    public void setLand(Land land) { this.land = land; }
    public LandOwner getOldOwner() { return oldOwner; }
    public void setOldOwner(LandOwner oldOwner) { this.oldOwner = oldOwner; }
    public LandOwner getNewOwner() { return newOwner; }
    public void setNewOwner(LandOwner newOwner) { this.newOwner = newOwner; }
    public LocalDateTime getTransferDate() { return transferDate; }
    public void setTransferDate(LocalDateTime transferDate) { this.transferDate = transferDate; }
    public Staff getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(Staff registeredBy) { this.registeredBy = registeredBy; }
}