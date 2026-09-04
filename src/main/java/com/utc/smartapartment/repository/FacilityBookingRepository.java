package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.FacilityBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityBookingRepository extends JpaRepository<FacilityBooking, Long> {
    // Additional query methods can be added as needed
}