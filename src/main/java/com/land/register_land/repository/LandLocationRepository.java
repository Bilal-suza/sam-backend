package com.land.register_land.repository;

import com.land.register_land.model.LandLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface LandLocationRepository extends JpaRepository<LandLocation, Integer> {
    LandLocation findByLandLandid(Integer landid);

    @Query(value = "SELECT l FROM LandLocation l WHERE ST_Distance_Sphere(l.geom, ST_GeomFromText(CONCAT('POINT(', ?1, ' ', ?2, ')'))) < ?3")
    List<LandLocation> findWithinRadius(Double longitude, Double latitude, Double radius);
}