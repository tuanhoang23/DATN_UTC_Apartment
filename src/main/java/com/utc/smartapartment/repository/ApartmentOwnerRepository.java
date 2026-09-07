package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.ApartmentOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApartmentOwnerRepository extends JpaRepository<ApartmentOwner, Long> {
    List<ApartmentOwner> findByApartmentId(Long apartmentId);
    List<ApartmentOwner> findByResidentId(Long residentId);
}
