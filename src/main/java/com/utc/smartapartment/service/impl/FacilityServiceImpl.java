package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Facility;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.repository.FacilityRepository;
import com.utc.smartapartment.service.iFacilityService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FacilityServiceImpl implements iFacilityService {

    FacilityRepository repository;

    @Override
    public List<Facility> findAll() {
        return repository.findAll();
    }

    @Override
    public Facility findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tiện ích có ID: " + id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public Facility create(Facility facility) {
        return repository.save(facility);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public Facility update(Long id, Facility facility) {
        Facility existing = findById(id);

        if (facility.getName() != null) existing.setName(facility.getName());
        if (facility.getDescription() != null) existing.setDescription(facility.getDescription());
        if (facility.getLocation() != null) existing.setLocation(facility.getLocation());
        if (facility.getCapacity() != null) existing.setCapacity(facility.getCapacity());
        if (facility.getFee() != null) existing.setFee(facility.getFee());
        if (facility.getOpeningTime() != null) existing.setOpeningTime(facility.getOpeningTime());
        if (facility.getClosingTime() != null) existing.setClosingTime(facility.getClosingTime());
        if (facility.getStatus() != null) existing.setStatus(facility.getStatus());

        return repository.save(existing);
    }

    @Override
    public Facility save(Facility facility) {
        return repository.save(facility);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void deleteById(Long id) {
        Facility existing = findById(id);
        repository.delete(existing);
    }
}
