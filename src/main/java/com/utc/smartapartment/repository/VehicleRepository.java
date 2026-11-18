package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.VehicleStatus;
import com.utc.smartapartment.Enum.VehicleType;
import com.utc.smartapartment.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByLicensePlate(String licensePlate);

    boolean existsByLicensePlate(String licensePlate);

    List<Vehicle> findByResidentId(Long residentId);

    // Lấy danh sách xe của một căn hộ (hỗ trợ cả liên kết qua apartment_id, apartment_owners, hoặc household_members)
    @Query("""
        SELECT v FROM Vehicle v 
        JOIN v.resident r 
        WHERE (
            r.apartment.id = :apartmentId 
            OR r.id IN (
                SELECT ao.resident.id FROM ApartmentOwner ao 
                WHERE ao.apartment.id = :apartmentId AND ao.status = com.utc.smartapartment.Enum.UseStatus.ACTIVE
            )
            OR r.id IN (
                SELECT hm.resident.id FROM HouseholdMember hm 
                WHERE hm.household.apartment.id = :apartmentId
            )
        )
        AND v.status = com.utc.smartapartment.Enum.VehicleStatus.ACTIVE
    """)
    List<Vehicle> findByApartmentId(@Param("apartmentId") Long apartmentId);

    @Query("""
        SELECT v FROM Vehicle v 
        JOIN v.resident r 
        WHERE (:keyword IS NULL OR LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(v.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(r.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:vehicleType IS NULL OR v.vehicleType = :vehicleType)
          AND (:status IS NULL OR v.status = :status)
          AND (:apartmentId IS NULL OR (
                r.apartment.id = :apartmentId
                OR r.id IN (
                    SELECT ao.resident.id FROM ApartmentOwner ao 
                    WHERE ao.apartment.id = :apartmentId AND ao.status = com.utc.smartapartment.Enum.UseStatus.ACTIVE
                )
                OR r.id IN (
                    SELECT hm.resident.id FROM HouseholdMember hm 
                    WHERE hm.household.apartment.id = :apartmentId
                )
          ))
    """)
    Page<Vehicle> searchVehicles(
            @Param("keyword") String keyword,
            @Param("vehicleType") VehicleType vehicleType,
            @Param("status") VehicleStatus status,
            @Param("apartmentId") Long apartmentId,
            Pageable pageable
    );

    boolean existsByLicensePlateAndIdNot(String plate, Long currentVehicleId);
}