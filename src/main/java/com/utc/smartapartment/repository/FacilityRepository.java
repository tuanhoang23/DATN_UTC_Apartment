package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacilityRepository extends JpaRepository<Facility, Long> {
    // Additional query methods can be added as needed
}