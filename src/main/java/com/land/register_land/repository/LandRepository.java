package com.land.register_land.repository;

import com.land.register_land.model.Land;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LandRepository extends JpaRepository<Land, Integer> {
    List<Land> findByOwnerOwnerid(Integer ownerid);
    Land findByLandnumber(String landnumber);
}