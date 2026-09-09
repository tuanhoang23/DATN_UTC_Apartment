package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.UseStatus;
import com.utc.smartapartment.entity.ApartmentOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentOwnerRepository extends JpaRepository<ApartmentOwner, Long> {
    Optional<ApartmentOwner> findByApartmentId(Long apartmentId);
    List<ApartmentOwner> findByResidentId(Long residentId);

    Optional<ApartmentOwner> findByApartmentIdAndStatus(Long apartmentId, UseStatus status);
}
