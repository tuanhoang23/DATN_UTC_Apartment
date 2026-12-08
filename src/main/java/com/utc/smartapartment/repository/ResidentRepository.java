package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.dto.Projection.ResidentProjection;
import com.utc.smartapartment.entity.Resident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        r.status AS status,
        a.id AS apartmentId,
        r.user_id AS userId,
        r.residence_type AS residenceType,
        a.apartment_code AS apartmentCode,
        hb.is_head AS isHead,
        COALESCE(hb.relationship, 'MEMBER') AS relationship
    FROM household_members hb
    JOIN households h ON h.id = hb.household_id
    JOIN apartments a ON a.id = h.apartment_id
    JOIN residents r ON r.id = hb.resident_id
    WHERE a.id = :apartmentId
      AND r.status = 'ACTIVE'
    ORDER BY hb.is_head DESC, r.id ASC
    """, nativeQuery = true)
    List<ResidentProjection> findActiveMembersByApartmentId(
            @Param("apartmentId") Long apartmentId
    );

    @Query(
            value = """
        SELECT
            r.id AS id,
            r.citizen_id AS citizenId,
            r.created_at AS createdAt,
            r.date_of_birth AS dateOfBirth,
            r.email AS email,
            r.full_name AS fullName,
            r.gender AS gender,
            r.move_in_date AS moveInDate,
            r.move_out_date AS moveOutDate,
            r.phone AS phone,
            r.relationship AS relationship,
            r.status AS status,
            r.apartment_id AS apartmentId,
            r.user_id AS userId,
            r.household_id AS householdId,
            r.residence_type AS residenceType,
            a.apartment_code AS apartmentCode
        FROM residents r
        LEFT JOIN apartments a ON r.apartment_id = a.id
        WHERE
            (
                :keyword IS NULL
                OR TRIM(:keyword) = ''
                OR LOWER(r.full_name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR r.phone LIKE CONCAT('%', :keyword, '%')
                OR LOWER(r.email)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR r.citizen_id LIKE CONCAT('%', :keyword, '%')
                OR LOWER(a.apartment_code)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (
                :status IS NULL
                OR :status = ''
                OR r.status = :status
            )
            AND (
                :residenceType IS NULL
                OR :residenceType = ''
                OR (:residenceType = 'UNKNOWN' AND (r.residence_type = 'UNKNOWN' OR r.residence_type IS NULL))
                OR r.residence_type = :residenceType
            )
        ORDER BY r.id DESC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM residents r
        LEFT JOIN apartments a ON r.apartment_id = a.id
        WHERE
            (
                :keyword IS NULL
                OR TRIM(:keyword) = ''
                OR LOWER(r.full_name)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR r.phone LIKE CONCAT('%', :keyword, '%')
                OR LOWER(r.email)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR r.citizen_id LIKE CONCAT('%', :keyword, '%')
                OR LOWER(a.apartment_code)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (
                :status IS NULL
                OR :status = ''
                OR r.status = :status
            )
            AND (
                :residenceType IS NULL
                OR :residenceType = ''
                OR (:residenceType = 'UNKNOWN' AND (r.residence_type = 'UNKNOWN' OR r.residence_type IS NULL))
                OR r.residence_type = :residenceType
            )
        """,
            nativeQuery = true
    )
    Page<ResidentProjection> findAllCustomResidentInfo(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("residenceType") String residenceType,
            Pageable pageable
    );

    boolean existsByUserId(Long id);
}