package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Facility;
import com.utc.smartapartment.repository.FacilityRepository;
import com.utc.smartapartment.service.iFacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FacilityServiceImpl implements iFacilityService {
    private final FacilityRepository repository;

    @Override
    public List<Facility> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Facility> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Facility save(Facility facility) {
        return repository.save(facility);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
