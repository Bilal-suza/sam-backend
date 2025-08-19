package com.land.register_land.repository;

import com.land.register_land.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffRepository extends JpaRepository<Staff, Integer> {
    Staff findByEmployeeId(String employeeId);
    Staff findByUserUserid(Integer userid);
}