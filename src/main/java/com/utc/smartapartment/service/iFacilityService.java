package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Facility;
import java.util.List;
import java.util.Optional;

public interface iFacilityService {
    List<Facility> findAll();
    Optional<Facility> findById(Long id);
    Facility save(Facility facility);
    void deleteById(Long id);
}