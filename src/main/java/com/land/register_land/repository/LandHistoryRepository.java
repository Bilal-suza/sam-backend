package com.land.register_land.repository;

import com.land.register_land.model.LandHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LandHistoryRepository extends JpaRepository<LandHistory, Integer> {
    List<LandHistory> findByLandLandid(Integer landid);
    List<LandHistory> findByOldOwnerOwneridOrNewOwnerOwnerid(Integer oldOwnerid, Integer newOwnerid);
}