package com.land.register_land.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LandOwnerDTO {
    private Integer ownerid;
    private String zanID;
    private String fullnames;
    private String gender;
    private String email;
    private String phonenumber;
    private String region;
    private String district;
    private String shehia;
    private String kinnames;
    private String kinphonenumber;
    private String kinaddress;
    private Integer registeredById;
    private String ownertype;
    private LocalDateTime registerdate;
}