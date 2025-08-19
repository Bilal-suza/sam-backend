package com.land.register_land.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "staff")
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer staffid;

    @Column(unique = true, nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String fullnames;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phonenumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private String department;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private Users user;

    @OneToMany(mappedBy = "registeredBy")
    @JsonIgnore
    private List<LandOwner> registeredOwners;

    @OneToMany(mappedBy = "registeredBy")
    @JsonIgnore
    private List<Land> registeredLands;

    @OneToMany(mappedBy = "registeredBy")
    @JsonIgnore
    private List<LandHistory> landHistories;

    public enum Gender {
        male, female, other
    }

    // Getters and Setters
    public Integer getStaffid() { return staffid; }
    public void setStaffid(Integer staffid) { this.staffid = staffid; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getFullnames() { return fullnames; }
    public void setFullnames(String fullnames) { this.fullnames = fullnames; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhonenumber() { return phonenumber; }
    public void setPhonenumber(String phonenumber) { this.phonenumber = phonenumber; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Users getUser() { return user; }
    public void setUser(Users user) { this.user = user; }
    public List<LandOwner> getRegisteredOwners() { return registeredOwners; }
    public void setRegisteredOwners(List<LandOwner> registeredOwners) { this.registeredOwners = registeredOwners; }
    public List<Land> getRegisteredLands() { return registeredLands; }
    public void setRegisteredLands(List<Land> registeredLands) { this.registeredLands = registeredLands; }
    public List<LandHistory> getLandHistories() { return landHistories; }
    public void setLandHistories(List<LandHistory> landHistories) { this.landHistories = landHistories; }
}