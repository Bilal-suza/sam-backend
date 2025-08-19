package com.land.register_land.dto;

import com.land.register_land.model.LandHistory;
import com.land.register_land.model.Land;
import com.land.register_land.model.LandOwner;
import com.land.register_land.model.Staff;

import java.time.LocalDateTime;

public class LandHistoryDTO {
    private Integer historyid;
    private Integer landid;
    private Integer oldOwnerid;
    private Integer newOwnerid;
    private LocalDateTime transferDate;
    private Integer registeredById;

    public LandHistoryDTO() {
    }

    public Integer getHistoryid() { return historyid; }
    public void setHistoryid(Integer historyid) { this.historyid = historyid; }
    public Integer getLandid() { return landid; }
    public void setLandid(Integer landid) { this.landid = landid; }
    public Integer getOldOwnerid() { return oldOwnerid; }
    public void setOldOwnerid(Integer oldOwnerid) { this.oldOwnerid = oldOwnerid; }
    public Integer getNewOwnerid() { return newOwnerid; }
    public void setNewOwnerid(Integer newOwnerid) { this.newOwnerid = newOwnerid; }
    public LocalDateTime getTransferDate() { return transferDate; }
    public void setTransferDate(LocalDateTime transferDate) { this.transferDate = transferDate; }
    public Integer getRegisteredById() { return registeredById; }
    public void setRegisteredById(Integer registeredById) { this.registeredById = registeredById; }

    public static LandHistoryDTO fromEntity(LandHistory history) {
        LandHistoryDTO dto = new LandHistoryDTO();
        dto.setHistoryid(history.getHistoryid());
        dto.setLandid(history.getLand().getLandid());
        dto.setOldOwnerid(history.getOldOwner() != null ? history.getOldOwner().getOwnerid() : null);
        dto.setNewOwnerid(history.getNewOwner() != null ? history.getNewOwner().getOwnerid() : null);
        dto.setTransferDate(history.getTransferDate());
        dto.setRegisteredById(history.getRegisteredBy().getStaffid());
        return dto;
    }
}