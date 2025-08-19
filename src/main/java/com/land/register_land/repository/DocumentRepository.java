package com.land.register_land.repository;

import com.land.register_land.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Integer> {
    List<Document> findByLandLandid(Integer landid);
    List<Document> findByOwnerOwnerid(Integer ownerid);
}