package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.FacilityBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface
FacilityBookingRepository extends JpaRepository<FacilityBooking, Long> {

    @Query("""
        SELECT COALESCE(SUM(f.fee), 0)
        FROM FacilityBooking fb
        JOIN fb.facility f
        JOIN fb.resident r
        WHERE (
            r.apartment.id = :apartmentId
            OR r.id IN (SELECT ao.resident.id FROM ApartmentOwner ao WHERE ao.apartment.id = :apartmentId)
            OR r.id IN (SELECT hm.resident.id FROM HouseholdMember hm WHERE hm.household.apartment.id = :apartmentId)
        )
          AND fb.bookingDate BETWEEN :startDate AND :endDate
          AND (fb.status IS NULL OR UPPER(fb.status) NOT IN ('CANCELLED', 'REJECTED'))
    """)
    BigDecimal calculateTotalFacilityFeeByApartmentAndMonth(
            @Param("apartmentId") Long apartmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT fb
        FROM FacilityBooking fb
        JOIN fb.resident r
        WHERE (
            r.apartment.id = :apartmentId
            OR r.id IN (SELECT ao.resident.id FROM ApartmentOwner ao WHERE ao.apartment.id = :apartmentId)
            OR r.id IN (SELECT hm.resident.id FROM HouseholdMember hm WHERE hm.household.apartment.id = :apartmentId)
        )
          AND fb.bookingDate BETWEEN :startDate AND :endDate
          AND (fb.status IS NULL OR UPPER(fb.status) NOT IN ('CANCELLED', 'REJECTED'))
    """)
    List<FacilityBooking> findByApartmentIdAndMonth(
            @Param("apartmentId") Long apartmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<FacilityBooking> findByResidentId(Long residentId);

    List<FacilityBooking> findByFacilityId(Long facilityId);

    List<FacilityBooking> findByBookingDate(LocalDate bookingDate);

    @Query("""
        SELECT fb FROM FacilityBooking fb
        WHERE fb.facility.id = :facilityId
          AND fb.bookingDate = :bookingDate
          AND (fb.status IS NULL OR UPPER(fb.status) NOT IN ('CANCELLED', 'REJECTED'))
          AND (:startTime < fb.endTime AND :endTime > fb.startTime)
          AND (:excludeBookingId IS NULL OR fb.id != :excludeBookingId)
    """)
    List<FacilityBooking> findOverlappingBookings(
            @Param("facilityId") Long facilityId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("startTime") java.time.LocalTime startTime,
            @Param("endTime") java.time.LocalTime endTime,
            @Param("excludeBookingId") Long excludeBookingId
    );

    @Query("""
        SELECT fb FROM FacilityBooking fb
        WHERE fb.facility.id = :facilityId
          AND fb.bookingDate = :bookingDate
          AND (fb.status IS NULL OR UPPER(fb.status) NOT IN ('CANCELLED', 'REJECTED'))
        ORDER BY fb.startTime ASC
    """)
    List<FacilityBooking> findActiveBookingsByFacilityAndDate(
            @Param("facilityId") Long facilityId,
            @Param("bookingDate") LocalDate bookingDate
    );

    @Query("""
        SELECT fb FROM FacilityBooking fb
        ORDER BY fb.bookingDate DESC, fb.startTime DESC
    """)
    List<FacilityBooking> findAllOrderByDateDesc();

    @Query("""
        SELECT fb FROM FacilityBooking fb
        WHERE fb.resident.id = :residentId
        ORDER BY fb.bookingDate DESC, fb.startTime DESC
    """)
    List<FacilityBooking> findByResidentIdOrderByDateDesc(@Param("residentId") Long residentId);
}
