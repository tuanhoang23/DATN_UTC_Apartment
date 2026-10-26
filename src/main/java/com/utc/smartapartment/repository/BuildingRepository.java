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

    @Query(value = """
    SELECT
        b.id AS id,
        b.building_code AS buildingCode,
        b.name AS name,
        b.address AS address,
        b.number_of_floors AS numberOfFloors,
        b.description AS description,
        b.created_at AS createdAt,
        COUNT(a.id) AS totalApartments
    FROM buildings b
    LEFT JOIN floors f ON f.building_id = b.id
    LEFT JOIN apartments a ON a.floor_id = f.id
    GROUP BY
        b.id,
        b.building_code,
        b.name,
        b.address,
        b.number_of_floors,
        b.description,
        b.created_at
    ORDER BY b.id ASC
    """, nativeQuery = true)
    List<BuildingProjection> findAllWithApartmentCount();


}