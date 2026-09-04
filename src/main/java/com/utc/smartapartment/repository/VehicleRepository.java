package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByLicensePlate(String licensePlate);

    boolean existsByLicensePlate(String licensePlate);

    // Find all vehicles belonging to a resident
    java.util.List<Vehicle> findByResidentId(Long residentId);
}