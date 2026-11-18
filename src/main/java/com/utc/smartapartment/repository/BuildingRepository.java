package com.utc.smartapartment.repository;

import com.utc.smartapartment.dto.Projection.BuildingProjection;
import com.utc.smartapartment.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {
    Optional<Building> findByBuildingCode(String buildingCode);

    boolean existsByBuildingCode(String buildingCode);

    @Query("""
    SELECT
        b.id AS id,
        b.buildingCode AS buildingCode,
        b.name AS name,
        b.address AS address,
        b.numberOfFloors AS numberOfFloors,
        b.description AS description,
        b.createdAt AS createdAt,
        COUNT(a.id) AS totalApartments
    FROM Building b
    LEFT JOIN Floor f ON f.building = b
    LEFT JOIN Apartment a ON a.floor = f
    GROUP BY
        b.id,
        b.buildingCode,
        b.name,
        b.address,
        b.numberOfFloors,
        b.description,
        b.createdAt
    ORDER BY b.id ASC
    """)
    List<BuildingProjection> findAllWithApartmentCount();


}