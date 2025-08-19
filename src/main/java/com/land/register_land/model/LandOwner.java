package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "land_owner")
public class LandOwner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer ownerid;

    @Column(unique = true, nullable = false)
    private String zanID;

    @Column(nullable = false)
    private String fullnames;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phonenumber;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String district;

    @Column(nullable = false)
    private String shehia;

    @Column(nullable = false)
    private String kinnames;

    @Column(nullable = false)
    private String kinphonenumber;

    @Column(nullable = false)
    private String kinaddress;

    @ManyToOne
    @JoinColumn(name = "registeredby", nullable = false)
    private Staff registeredBy;

    @Column(nullable = false)
    private LocalDateTime registerdate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OwnerType ownertype;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private Users user;

    @OneToMany(mappedBy = "owner")
    @JsonIgnore
    private List<Land> lands;

    @OneToMany(mappedBy = "owner")
    @JsonIgnore
    private List<Document> documents;

    @OneToMany(mappedBy = "oldOwner")
    @JsonIgnore
    private List<LandHistory> oldHistories;

    @OneToMany(mappedBy = "newOwner")
    @JsonIgnore
    private List<LandHistory> newHistories;

    public enum Gender {
        male, female, other
    }

    public enum OwnerType {
        individual, group, company
    }

    // Getters and Setters
    public Integer getOwnerid() { return ownerid; }
    public void setOwnerid(Integer ownerid) { this.ownerid = ownerid; }
    public String getZanID() { return zanID; }
    public void setZanID(String zanID) { this.zanID = zanID; }
    public String getFullnames() { return fullnames; }
    public void setFullnames(String fullnames) { this.fullnames = fullnames; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhonenumber() { return phonenumber; }
    public void setPhonenumber(String phonenumber) { this.phonenumber = phonenumber; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getShehia() { return shehia; }
    public void setShehia(String shehia) { this.shehia = shehia; }
    public String getKinnames() { return kinnames; }
    public void setKinnames(String kinnames) { this.kinnames = kinnames; }
    public String getKinphonenumber() { return kinphonenumber; }
    public void setKinphonenumber(String kinphonenumber) { this.kinphonenumber = kinphonenumber; }
    public String getKinaddress() { return kinaddress; }
    public void setKinaddress(String kinaddress) { this.kinaddress = kinaddress; }
    public Staff getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(Staff registeredBy) { this.registeredBy = registeredBy; }
    public LocalDateTime getRegisterdate() { return registerdate; }
    public void setRegisterdate(LocalDateTime registerdate) { this.registerdate = registerdate; }
    public OwnerType getOwnertype() { return ownertype; }
    public void setOwnertype(OwnerType ownertype) { this.ownertype = ownertype; }
    public Users getUser() { return user; }
    public void setUser(Users user) { this.user = user; }
    public List<Land> getLands() { return lands; }
    public void setLands(List<Land> lands) { this.lands = lands; }
    public List<Document> getDocuments() { return documents; }
    public void setDocuments(List<Document> documents) { this.documents = documents; }
    public List<LandHistory> getOldHistories() { return oldHistories; }
    public void setOldHistories(List<LandHistory> oldHistories) { this.oldHistories = oldHistories; }
    public List<LandHistory> getNewHistories() { return newHistories; }
    public void setNewHistories(List<LandHistory> newHistories) { this.newHistories = newHistories; }
}