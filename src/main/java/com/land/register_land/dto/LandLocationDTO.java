package com.land.register_land.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LandLocationDTO {
    private Integer locationid;
    private Integer landid;
    private Double size;
    private String region;
    private String district;
    private String shehia;
    private String plotNumber;
    private Double longitude;
    private Double latitude;
}