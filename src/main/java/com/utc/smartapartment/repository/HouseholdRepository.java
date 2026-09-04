package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Household;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HouseholdRepository extends JpaRepository<Household, Long> {
    Optional<Household> findByApartmentId(Long apartmentId);

    Optional<Household> findByHeadResidentId(Long headResidentId);

}