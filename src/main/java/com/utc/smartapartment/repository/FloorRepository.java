package com.utc.smartapartment.repository;

import com.utc.smartapartment.dto.Projection.FloorProjection;
import com.utc.smartapartment.entity.Floor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FloorRepository extends JpaRepository<Floor, Long> {
    List<Floor> findByBuildingId(Long buildingId);

    Optional<Floor> findByBuildingIdAndFloorNumber(Long buildingId, Integer floorNumber);

    @Query(value = """
        SELECT
            b.id AS buildingId,
            b.building_code AS buildingCode,
            f.id AS floorId,
            f.floor_number AS floorNumber,
            f.description AS description,
            COUNT(a.id) AS totalApartments
        FROM buildings b
        JOIN floors f ON f.building_id = b.id
        LEFT JOIN apartments a ON a.floor_id = f.id
        GROUP BY
            b.id,
            b.building_code,
            f.id,
            f.floor_number,
            f.description
        ORDER BY f.floor_number ASC
        """, nativeQuery = true)
    List<FloorProjection> findFloorsWithApartmentCount();
}