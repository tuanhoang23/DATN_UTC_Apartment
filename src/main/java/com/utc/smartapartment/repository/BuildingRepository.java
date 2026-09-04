package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    Optional<Building> findByBuildingCode(String buildingCode);

    boolean existsByBuildingCode(String buildingCode);


}