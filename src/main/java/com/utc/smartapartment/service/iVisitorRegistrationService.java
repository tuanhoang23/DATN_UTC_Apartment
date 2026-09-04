package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.VisitorRegistration;
import java.util.List;
import java.util.Optional;

public interface iVisitorRegistrationService {
    List<VisitorRegistration> findAll();
    Optional<VisitorRegistration> findById(Long id);
    List<VisitorRegistration> findByVisitorId(Long visitorId);
    List<VisitorRegistration> findByApartmentId(Long apartmentId);
    List<VisitorRegistration> findByRegisteredBy(Long userId);
    VisitorRegistration save(VisitorRegistration registration);
    void deleteById(Long id);
}