package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Facility;
import java.util.List;
import java.util.Optional;

public interface iFacilityService {
    List<Facility> findAll();
    Facility findById(Long id);
    Facility create(Facility facility);
    Facility update(Long id, Facility facility);
    Facility save(Facility facility);
    void deleteById(Long id);
}