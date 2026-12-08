package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.dto.VisitorRegistrationDTO;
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

    VisitorRegistrationDTO create(VisitorRegistrationDTO dto);
    List<VisitorRegistrationDTO> getMyRegistrations();
    VisitorRegistrationDTO getDetail(Long id);
    VisitorRegistrationDTO cancel(Long id);
    List<VisitorRegistrationDTO> getAll();
    List<VisitorRegistrationDTO> getToday();
    List<VisitorRegistrationDTO> getByStatus(String status);
    VisitorRegistrationDTO checkIn(Long id);
    VisitorRegistrationDTO checkOut(Long id);
    VisitorRegistrationDTO checkInByAccessCode(String accessCode);
    VisitorRegistrationDTO checkOutByAccessCode(String accessCode);
    VisitorRegistrationDTO getByAccessCode(String accessCode);
    String getQrCode(Long id);
    List<VisitorDTO> getMyVisitors();
}
