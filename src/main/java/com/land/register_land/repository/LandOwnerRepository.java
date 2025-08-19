package com.land.register_land.repository;

import com.land.register_land.model.LandOwner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LandOwnerRepository extends JpaRepository<LandOwner, Integer> {
    LandOwner findByZanID(String zanID);
    LandOwner findByUserUserid(Integer userid);
}