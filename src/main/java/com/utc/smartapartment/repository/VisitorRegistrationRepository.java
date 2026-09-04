package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.VisitorRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitorRegistrationRepository extends JpaRepository<VisitorRegistration, Long> {
    List<VisitorRegistration> findByVisitorId(Long visitorId);

    List<VisitorRegistration> findByApartmentId(Long apartmentId);

    List<VisitorRegistration> findByRegisteredBy(Long userId);
}