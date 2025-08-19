package com.land.register_land.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffDTO {
    private Integer staffid;
    private String employeeId;
    private String fullnames;
    private String email;
    private String phonenumber;
    private String gender;
    private String department;
    private Integer userid;
}