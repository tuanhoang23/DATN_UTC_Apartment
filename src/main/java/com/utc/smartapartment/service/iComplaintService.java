package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Complaint;
import java.util.List;
import java.util.Optional;

public interface iComplaintService {
    List<Complaint> findAll();
    Optional<Complaint> findById(Long id);
    List<Complaint> findByResidentId(Long residentId);
    List<Complaint> findByApartmentId(Long apartmentId);
    Complaint save(Complaint complaint);
    void deleteById(Long id);
}