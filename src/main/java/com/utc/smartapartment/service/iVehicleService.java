package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Vehicle;
import java.util.List;
import java.util.Optional;

public interface iVehicleService {
    List<Vehicle> findAll();
    Optional<Vehicle> findById(Long id);
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    boolean existsByLicensePlate(String licensePlate);
    List<Vehicle> findByResidentId(Long residentId);
    Vehicle save(Vehicle vehicle);
    void deleteById(Long id);
}