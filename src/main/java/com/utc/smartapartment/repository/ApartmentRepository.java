package com.utc.smartapartment.repository;

import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.Projection.ApartmentProjection;
import com.utc.smartapartment.dto.Projection.ResidentProjection;
import com.utc.smartapartment.entity.Apartment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    Optional<Apartment> findByApartmentCode(String apartmentCode);

    boolean existsByApartmentCode(String apartmentCode);

    @Query(
            value = """
        SELECT
            a.floor_id AS floorId,
            f.floor_number AS floorNumber,
            b.name AS buildingName,
            a.apartment_code AS apartmentCode,
            a.area AS area,
            a.number_of_rooms AS numberOfRooms,
            a.status AS status,
            a.description AS description,
            a.created_at AS createdAt,
            a.id AS id,
            (
                SELECT r.full_name
                FROM apartment_owners aw
                JOIN residents r ON aw.resident_id = r.id
                WHERE aw.apartment_id = a.id
                  AND aw.status = 'ACTIVE'
                LIMIT 1
            ) AS ownerName,
            COALESCE(
                (
                    SELECT r.phone
                    FROM apartment_owners aw
                    JOIN residents r ON aw.resident_id = r.id
                    WHERE aw.apartment_id = a.id
                      AND aw.status = 'ACTIVE'
                      AND r.phone IS NOT NULL
                      AND TRIM(r.phone) <> ''
                    LIMIT 1
                ),
                (
                    SELECT r.phone
                    FROM household_members hm
                    JOIN households h ON h.id = hm.household_id
                    JOIN residents r ON r.id = hm.resident_id
                    WHERE h.apartment_id = a.id
                      AND r.status = 'ACTIVE'
                      AND r.phone IS NOT NULL
                      AND TRIM(r.phone) <> ''
                    ORDER BY hm.is_head DESC, r.id ASC
                    LIMIT 1
                )
            ) AS ownerPhone,
            (
                SELECT COUNT(DISTINCT hm.resident_id)
                FROM household_members hm
                JOIN households h ON h.id = hm.household_id
                JOIN residents r ON r.id = hm.resident_id
                WHERE h.apartment_id = a.id
                  AND r.status = 'ACTIVE'
            ) AS memberCount
        FROM apartments a
        JOIN floors f ON a.floor_id = f.id
        JOIN buildings b ON f.building_id = b.id
        WHERE
            (
                :keyword IS NULL
                OR TRIM(:keyword) = ''
                OR LOWER(a.apartment_code)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR CAST(f.floor_number AS CHAR)
                    LIKE CONCAT('%', :keyword, '%')
                OR EXISTS (
                    SELECT 1
                    FROM apartment_owners aw
                    JOIN residents r ON aw.resident_id = r.id
                    WHERE aw.apartment_id = a.id
                    AND aw.status = 'ACTIVE'
                    AND LOWER(r.full_name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            )
            AND (:buildingId IS NULL OR b.id = :buildingId)
            AND (
                :status IS NULL
                OR :status = ''
                OR a.status = :status
            )
        ORDER BY a.id DESC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM apartments a
        JOIN floors f ON a.floor_id = f.id
        JOIN buildings b ON f.building_id = b.id
        WHERE
            (
                :keyword IS NULL
                OR TRIM(:keyword) = ''
                OR LOWER(a.apartment_code)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR CAST(f.floor_number AS CHAR)
                    LIKE CONCAT('%', :keyword, '%')
                OR EXISTS (
                    SELECT 1
                    FROM apartment_owners aw
                    JOIN residents r ON aw.resident_id = r.id
                    WHERE aw.apartment_id = a.id
                    AND aw.status = 'ACTIVE'
                    AND LOWER(r.full_name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                 )
            )
            AND (:buildingId IS NULL OR b.id = :buildingId)
            AND (
                :status IS NULL
                OR :status = ''
                OR a.status = :status
            )
        """,
            nativeQuery = true
    )
    Page<ApartmentProjection> findAllCustomApartmentInfo(
            @Param("keyword") String keyword,
            @Param("buildingId") Long buildingId,
            @Param("status") String status,
            Pageable pageable
    );

    @Query(value = """
    SELECT r.full_name
    FROM apartment_owners aw
    JOIN residents r ON aw.resident_id = r.id
    WHERE aw.apartment_id = :apartmentId
      AND aw.status = 'ACTIVE'
    """, nativeQuery = true)
    String findOwnerNameByApartmentId(@Param("apartmentId") Long apartmentId);


    @Query(value = """
    SELECT
        a.floor_id,
       f.floor_number,
       b.name,
       a.apartment_code,
       a.area,
       a.number_of_rooms,
       a.status,
       a.description,
       a.created_at,
       a.id
    FROM apartments a
    JOIN floors f ON a.floor_id = f.id
    JOIN buildings b ON f.building_id = b.id
    WHERE a.id = :id
    """, nativeQuery = true)
    ApartmentDTO findOneCustomApartmentInfo(@Param("id") Long id);


    @Query(value = """
    SELECT
        a.floor_id AS floorId,
        f.floor_number AS floorNumber,
        b.name AS buildingName,
        a.apartment_code AS apartmentCode,
        a.area AS area,
        a.number_of_rooms AS numberOfRooms,
        a.status AS status,
        a.description AS description,
        a.created_at AS createdAt,
        a.id AS id,
        (
            SELECT r.full_name
            FROM apartment_owners aw
            JOIN residents r ON aw.resident_id = r.id
            WHERE aw.apartment_id = a.id
              AND aw.status = 'ACTIVE'
            LIMIT 1
        ) AS ownerName,
        COALESCE(
            (
                SELECT r.phone
                FROM apartment_owners aw
                JOIN residents r ON aw.resident_id = r.id
                WHERE aw.apartment_id = a.id
                  AND aw.status = 'ACTIVE'
                  AND r.phone IS NOT NULL
                  AND TRIM(r.phone) <> ''
                LIMIT 1
            ),
            (
                SELECT r.phone
                FROM household_members hm
                JOIN households h ON h.id = hm.household_id
                JOIN residents r ON r.id = hm.resident_id
                WHERE h.apartment_id = a.id
                  AND r.status = 'ACTIVE'
                  AND r.phone IS NOT NULL
                  AND TRIM(r.phone) <> ''
                ORDER BY hm.is_head DESC, r.id ASC
                LIMIT 1
            )
        ) AS ownerPhone,
        (
            SELECT COUNT(DISTINCT hm.resident_id)
            FROM household_members hm
            JOIN households h ON h.id = hm.household_id
            JOIN residents r ON r.id = hm.resident_id
            WHERE h.apartment_id = a.id
              AND r.status = 'ACTIVE'
        ) AS memberCount
    FROM apartments a
    JOIN floors f ON a.floor_id = f.id
    JOIN buildings b ON f.building_id = b.id
    WHERE b.id = :buildingId
    ORDER BY a.apartment_code ASC
""", nativeQuery = true)
    List<ApartmentProjection> findCustomInfoByBuildingId(@Param("buildingId") Long buildingId);

    List<Apartment> findByFloorId(Long floorId);

    List<Apartment> findByFloorBuildingId(Long buildingId);

    List<Apartment> findByStatus(String status);

    boolean existsByFloorId(Long id);
}
