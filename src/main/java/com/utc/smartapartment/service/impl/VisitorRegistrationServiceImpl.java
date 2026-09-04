package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.VisitorRegistration;
import com.utc.smartapartment.repository.VisitorRegistrationRepository;
import com.utc.smartapartment.service.iVisitorRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VisitorRegistrationServiceImpl implements iVisitorRegistrationService {
    private final VisitorRegistrationRepository repository;

    @Override
    public List<VisitorRegistration> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<VisitorRegistration> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<VisitorRegistration> findByVisitorId(Long visitorId) {
        return repository.findByVisitorId(visitorId);
    }

    @Override
    public List<VisitorRegistration> findByApartmentId(Long apartmentId) {
        return repository.findByApartmentId(apartmentId);
    }

    @Override
    public List<VisitorRegistration> findByRegisteredBy(Long userId) {
        return repository.findByRegisteredBy(userId);
    }

    @Override
    public VisitorRegistration save(VisitorRegistration registration) {
        return repository.save(registration);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
