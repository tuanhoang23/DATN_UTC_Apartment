package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.dto.Projection.ResidentProjection;
import com.utc.smartapartment.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, Long> {
    List<Resident> findByApartmentId(Long apartmentId);

    Optional<Resident> findByUserId(Long userId);

    Optional<Resident> findByCitizenId(String citizenId);

    boolean existsByCitizenId(String citizenId);

    List<Resident> findByStatus(String status);

    List<Resident> findByApartmentIdAndStatus(Long apartmentId, ResidentStatus residentStatus);

    @Query(value = """
        SELECT s.*, a.apartment_code
        FROM residents s
        LEFT JOIN apartments a ON s.apartment_id = a.id
        WHERE s.status = 'ACTIVE'
        """, nativeQuery = true)
    List<Resident> findAllByStatus();

    @Query(value = """
    SELECT
        r.id AS id,
        r.full_name AS fullName,
        r.citizen_id AS citizenId,
        r.phone AS phone,
        r.email AS email,
        r.status AS status
    FROM apartments a
    JOIN households h
        ON a.id = h.apartment_id
    JOIN household_members hb
        ON h.id = hb.household_id
    JOIN residents r
        ON hb.resident_id = r.id
    WHERE a.id = :apartmentId
      AND r.status = 'ACTIVE'
    """, nativeQuery = true)
    List<ResidentProjection> findActiveMembersByApartmentId(
            @Param("apartmentId") Long apartmentId
    );

}