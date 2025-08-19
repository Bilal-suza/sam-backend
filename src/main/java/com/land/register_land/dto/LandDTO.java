package com.land.register_land.dto;

import com.land.register_land.model.Land;
import com.land.register_land.model.LandOwner;
import com.land.register_land.model.Staff;

import java.time.LocalDateTime;

public class LandDTO {
    private Integer landid;
    private String landnumber;
    private String landuse;
    private LocalDateTime registerdate;
    private Integer registeredById;
    private Integer ownerid;

    public LandDTO() {
    }

    public Integer getLandid() { return landid; }
    public void setLandid(Integer landid) { this.landid = landid; }
    public String getLandnumber() { return landnumber; }
    public void setLandnumber(String landnumber) { this.landnumber = landnumber; }
    public String getLanduse() { return landuse; }
    public void setLanduse(String landuse) { this.landuse = landuse; }
    public LocalDateTime getRegisterdate() { return registerdate; }
    public void setRegisterdate(LocalDateTime registerdate) { this.registerdate = registerdate; }
    public Integer getRegisteredById() { return registeredById; }
    public void setRegisteredById(Integer registeredById) { this.registeredById = registeredById; }
    public Integer getOwnerid() { return ownerid; }
    public void setOwnerid(Integer ownerid) { this.ownerid = ownerid; }

    public static LandDTO fromEntity(Land land) {
        LandDTO dto = new LandDTO();
        dto.setLandid(land.getLandid());
        dto.setLandnumber(land.getLandnumber());
        dto.setLanduse(land.getLanduse());
        dto.setRegisterdate(land.getRegisterdate());
        dto.setRegisteredById(land.getRegisteredBy().getStaffid());
        dto.setOwnerid(land.getOwner().getOwnerid());
        return dto;
    }

    public Land toEntity(Staff registeredBy, LandOwner owner) {
        Land land = new Land();
        land.setLandid(this.landid);
        land.setLandnumber(this.landnumber);
        land.setLanduse(this.landuse);
        land.setRegisterdate(this.registerdate);
        land.setRegisteredBy(registeredBy);
        land.setOwner(owner);
        return land;
    }
}