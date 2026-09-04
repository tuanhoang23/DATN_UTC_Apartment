package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    Optional<Apartment> findByApartmentCode(String apartmentCode);

    boolean existsByApartmentCode(String apartmentCode);

    List<Apartment> findByFloorId(Long floorId);

    List<Apartment> findByStatus(String status);
}
